package com.ggg.mall.consumer;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ggg.common.constant.OrderConstant;
import com.ggg.common.constant.SeckillConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.redisson.api.RSemaphore;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

/**
 * 监听秒杀订单取消 / 超时关闭 / 建单失败事件，精准归还 Redisson 秒杀信号量与用户限购占位
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = OrderConstant.ROCKETMQ_SECKILL_ROLLBACK_TOPIC, consumerGroup = "seckill-rollback-group")
public class SeckillRollbackConsumer implements RocketMQListener<String> {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public void onMessage(String payload) {
        if (StringUtils.isBlank(payload)) return;
        try {
            JSONObject obj = JSON.parseObject(payload);
            String randCode = obj.getString("randCode");
            Integer num = obj.getInteger("num");
            String userKey = obj.getString("userKey");
            if (StringUtils.isNotBlank(randCode) && num != null && num > 0) {
                RSemaphore semaphore = redissonClient.getSemaphore(SeckillConstant.SKU_STOCK_SEMAPHORE + randCode);
                semaphore.release(num);
                log.info("秒杀库存信号量已归还 randCode={}, num={}", randCode, num);
            }
            if (StringUtils.isNotBlank(userKey)) {
                redisTemplate.delete(userKey);
                log.info("秒杀用户限购占位已释放 userKey={}", userKey);
            }
        } catch (Exception e) {
            log.error("处理秒杀回滚消息失败 payload={}", payload, e);
        }
    }
}
