package com.ggg.mall.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ggg.common.dto.SeckillOrderDto;
import com.ggg.common.exception.NoStockExecption;
import com.ggg.common.utils.PageUtils;
import com.ggg.mall.order.entity.OrderEntity;
import com.ggg.mall.order.fegin.MemberFeginService;
import com.ggg.mall.order.vo.OrderConfirmVo;
import com.ggg.mall.order.vo.OrderResponseVO;
import com.ggg.mall.order.vo.OrderSubmitVO;
import com.ggg.mall.order.vo.PayVo;

import java.util.List;
import java.util.Map;

/**
 * 订单
 *
 * @author dpb
 * @email dengpbs@163.com
 * @date 2021-11-24 19:48:00
 */
public interface OrderService extends IService<OrderEntity> {

    PageUtils queryPage(Map<String, Object> params);


    /**
     * 获取订单确认页中需要获取的相关信息
     * @return
     */
    OrderConfirmVo confirmOrder();

    OrderResponseVO submitOrder(OrderSubmitVO vo) throws NoStockExecption;

    PayVo getOrderPay(String orderSn);

    void updateOrderStatus(String orderSn,Integer status);

    void handleOrderComplete(String orderSn);

    void closeExpiredOrder(String orderSn);

    List<OrderEntity> listCurrentMemberOrders();

    OrderEntity getOrderDetail(String orderSn);

    boolean cancelOrder(String orderSn);

    boolean confirmReceipt(String orderSn);

    void quickCreateOrder(SeckillOrderDto orderDto);
}

