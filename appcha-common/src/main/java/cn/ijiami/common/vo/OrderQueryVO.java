package cn.ijiami.common.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单查询返回实体
 */
@Data
public class OrderQueryVO {

    /**
     * 交易状态
     */
    private Boolean tradeStatus;

    /**
     * 自身业务订单
     */
    private String bizOrderNo;

    /**
     * 支付宝/微信生成的订单号
     */
    private String orderNo;

    /**
     * 支付时间
     */
    private LocalDateTime payTime;
}
