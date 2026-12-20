package com.ggg.mall.order.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.ggg.common.constant.OrderConstant;
import com.ggg.common.dto.SeckillOrderDto;
import com.ggg.common.dto.SkuHasStockDto;
import com.ggg.common.exception.NoStockExecption;
import com.ggg.common.utils.R;
import com.ggg.common.vo.MemberVO;
import com.ggg.mall.order.dto.OrderCreateTO;
import com.ggg.mall.order.entity.OrderItemEntity;
import com.ggg.mall.order.entity.PaymentInfoEntity;
import com.ggg.mall.order.fegin.CartFeginService;
import com.ggg.mall.order.fegin.MemberFeginService;
import com.ggg.mall.order.fegin.ProductService;
import com.ggg.mall.order.fegin.WareFeignService;
import com.ggg.mall.order.interceptor.AuthInterceptor;
import com.ggg.mall.order.service.OrderItemService;
import com.ggg.mall.order.service.PaymentInfoService;
import com.ggg.mall.order.utils.OrderMsgProducer;
import com.ggg.mall.order.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ggg.common.utils.PageUtils;
import com.ggg.common.utils.Query;

import com.ggg.mall.order.dao.OrderDao;
import com.ggg.mall.order.entity.OrderEntity;
import com.ggg.mall.order.service.OrderService;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;


@Service("orderService")
public class OrderServiceImpl extends ServiceImpl<OrderDao, OrderEntity> implements OrderService {

    @Autowired
    MemberFeginService memberFeginService;

    @Autowired
    CartFeginService cartFeginService;

    @Autowired
    ProductService productService;

    @Autowired
    ThreadPoolExecutor executor;

    @Autowired
    StringRedisTemplate redisTemplate;

    @Autowired
    OrderMsgProducer orderMsgProducer;


    @Autowired
    OrderService orderService;

    @Autowired
    OrderItemService orderItemService;

    @Autowired
    WareFeignService wareFeignService;

