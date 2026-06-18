package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月22日 16:58:30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ApiModel(value = "OrderListVo", description = "订单列表参数对象")
public class OrderListVo extends AbstractOrderVo {

    /**
     * 支付通道(1-官方)
     */
    @ApiModelProperty("支付通道(1-官方)")
    private Integer sdkType;
    /**
     * 支付渠道/方式,1-支付宝,2-微信
     */
    @ApiModelProperty("支付渠道/方式,1-支付宝,2-微信")
    private Integer payType;
    /**
     * 支付状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭
     */
    @ApiModelProperty("支付状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭")
    private Integer payStatus;
    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 用户显示状态 2-不显示、1-显示
     */
    @ApiModelProperty("用户显示状态 2-不显示、1-显示")
    private Integer isShow;

    /**
     * 支付订单号
     */
    @ApiModelProperty("支付订单号")
    private String orderNo;

    /**
     * 发票状态,0-未申请,1-待开票,2-开票中,3-已开票,4-拒绝
     */
    @ApiModelProperty(value = "发票状态,0-未申请,1-待开票,2-开票中,3-已开票,4-拒绝")
    private Integer fapiaoStatus;
}
