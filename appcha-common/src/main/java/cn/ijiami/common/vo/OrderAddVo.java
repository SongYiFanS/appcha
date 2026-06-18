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
@ApiModel(value = "OrderAddVo", description = "订单添加参数对象")
public class OrderAddVo extends AbstractOrderVo {

    /**
     * 收款人
     */
    @ApiModelProperty("收款人")
    private String payee;

    /**
     * 状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭
     */
    @ApiModelProperty("状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭")
    private Integer payStatus;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    private Long userId;
}
