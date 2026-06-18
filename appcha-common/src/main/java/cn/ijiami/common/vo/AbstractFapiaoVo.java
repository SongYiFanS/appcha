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
 * 发票返回对象
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 11:25:36
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "AbstractFapiaoVo", description = "发票返回对象父类")
public abstract class AbstractFapiaoVo implements Serializable {
    /**
     * 发票订单号集合
     */
    @ApiModelProperty("发票订单号集合")
    private String bizOrderNos;

    /**
     * 发票分类,1-普通发票,2-专票
     */
    @ApiModelProperty("发票分类,1-普通发票,2-专票")
    private Integer fapiaoClassify;
    /**
     * 发票公司名称
     */
    @ApiModelProperty("发票公司名称")
    private String companyName;
    /**
     * 发票类型,1-电子发票,2-纸质发票
     */
    @ApiModelProperty("发票类型,1-电子发票,2-纸质发票")
    private Integer fapiaoType;
    /**
     * 发票金额
     */
    @ApiModelProperty("发票金额")
    private BigDecimal fapiaoMoney;

    /**
     * 发票状态,1-待开票,2-开票中,3-已开票,4-拒绝
     */
    @ApiModelProperty("发票状态,1-待开票,2-开票中,3-已开票,4-拒绝")
    private Integer fapiaoStatus;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

}
