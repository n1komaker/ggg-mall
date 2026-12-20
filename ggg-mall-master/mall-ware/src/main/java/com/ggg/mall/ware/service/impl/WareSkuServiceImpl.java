package com.ggg.mall.ware.service.impl;

import com.ggg.common.dto.SkuHasStockDto;
import com.ggg.common.exception.NoStockExecption;
import com.ggg.common.utils.R;
import com.ggg.mall.ware.feign.ProductFeignService;
import com.ggg.mall.ware.vo.LockStockResult;
import com.ggg.mall.ware.vo.OrderItemVo;
import com.ggg.mall.ware.vo.WareSkuLockVO;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ggg.common.utils.PageUtils;
import com.ggg.common.utils.Query;

import com.ggg.mall.ware.dao.WareSkuDao;
import com.ggg.mall.ware.entity.WareOrderTaskDetailEntity;
import com.ggg.mall.ware.entity.WareOrderTaskEntity;
import com.ggg.mall.ware.entity.WareSkuEntity;
import com.ggg.mall.ware.service.WareOrderTaskDetailService;
import com.ggg.mall.ware.service.WareOrderTaskService;
import com.ggg.mall.ware.service.WareSkuService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;


@Service("wareSkuService")
public class WareSkuServiceImpl extends ServiceImpl<WareSkuDao, WareSkuEntity> implements WareSkuService {

    @Autowired
    private WareSkuDao skuDao;

    @Autowired
    private ProductFeignService productFeignService;

    @Autowired
    private WareOrderTaskService wareOrderTaskService;

    @Autowired
    private WareOrderTaskDetailService wareOrderTaskDetailService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {

        // 查询的条件 skuId=10&wareId=1
        QueryWrapper<WareSkuEntity> queryWrapper = new QueryWrapper<>();
        String skuId = (String) params.get("skuId");
        if(!StringUtils.isEmpty(skuId)){
            queryWrapper.eq("sku_id",skuId);
        }
        String wareId = (String) params.get("wareId");
        if(!StringUtils.isEmpty(wareId)){
            queryWrapper.eq("ware_id",wareId);
        }

        IPage<WareSkuEntity> page = this.page(
                new Query<WareSkuEntity>().getPage(params),
                queryWrapper
        );

        return new PageUtils(page);
    }

    /**
     * 入库操作
     * @param skuId 商品编号
     * @param wareId 仓库编号
     * @param skuNum  采购商品的数量
     */
    @Override
    public void addStock(Long skuId, Long wareId, Integer skuNum) {
        // 判断是否有改商品和仓库的入库记录
        List<WareSkuEntity> list = skuDao.selectList(new QueryWrapper<WareSkuEntity>().eq("sku_id", skuId).eq("ware_id", wareId));
        if(list == null || list.size() == 0){
            // 如果没有就新增商品库存记录
            WareSkuEntity entity = new WareSkuEntity();
            entity.setSkuId(skuId);
            entity.setWareId(wareId);
            entity.setStock(skuNum);
            entity.setStockLocked(0);
            try {
                // 动态的设置商品的名称
                R info = productFeignService.info(skuId); // 通过Feign远程调用商品服务的接口
                Map<String,Object> data = (Map<String, Object>) info.get("skuInfo");
                if(info.getCode() == 0){
                    entity.setSkuName((String) data.get("skuName"));
                }
            }catch (Exception e){

            }
            skuDao.insert(entity); // 插入商品库存记录
        }else{
            // 如果有就更新库存
            skuDao.addStock(skuId,wareId,skuNum);
        }


    }

    /**
     * 获取每个skuId对应的库存
     * @param skuIds
     * @return
     */
    @Override
    public List<SkuHasStockDto> getSkusHasStock(List<Long> skuIds) {
        List<SkuHasStockDto> list = skuIds.stream().map(skuId -> {
            Long count = baseMapper.getSkuStock(skuId);
            long available = count == null ? 0L : count;
            SkuHasStockDto dto = new SkuHasStockDto();
            dto.setSkuId(skuId);
            dto.setStock(available);
            dto.setHasStock(available > 0);
            return dto;
        }).collect(Collectors.toList());
        return list;
    }

