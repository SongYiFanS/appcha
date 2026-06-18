package cn.ijiami.appcha.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "OrderPayDetail", description = "订单支付详情状态返回对象")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class OrderPayDetail {

    /**
     * 支付渠道/方式,1-支付宝,2-微信
     */
    @ApiModelProperty("支付渠道/方式,1-支付宝,2-微信")
    private Integer payType;

    /**
     * 状态 0-支付中、1-支付成功、2-支付失败、3-已退款、4-已关闭、5-已完成
     */
    @ApiModelProperty("状态 0-支付中、1-支付成功、2-支付失败、3-已退款、4-已关闭、5-已完成")
    private Integer payStatus;

    /**
     * 业务订单
     */
    @ApiModelProperty("业务订单")
    private String bizOrderNo;

    /**
     * 实付金额
     */
    @ApiModelProperty("实付金额")
    private BigDecimal realMoney;

    /**
     * 商品名称
     */
    @ApiModelProperty("商品名称")
    private String goodsName;
}
