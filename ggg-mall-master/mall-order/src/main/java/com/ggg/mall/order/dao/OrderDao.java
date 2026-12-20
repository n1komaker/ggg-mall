package com.ggg.mall.order.dao;

import com.ggg.mall.order.entity.OrderEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 订单
 * 
 * @author dpb
 * @email dengpbs@163.com
 * @date 2021-11-24 19:48:00
 */
@Mapper
public interface OrderDao extends BaseMapper<OrderEntity> {

    OrderEntity getOrderByOrderSn(@Param("orderSn") String orderSn);

    void updateOrderStatus(@Param("orderSn") String orderSn, @Param("status") Integer status);

    /** CAS 状态流转：仅当订单当前状态为 fromStatus 时才更新，返回受影响行数（0 表示已被其他线程处理） */
    int updateStatusIf(@Param("orderSn") String orderSn, @Param("fromStatus") Integer fromStatus, @Param("toStatus") Integer toStatus);

    /** CAS 支付成功：仅待付款订单可置为待发货，并写入支付时间，返回受影响行数 */
    int markPaidIf(@Param("orderSn") String orderSn, @Param("fromStatus") Integer fromStatus, @Param("toStatus") Integer toStatus);
}
