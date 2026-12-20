package com.ggg.mall.order.utils;

import com.ggg.common.constant.OrderConstant;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class OrderMsgProducer {

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    public void sendOrderMessage(String orderSN){
        // RocketMQ delayLevel=16 对应 30 分钟自动关单
        rocketMQTemplate.syncSend(OrderConstant.ROCKETMQ_ORDER_TOPIC, MessageBuilder.withPayload(orderSN).build(), 5000, 16);
    }

    /**
     * 秒杀订单取消 / 关闭 / 建单失败时，通知秒杀服务归还抢购名额
     * @param payload seckill:order:{orderSn} 中保存的 JSON（randCode / num / userKey）
     */
    public void sendSeckillRollback(String payload){
        rocketMQTemplate.syncSend(OrderConstant.ROCKETMQ_SECKILL_ROLLBACK_TOPIC, payload);
    }
}
