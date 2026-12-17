package com.ggg.mall.order.utils;

import com.alibaba.fastjson.JSON;
import com.ggg.common.constant.OrderConstant;
import com.ggg.common.dto.SeckillOrderDto;
import com.ggg.mall.order.service.OrderService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@RocketMQMessageListener(topic = OrderConstant.ROCKETMQ_ORDER_TOPIC,consumerGroup = "${rocketmq.consumer.group}")
@Component
public class OrderMsgConsumer implements RocketMQListener<String> {

    @Autowired
    private OrderService orderService;

    @Override
    public void onMessage(String orderSn) {
        // 订单超时未支付自动关单 + 释放锁定库存
        orderService.closeExpiredOrder(orderSn);
    }
}