    /**
     * 锁定库存的操作
     * @param vo
     * @return
     */
    @Transactional
    @Override
    public Boolean orderLockStock(WareSkuLockVO vo) {
        List<OrderItemVo> items = vo.getItems();
        if (items == null || items.isEmpty()) {
            throw new NoStockExecption(0L);
        }
        // 幂等保护：同一订单重复锁库存（如重试 / 重复消息）直接视为成功，避免重复占用库存
        if (!StringUtils.isEmpty(vo.getOrderSN())) {
            WareOrderTaskEntity exist = wareOrderTaskService.getOne(
                    new QueryWrapper<WareOrderTaskEntity>().eq("order_sn", vo.getOrderSN()).last("LIMIT 1"));
            if (exist != null) {
                return true;
            }
        }
        // 保存库存工作单（taskStatus: 1=已锁定, 2=已解锁, 3=已扣减）
        WareOrderTaskEntity task = new WareOrderTaskEntity();
        task.setOrderSn(vo.getOrderSN());
        task.setCreateTime(new Date());
        task.setTaskStatus(1);
        wareOrderTaskService.save(task);

        for (OrderItemVo item : items) {
            Long skuId = item.getSkuId();
            Integer count = item.getCount();
            List<WareSkuEntity> wareSkuEntities = this.baseMapper.listHashStock(skuId);
            if (wareSkuEntities == null || wareSkuEntities.isEmpty()) {
                throw new NoStockExecption(skuId);
            }
            int remaining = count;
            for (WareSkuEntity wareSkuEntity : wareSkuEntities) {
                int canStock = wareSkuEntity.getStock() - wareSkuEntity.getStockLocked();
                if (canStock <= 0) continue;
                int toLock = Math.min(remaining, canStock);
                // 条件更新（stock - stock_locked >= toLock）保证并发下绝不超卖
                Integer affected = this.baseMapper.lockSkuStock(skuId, wareSkuEntity.getWareId(), toLock);
                if (affected != null && affected > 0) {
                    remaining -= toLock;
                    // 按仓库分别记录锁定明细，后续解锁 / 扣减原路返还，杜绝跨仓拆分后的库存泄露
                    WareOrderTaskDetailEntity detail = new WareOrderTaskDetailEntity();
                    detail.setTaskId(task.getId());
                    detail.setSkuId(skuId);
                    detail.setSkuName(item.getTitle());
                    detail.setSkuNum(toLock);
                    detail.setWareId(wareSkuEntity.getWareId());
                    wareOrderTaskDetailService.save(detail);
                }
                if (remaining <= 0) {
                    break;
                }
            }
            if (remaining > 0) {
                // 抛出异常触发整体事务回滚：已锁定的部分库存与工作单一并撤销
                throw new NoStockExecption(skuId);
            }
        }
        return true;
    }

    @Transactional
    @Override
    public void unlockOrderStock(String orderSn) {
        if (StringUtils.isEmpty(orderSn)) return;
        WareOrderTaskEntity task = wareOrderTaskService.getOne(
                new QueryWrapper<WareOrderTaskEntity>().eq("order_sn", orderSn).eq("task_status", 1).last("LIMIT 1"));
        if (task == null) return;
        // CAS 抢占工作单：并发重复解锁（超时关单 / 手动取消 / 消息重投）只有一个线程能执行
        boolean claimed = wareOrderTaskService.update(new UpdateWrapper<WareOrderTaskEntity>()
                .set("task_status", 2).eq("id", task.getId()).eq("task_status", 1));
        if (!claimed) return;
        List<WareOrderTaskDetailEntity> details = wareOrderTaskDetailService.list(
                new QueryWrapper<WareOrderTaskDetailEntity>().eq("task_id", task.getId()));
        for (WareOrderTaskDetailEntity d : details) {
            if (d.getWareId() != null) {
                this.baseMapper.unlockSkuStockExact(d.getSkuId(), d.getWareId(), d.getSkuNum());
            } else {
                // 兼容旧版本无仓库信息的历史工作单
                this.baseMapper.unlockSkuStock(d.getSkuId(), d.getSkuNum());
            }
        }
    }

    @Transactional
    @Override
    public void deductOrderStock(String orderSn) {
        if (StringUtils.isEmpty(orderSn)) return;
        WareOrderTaskEntity task = wareOrderTaskService.getOne(
                new QueryWrapper<WareOrderTaskEntity>().eq("order_sn", orderSn).eq("task_status", 1).last("LIMIT 1"));
        if (task == null) return;
        boolean claimed = wareOrderTaskService.update(new UpdateWrapper<WareOrderTaskEntity>()
                .set("task_status", 3).eq("id", task.getId()).eq("task_status", 1));
        if (!claimed) return;
        List<WareOrderTaskDetailEntity> details = wareOrderTaskDetailService.list(
                new QueryWrapper<WareOrderTaskDetailEntity>().eq("task_id", task.getId()));
        for (WareOrderTaskDetailEntity d : details) {
            if (d.getWareId() != null) {
                this.baseMapper.deductSkuStockExact(d.getSkuId(), d.getWareId(), d.getSkuNum());
            } else {
                this.baseMapper.deductSkuStock(d.getSkuId(), d.getSkuNum());
            }
        }
    }

    @Data
    class SkuWareHasStock{
        private Long skuId;
        private Integer num;
        private List<WareSkuEntity> wareSkuEntities;
    }

}