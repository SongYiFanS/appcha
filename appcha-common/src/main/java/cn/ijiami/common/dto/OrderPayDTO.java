package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 * 添加订单参数对象
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 10:37:36
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OrderPayDTO", description = "订单支付参数对象")
public class OrderPayDTO implements Serializable {

    /**
     * 支付渠道/方式,1-支付宝,2-微信
     * 必填
     */
    @ApiModelProperty("支付渠道/方式,1-支付宝,2-微信")
    @NotNull(message = "支付渠道为空")
    private Integer payType;
    /**
     * 业务订单
     */
    @ApiModelProperty("业务订单")
    @NotBlank(message = "业务订单为空")
    private String bizOrderNo;
}
