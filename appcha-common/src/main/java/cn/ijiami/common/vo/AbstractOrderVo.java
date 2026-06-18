package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 * 订单返回对象
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 11:25:36
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AbstractOrderVo", description = "订单返回对象父类")
public abstract class AbstractOrderVo implements Serializable {

    /**
     * 业务订单
     */
    @ApiModelProperty("业务订单")
    private String bizOrderNo;

    /**
     * 总金额
     */
    @ApiModelProperty("总金额")
    private BigDecimal orderMoney;

    /**
     * 折扣比列
     */
    @ApiModelProperty("折扣比列")
    private Double discountRatio;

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

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;


    /**
     * 商品名称
     */
    @ApiModelProperty("商品id")
    private String goodsId;

}