    @Autowired
    PaymentInfoService paymentInfoService;



    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<OrderEntity> page = this.page(
                new Query<OrderEntity>().getPage(params),
                new QueryWrapper<OrderEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public OrderConfirmVo confirmOrder() {
        OrderConfirmVo vo = new OrderConfirmVo();
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        // 在主线程中获取 RequestAttributes
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        CompletableFuture<Void> future1 = CompletableFuture.runAsync(() -> {
            // RequestContextHolder 绑定主线程中的 RequestAttributes
            RequestContextHolder.setRequestAttributes(requestAttributes);
            // 1.查询当前登录用户对应的会员的地址信息
            Long id = memberVO.getId();
            List<MemberAddressVo> addresses = memberFeginService.getAddress(id);
            vo.setAddress(addresses);
        }, executor);

        CompletableFuture<Void> future2 = CompletableFuture.runAsync(() -> {
            // RequestContextHolder 绑定主线程中的 RequestAttributes
            RequestContextHolder.setRequestAttributes(requestAttributes);
            // 2.查询购物车中选中的商品信息
            List<OrderItemVo> userCartItems = cartFeginService.getUserCartItems();
            vo.setItems(userCartItems);
        }, executor).thenRunAsync(() -> {
            // 2.1 实时校验每个勾选商品的真实可用库存（可售量 >= 购买数才标记有货）
            List<OrderItemVo> items = vo.getItems();
            if (items != null && !items.isEmpty()) {
                try {
                    List<Long> skuIds = items.stream().map(OrderItemVo::getSkuId).distinct().collect(Collectors.toList());
                    List<SkuHasStockDto> stocks = wareFeignService.getSkusHasStock(skuIds);
                    if (stocks != null) {
                        Map<Long, Long> stockMap = stocks.stream().collect(Collectors.toMap(
                                SkuHasStockDto::getSkuId,
                                s -> s.getStock() != null ? s.getStock() : (Boolean.TRUE.equals(s.getHasStock()) ? 999L : 0L),
                                (a, b) -> a));
                        for (OrderItemVo item : items) {
                            long avail = stockMap.getOrDefault(item.getSkuId(), 0L);
                            int need = item.getCount() != null ? item.getCount() : 1;
                            item.setHasStack(avail >= need);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("confirmOrder check stock failed: " + e.getMessage());
                }
            }
        }, executor);

        // 主线程需要等待所有的子线程完成后继续
        try {
            CompletableFuture.allOf(future1,future2).get();
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (ExecutionException e) {
            e.printStackTrace();
        }



        // 3.计算订单的总金额和需要支付的总金额 VO自动计算

        // 4.生成防重的Token（设置 30 分钟过期，避免 Redis Key 长期残留）
        String token = UUID.randomUUID().toString().replaceAll("-", "");
        redisTemplate.opsForValue().set(OrderConstant.ORDER_TOKEN_PREFIX+":"+memberVO.getId(), token, 30, TimeUnit.MINUTES);
        vo.setOrderToken(token);
        return vo;
    }

    private Lock lock = new ReentrantLock();


    /**
     * Seata分布式事务管理 我们需要通过 @GlobalTransactional 修饰
     * @param vo
     * @return
     * @throws NoStockExecption
     */
    //@GlobalTransactional
    @Transactional()
    @Override
    public OrderResponseVO submitOrder(OrderSubmitVO vo) throws NoStockExecption {
        // 需要返回响应的对象
        OrderResponseVO responseVO = new OrderResponseVO();

        // 获取当前登录的用户信息
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        // 1.验证是否重复提交  保证Redis中的token 的查询和删除是一个原子性操作
        String key = OrderConstant.ORDER_TOKEN_PREFIX+":"+memberVO.getId();
        String script = "if redis.call('get',KEYS[1])==ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end";
        Long result = redisTemplate.execute(new DefaultRedisScript<Long>(script, Long.class)
                , Arrays.asList(key)
                , vo.getOrderToken());
        if(result == 0){
            // 表示验证失败 说明是重复提交
            responseVO.setCode(1);
            return responseVO;
        }

        // 2.创建订单和订单项信息
        OrderCreateTO orderCreateTO = createOrder(vo);
        if (orderCreateTO.getOrderItemEntitys() == null || orderCreateTO.getOrderItemEntitys().isEmpty()) {
            responseVO.setCode(3);
            return responseVO;
        }
        responseVO.setOrderEntity(orderCreateTO.getOrderEntity());

        // 3.锁定库存信息
        lockWareSkuStock(responseVO, orderCreateTO);

        // 4.落库并发送延迟关单消息；若失败则补偿释放已锁定库存，避免库存泄露
        try {
            saveOrder(orderCreateTO);
            orderMsgProducer.sendOrderMessage(orderCreateTO.getOrderEntity().getOrderSn());
        } catch (Exception e) {
            try {
                wareFeignService.unlockOrderStock(orderCreateTO.getOrderEntity().getOrderSn());
            } catch (Exception ignored) {
            }
            throw e;
        }
        return responseVO;
    }

    @Override
    public PayVo getOrderPay(String orderSn) {
        // 根据订单号查询相关的订单信息
        OrderEntity orderEntity = this.getBaseMapper().getOrderByOrderSn(orderSn);
        // 通过订单信息封装 PayVO对象
        PayVo payVo = new PayVo();
        payVo.setOut_trader_no(orderSn);
        payVo.setTotal_amount(orderEntity.getTotalAmount().setScale(2, RoundingMode.UP).toString());
        // 订单名称和订单描述
        payVo.setSubject(orderEntity.getOrderSn());
        payVo.setBody(orderEntity.getOrderSn());
        return payVo;
    }

    /**
     * 更新订单的状态信息
     * @param orderSn
     */
    @Override
    public void updateOrderStatus(String orderSn,Integer status) {
        this.getBaseMapper().updateOrderStatus(orderSn,status);
    }

    @Transactional
    @Override
    public void handleOrderComplete(String orderSn) {
        if (StringUtils.isEmpty(orderSn)) return;
        // 1.CAS 原子抢占支付成功状态（待付款 -> 待发货），杜绝同步/异步回调并发重复扣库存与写流水
        int updated = this.getBaseMapper().markPaidIf(
                orderSn,
                OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode(),
                OrderConstant.OrderStateEnum.TO_SEND_GOODS.getCode());
        if (updated <= 0) {
            return;
        }
        OrderEntity order = this.getBaseMapper().getOrderByOrderSn(orderSn);
        if (order == null) return;

        // 支付成功清理秒杀回滚标记（不再需要归还名额）
        try {
            redisTemplate.delete(OrderConstant.SECKILL_ORDER_KEY_PREFIX + orderSn);
        } catch (Exception ignored) {
        }

        // 2.扣减已锁定库存（stock -= locked, stock_locked -= locked）
        try {
            wareFeignService.deductOrderStock(orderSn);
        } catch (Exception e) {
            System.err.println("deductOrderStock failed for " + orderSn + ": " + e.getMessage());
        }

        // 3.精准清理购物车中本订单对应的 SKU（不误删用户勾选的其他商品）
        try {
            List<OrderItemEntity> items = orderItemService.list(
                    new QueryWrapper<OrderItemEntity>().eq("order_sn", orderSn));
            if (items != null && !items.isEmpty()) {
                String skuCsv = items.stream()
                        .map(OrderItemEntity::getSkuId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                if (!StringUtils.isEmpty(skuCsv)) {
                    cartFeginService.deleteItemsApi(skuCsv, order.getMemberId());
                }
            }
        } catch (Exception e) {
            System.err.println("deleteItemsApi failed for member " + order.getMemberId() + ": " + e.getMessage());
        }

        // 4.写入支付流水记录 oms_payment_info
        PaymentInfoEntity payInfo = new PaymentInfoEntity();
        payInfo.setOrderSn(orderSn);
        payInfo.setOrderId(order.getId());
        payInfo.setAlipayTradeNo("LOCAL_" + orderSn);
        payInfo.setTotalAmount(order.getPayAmount() != null ? order.getPayAmount() : order.getTotalAmount());
        payInfo.setSubject("ggg商城订单-" + orderSn);
        payInfo.setPaymentStatus("TRADE_SUCCESS");
        payInfo.setCreateTime(new Date());
        payInfo.setConfirmTime(new Date());
        payInfo.setCallbackTime(new Date());
        paymentInfoService.save(payInfo);
    }

    /** 若该订单属于秒杀单，释放 Redis 抢购信号量与用户幂等占位 */
    private void triggerSeckillRollbackIfNeeded(String orderSn) {
        try {
            String key = OrderConstant.SECKILL_ORDER_KEY_PREFIX + orderSn;
            String payload = redisTemplate.opsForValue().get(key);
            if (!StringUtils.isEmpty(payload)) {
                redisTemplate.delete(key);
                orderMsgProducer.sendSeckillRollback(payload);
            }
        } catch (Exception e) {
            System.err.println("triggerSeckillRollbackIfNeeded failed for " + orderSn + ": " + e.getMessage());
        }
    }

    @Transactional
    @Override
    public void closeExpiredOrder(String orderSn) {
        if (StringUtils.isEmpty(orderSn)) return;
        // CAS 关单：仅当仍处于待付款状态时关闭，避免与用户支付/手动取消并发冲突
        int updated = this.getBaseMapper().updateStatusIf(
                orderSn,
                OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode(),
                OrderConstant.OrderStateEnum.CLOSE.getCode());
        if (updated > 0) {
            try {
                wareFeignService.unlockOrderStock(orderSn);
            } catch (Exception e) {
                System.err.println("unlockOrderStock failed for " + orderSn + ": " + e.getMessage());
            }
            triggerSeckillRollbackIfNeeded(orderSn);
        }
    }

    @Override
    public List<OrderEntity> listCurrentMemberOrders() {
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        if (memberVO == null) return Collections.emptyList();
        List<OrderEntity> orders = this.list(new QueryWrapper<OrderEntity>()
                .eq("member_id", memberVO.getId())
                .orderByDesc("id")
                .last("LIMIT 30"));
        if (orders.isEmpty()) return orders;
        List<String> sns = orders.stream().map(OrderEntity::getOrderSn).collect(Collectors.toList());
        List<OrderItemEntity> allItems = orderItemService.list(
                new QueryWrapper<OrderItemEntity>().in("order_sn", sns));
        Map<String, List<OrderItemEntity>> itemMap = allItems.stream()
                .collect(Collectors.groupingBy(OrderItemEntity::getOrderSn));
        for (OrderEntity o : orders) {
            o.setOrderItems(itemMap.getOrDefault(o.getOrderSn(), Collections.emptyList()));
        }
        return orders;
    }

    @Override
    public OrderEntity getOrderDetail(String orderSn) {
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        if (memberVO == null) return null;
        OrderEntity order;
        if (!StringUtils.isEmpty(orderSn)) {
            order = this.getOne(new QueryWrapper<OrderEntity>()
                    .eq("order_sn", orderSn)
                    .eq("member_id", memberVO.getId())
                    .last("LIMIT 1"));
        } else {
            order = this.getOne(new QueryWrapper<OrderEntity>()
                    .eq("member_id", memberVO.getId())
                    .orderByDesc("id")
                    .last("LIMIT 1"));
        }
        if (order != null) {
            List<OrderItemEntity> items = orderItemService.list(
                    new QueryWrapper<OrderItemEntity>().eq("order_sn", order.getOrderSn()));
            order.setOrderItems(items != null ? items : Collections.emptyList());
        }
        return order;
    }

    @Transactional
    @Override
    public boolean cancelOrder(String orderSn) {
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        if (memberVO == null || StringUtils.isEmpty(orderSn)) return false;
        OrderEntity order = this.getOne(new QueryWrapper<OrderEntity>()
                .eq("order_sn", orderSn)
                .eq("member_id", memberVO.getId())
                .last("LIMIT 1"));
        if (order == null || order.getStatus() == null
                || order.getStatus() != OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode()) {
            return false;
        }
        int updated = this.getBaseMapper().updateStatusIf(
                orderSn,
                OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode(),
                OrderConstant.OrderStateEnum.CLOSE.getCode());
        if (updated <= 0) {
            return false;
        }
        try {
            wareFeignService.unlockOrderStock(orderSn);
        } catch (Exception e) {
            System.err.println("unlockOrderStock failed on cancel for " + orderSn + ": " + e.getMessage());
        }
        triggerSeckillRollbackIfNeeded(orderSn);
        return true;
    }

    @Transactional
    @Override
    public boolean confirmReceipt(String orderSn) {
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        if (memberVO == null || StringUtils.isEmpty(orderSn)) return false;
        OrderEntity order = this.getOne(new QueryWrapper<OrderEntity>()
                .eq("order_sn", orderSn)
                .eq("member_id", memberVO.getId())
                .last("LIMIT 1"));
        if (order == null || order.getStatus() == null) return false;
        int st = order.getStatus();
        if (st != OrderConstant.OrderStateEnum.TO_SEND_GOODS.getCode()
                && st != OrderConstant.OrderStateEnum.HAS_BEEN_SHIPPED.getCode()) {
            return false;
        }
        OrderEntity update = new OrderEntity();
        update.setId(order.getId());
        update.setStatus(OrderConstant.OrderStateEnum.HAS_BEEN_COMPLETED.getCode());
        update.setConfirmStatus(1);
        update.setReceiveTime(new Date());
        this.updateById(update);
        return true;
    }

    /**
     * 快速完成订单的处理  秒杀活动（幂等 + 补全商品/收货人信息 + 真实锁仓 + 失败回滚秒杀名额）
     * @param orderDto
     */
    @Transactional
    @Override
    public void quickCreateOrder(SeckillOrderDto orderDto) {
        if (orderDto == null || StringUtils.isEmpty(orderDto.getOrderSN())) return;
        // 1.幂等保护：RocketMQ 重复投递同一秒杀单直接跳过
        OrderEntity existed = this.getBaseMapper().getOrderByOrderSn(orderDto.getOrderSN());
        if (existed != null) {
            return;
        }
        int qty = (orderDto.getNum() != null && orderDto.getNum() > 0) ? orderDto.getNum() : 1;
        BigDecimal total = orderDto.getSeckillPrice().multiply(new BigDecimal(qty));

        OrderEntity orderEntity = new OrderEntity();
        orderEntity.setOrderSn(orderDto.getOrderSN());
        orderEntity.setStatus(OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode());
        orderEntity.setMemberId(orderDto.getMemberId());
        orderEntity.setTotalAmount(total);
        orderEntity.setPayAmount(total);
        orderEntity.setPayType(1);
        orderEntity.setCreateTime(new Date());

        // 2.自动补全会员默认收货地址，保证秒杀单与普通单信息一致
        try {
            List<MemberAddressVo> addrs = memberFeginService.getAddress(orderDto.getMemberId());
            if (addrs != null && !addrs.isEmpty()) {
                MemberAddressVo addr = addrs.get(0);
                orderEntity.setReceiverName(addr.getName());
                orderEntity.setReceiverPhone(addr.getPhone());
                orderEntity.setReceiverProvince(addr.getProvince());
                orderEntity.setReceiverCity(addr.getCity());
                orderEntity.setReceiverRegion(addr.getRegion());
                orderEntity.setReceiverDetailAddress(addr.getDetailAddress());
                orderEntity.setReceiverPostCode(addr.getPostCode());
            }
        } catch (Exception ignored) {
        }

        OrderItemEntity itemEntity = new OrderItemEntity();
        itemEntity.setOrderSn(orderDto.getOrderSN());
        itemEntity.setSkuPrice(orderDto.getSeckillPrice());
        itemEntity.setSkuId(orderDto.getSkuId());
        itemEntity.setRealAmount(total);
        itemEntity.setSkuQuantity(qty);

        // 3.补全商品标题、图片、规格属性，避免秒杀订单在个人中心缺失商品信息
        try {
            R skuR = productService.skuInfo(orderDto.getSkuId());
            if (skuR != null && skuR.getCode() == 0 && skuR.get("skuInfoJSON") != null) {
                JSONObject skuObj = JSON.parseObject((String) skuR.get("skuInfoJSON"));
                if (skuObj != null) {
                    itemEntity.setSkuName(skuObj.getString("skuTitle"));
                    itemEntity.setSkuPic(skuObj.getString("skuDefaultImg"));
                    itemEntity.setSpuId(skuObj.getLong("spuId"));
                    itemEntity.setCategoryId(skuObj.getLong("catalogId"));
                }
            }
            List<String> attrs = productService.getSkuSaleAttrs(orderDto.getSkuId());
            if (attrs != null && !attrs.isEmpty()) {
                itemEntity.setSkuAttrsVals(StringUtils.collectionToDelimitedString(attrs, ";"));
            }
        } catch (Exception ignored) {
        }

        // 4.锁定仓库真实库存，保持秒杀库存与仓储库存一致
        WareSkuLockVO lockVO = new WareSkuLockVO();
        lockVO.setOrderSN(orderDto.getOrderSN());
        OrderItemVo lockItem = new OrderItemVo();
        lockItem.setSkuId(orderDto.getSkuId());
        lockItem.setTitle(itemEntity.getSkuName() != null ? itemEntity.getSkuName() : ("秒杀商品 #" + orderDto.getSkuId()));
        lockItem.setCount(qty);
        lockVO.setItems(Collections.singletonList(lockItem));
        R lockR = wareFeignService.orderLockStock(lockVO);
        if (lockR == null || lockR.getCode() != 0) {
            triggerSeckillRollbackIfNeeded(orderDto.getOrderSN());
            throw new NoStockExecption(orderDto.getSkuId());
        }

        try {
            this.save(orderEntity);
            itemEntity.setOrderId(orderEntity.getId());
            orderItemService.save(itemEntity);
            orderMsgProducer.sendOrderMessage(orderDto.getOrderSN());
        } catch (Exception e) {
            try {
                wareFeignService.unlockOrderStock(orderDto.getOrderSN());
            } catch (Exception ignored) {
            }
            triggerSeckillRollbackIfNeeded(orderDto.getOrderSN());
            throw e;
        }
    }

    /**
     * 锁定库存的方法
     * @param responseVO
     * @param orderCreateTO
     * @throws NoStockExecption
     */
    private void lockWareSkuStock(OrderResponseVO responseVO, OrderCreateTO orderCreateTO) throws NoStockExecption {
        WareSkuLockVO wareSkuLockVO = new WareSkuLockVO();
        wareSkuLockVO.setOrderSN(orderCreateTO.getOrderEntity().getOrderSn());
        List<OrderItemVo> orderItemVos = orderCreateTO.getOrderItemEntitys().stream().map(item -> {
            OrderItemVo itemVo = new OrderItemVo();
            itemVo.setSkuId(item.getSkuId());
            itemVo.setTitle(item.getSkuName());
            itemVo.setCount(item.getSkuQuantity());
            return itemVo;
        }).collect(Collectors.toList());
        wareSkuLockVO.setItems(orderItemVos);
        // 远程锁库存的操作
        R r = wareFeignService.orderLockStock(wareSkuLockVO);
        if(r.getCode() == 0){
            // 表示锁定库存成功
            responseVO.setCode(0); // 表示 创建订单成功
        }else{
            // 表示锁定库存失败
            responseVO.setCode(2); // 表示库存不足，锁定失败
            throw new NoStockExecption(10000l);
        }
    }

    /**
     * 生成订单数据
     * @param orderCreateTO
     */
    private void saveOrder(OrderCreateTO orderCreateTO) {
        // 1.订单数据
        OrderEntity orderEntity = orderCreateTO.getOrderEntity();
        orderService.save(orderEntity);
        // 2.订单项数据
        List<OrderItemEntity> orderItemEntitys = orderCreateTO.getOrderItemEntitys();
        orderItemService.saveBatch(orderItemEntitys);
    }

    /**
     * 创建订单的方法
     * @param vo
     * @return
     */
    private OrderCreateTO createOrder(OrderSubmitVO vo) {
        OrderCreateTO createTO = new OrderCreateTO();
        // 创建订单
        OrderEntity orderEntity = buildOrder(vo);
        createTO.setOrderEntity(orderEntity);
        // 创建OrderItemEntity 订单项
        List<OrderItemEntity> orderItemEntitys = buildOrderItems(orderEntity.getOrderSn());
        // 根据订单项计算出支付总额
        BigDecimal totalAmount = new BigDecimal(0);
        for (OrderItemEntity orderItemEntity : orderItemEntitys) {
            BigDecimal total = orderItemEntity.getSkuPrice().multiply(new BigDecimal(orderItemEntity.getSkuQuantity()));
            totalAmount = totalAmount.add(total);
        }
        orderEntity.setTotalAmount(totalAmount);
        orderEntity.setPayAmount(totalAmount);
        orderEntity.setCreateTime(new Date());
        orderEntity.setPayType(1);
        createTO.setOrderItemEntitys(orderItemEntitys);
        return createTO;
    }

    /**
     * 通过购物车中选中的商品来创建对应的购物项信息
     * @return
     */
    private List<OrderItemEntity> buildOrderItems(String orderSN) {
        List<OrderItemEntity> orderItemEntitys = new ArrayList<>();
        // 获取购物车中的商品信息 选中的
        List<OrderItemVo> userCartItems = cartFeginService.getUserCartItems();
        if(userCartItems != null && userCartItems.size() > 0){
            // 统一根据SKUID查询出对应的SPU的信息
            List<Long> spuIds = new ArrayList<>();
            for (OrderItemVo orderItemVo : userCartItems) {
                if(!spuIds.contains(orderItemVo.getSpuId())){
                    spuIds.add(orderItemVo.getSpuId());
                }
            }
            Long[] spuIdsArray = new Long[spuIds.size()];
            spuIdsArray = spuIds.toArray(spuIdsArray);
            System.out.println("---->" + spuIdsArray.length);
            // 远程调用商品服务获取到对应的SPU信息
            List<OrderItemSpuInfoVO> spuInfos = productService.getOrderItemSpuInfoBySpuId(spuIdsArray);
            Map<Long, OrderItemSpuInfoVO> map = spuInfos.stream().collect(Collectors.toMap(OrderItemSpuInfoVO::getId, item -> item));
            for (OrderItemVo userCartItem : userCartItems) {
                // 获取到商品信息对应的 SPU信息
                OrderItemSpuInfoVO spuInfo  = map.get(userCartItem.getSpuId());
                OrderItemEntity orderItemEntity = buildOrderItem(userCartItem,spuInfo);
                // 绑定对应的订单编号
                orderItemEntity.setOrderSn(orderSN);
                orderItemEntitys.add(orderItemEntity);
            }
        }

        return orderItemEntitys;
    }

    /**
     * 根据一个购物车中的商品创建对应的 订单项
     * @param userCartItem
     * @return
     */
    private OrderItemEntity buildOrderItem(OrderItemVo userCartItem,OrderItemSpuInfoVO spuInfo) {
        OrderItemEntity entity = new OrderItemEntity();
        // SKU信息
        entity.setSkuId(userCartItem.getSkuId());
        entity.setSkuName(userCartItem.getTitle());
        entity.setSkuPic(userCartItem.getImage());
        entity.setSkuQuantity(userCartItem.getCount());
        List<String> skuAttr = userCartItem.getSkuAttr();
        String skuAttrStr = StringUtils.collectionToDelimitedString(skuAttr, ";");
        entity.setSkuAttrsVals(skuAttrStr);
        // SPU信息
        entity.setSpuId(spuInfo.getId());
        entity.setSpuBrand(spuInfo.getBrandName());
        entity.setCategoryId(spuInfo.getCatalogId());
        entity.setSpuPic(spuInfo.getImg());
        // 优惠信息 忽略
        // 积分信息
        entity.setGiftGrowth(userCartItem.getPrice().intValue());
        entity.setGiftIntegration(userCartItem.getPrice().intValue());
        entity.setSkuPrice(userCartItem.getPrice());
        return entity;
    }

    private OrderEntity buildOrder(OrderSubmitVO vo) {
        // 创建OrderEntity
        OrderEntity orderEntity = new OrderEntity();
        // 创建订单编号
        String orderSn = IdWorker.getTimeId();
        orderEntity.setOrderSn(orderSn);
        MemberVO memberVO = (MemberVO) AuthInterceptor.threadLocal.get();
        // 设置会员相关的信息
        orderEntity.setMemberId(memberVO.getId());
        orderEntity.setMemberUsername(memberVO.getUsername());
        // 根据收货地址ID获取收货地址的详细信息（兼容未传 addrId 或无地址）
        MemberAddressVo memberAddressVo = null;
        if (vo.getAddrId() != null) {
            memberAddressVo = memberFeginService.getAddressById(vo.getAddrId());
        } else {
            List<MemberAddressVo> addrs = memberFeginService.getAddress(memberVO.getId());
            if (addrs != null && !addrs.isEmpty()) {
                memberAddressVo = addrs.get(0);
            }
        }
        if (memberAddressVo != null) {
            orderEntity.setReceiverCity(memberAddressVo.getCity());
            orderEntity.setReceiverDetailAddress(memberAddressVo.getDetailAddress());
            orderEntity.setReceiverName(memberAddressVo.getName());
            orderEntity.setReceiverPhone(memberAddressVo.getPhone());
            orderEntity.setReceiverPostCode(memberAddressVo.getPostCode());
            orderEntity.setReceiverRegion(memberAddressVo.getRegion());
            orderEntity.setReceiverProvince(memberAddressVo.getProvince());
        }
        // 订单总额
        // 设置订单的状态
        orderEntity.setStatus(OrderConstant.OrderStateEnum.FOR_THE_PAYMENT.getCode());
        return orderEntity;
    }

}