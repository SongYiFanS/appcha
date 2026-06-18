package cn.ijiami.pay.strategy.pojo.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author cyl
 * @title: OrderQueryResult
 * @projectName chigua-pay-service
 * @description: 支付订单查询结果对象
 * @date 2023年3月30日 14:34:17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderQueryResult {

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
    private Date payTime;
}
