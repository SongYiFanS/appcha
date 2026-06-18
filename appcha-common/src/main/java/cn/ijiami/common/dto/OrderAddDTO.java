package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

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
@ApiModel(value = "OrderAddDTO", description = "订单添加参数对象")
public class OrderAddDTO implements Serializable {

    /**
     * 服务ID
     */
    @NotBlank(message = "服务ID不能为空")
    @ApiModelProperty("服务ID由系统分配")
    private String clientId;

    /**
     * 总金额
     * 必填
     */
    @NotNull(message = "总金额不能为空")
    @ApiModelProperty("总金额")
    @DecimalMin(value = "0.01",message = "总金额不能小于0.01")
    private BigDecimal orderMoney;

    @NotNull(message = "折扣比例不能为空")
    @ApiModelProperty(value = "折扣比例")
    @DecimalMax(value = "1",message = "折扣比例不能大于1")
    @DecimalMin(value = "0.01",message = "折扣比例不能小于0.01")
    private Double discountRatio;
    /**
     * 实付金额
     * 必填
     */
    @NotNull(message = "实付金额不能为空")
    @ApiModelProperty("实付金额")
    @DecimalMin(value = "0.01",message = "实付金额不能小于0.01")
    private BigDecimal realMoney;

    /**
     * 商品名称
     * 必填
     */
    @NotBlank(message = "商品名称不能为空")
    @ApiModelProperty("商品名称")
    @Length(min = 1,max = 50,message = "商品名称不能低于1长度，大于50长度")
    private String goodsName;

    /**
     * 商品详情
     * 可为空
     */
    @ApiModelProperty("商品详情")
    private String goodsDesc;

    /**
     * 支付拓展参数
     * 可为空
     */
    @ApiModelProperty("支付拓展参数")
    private String extendParams;

    @ApiModelProperty("用户id")
    @NotNull(message = "用户id为空")
    private Long userId;
}
