package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 * 添加订单参数对象
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 10:37:36
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "OrderListDTO", description = "订单列表参数对象")
public class OrderListDTO extends Pager implements Serializable {
    /**
     * 订单编号或者订单名称
     */
    @ApiModelProperty("订单编号或者订单名称")
    private String orderQuery;

    /**
     * 支付渠道/方式,1-支付宝,2-微信
     */
    @ApiModelProperty("付渠道/方式,1-支付宝,2-微信")
    private Integer payType = null;

    /**
     * 支付状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭
     */
    @ApiModelProperty("支付状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭")
    private Integer payStatus = null;

    /**
     * 开始时间
     */
    @ApiModelProperty("开始时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty("结束时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    @NotNull(message = "用户id为空")
    private Long userId;
}
