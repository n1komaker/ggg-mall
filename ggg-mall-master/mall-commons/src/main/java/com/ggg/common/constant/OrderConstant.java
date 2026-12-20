package com.ggg.common.constant;

/**
 * 订单模块中涉及到的常量
 */
public class OrderConstant {
    public static final String ORDER_TOKEN_PREFIX = "order:token";

    public static final String ROCKETMQ_ORDER_TOPIC = "ORDER-TOPIC";

    public static final String ROCKETMQ_SECKILL_ORDER_TOPIC = "SECKILL-ORDER-TOPIC";

    /** 秒杀订单取消 / 超时关闭 / 建单失败后，通知秒杀服务归还 Redis 抢购名额 */
    public static final String ROCKETMQ_SECKILL_ROLLBACK_TOPIC = "SECKILL-ROLLBACK-TOPIC";

    /** 秒杀订单与抢购名额的映射：seckill:order:{orderSn} -> {randCode,num,userKey} */
    public static final String SECKILL_ORDER_KEY_PREFIX = "seckill:order:";

    // 订单状态【0->待付款；1->待发货；2->已发货；3->已完成；4->已关闭；5->无效订单】
    public enum OrderStateEnum{
        FOR_THE_PAYMENT(0,"待付款"),
        TO_SEND_GOODS(1,"待发货"),
        HAS_BEEN_SHIPPED(2,"已发货"),
        HAS_BEEN_COMPLETED(3,"已完成"),
        CLOSE(4,"已关闭"),
        INVAILD_ORDERS(5,"无效订单");

        private int code;
        private String msg;
        OrderStateEnum(int code,String msg){
            this.code = code;
            this.msg = msg;
        }
        public int getCode(){
            return  code;
        }

        public String getMsg() {
            return msg;
        }
    }
}
