package cn.ijiami.pay.strategy.pojo.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author cyl
 * @title: AliPayRequest
 * @projectName
 * @description: TODO
 * @date 2023年3月22日 12:10:01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AliPayRequest implements Serializable {

    /**
     * 业务订单号
     */
    private String bizOrderNo;

    /**
     * 总金额:元
     */
    private BigDecimal orderMoney;

    /**
     * 实付金额：元
     */
    private BigDecimal realMoney;

    /**
     * 商品名称
     */
    private String goodsName;

    /**
     * 支付拓展参数
     */
    private String extendParams;
}
