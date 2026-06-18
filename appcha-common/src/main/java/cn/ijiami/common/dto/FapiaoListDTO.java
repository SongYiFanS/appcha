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
@ApiModel(value = "FapiaoListDTO", description = "发票列表参数对象")
public class FapiaoListDTO extends Pager implements Serializable {

    /**
     * 发票编号或者订单编号
     */
    @ApiModelProperty("发票编号或者订单编号")
    private String fapiaoQuery;

    /**
     * 发票分类,1-普通发票,2-专票
     */
    @ApiModelProperty("发票分类,1-普通发票,2-专票")
    private Integer fapiaoClassify;

    /**
     * 发票类型,1-电子发票,2-纸质发票
     */
    @ApiModelProperty("发票类型,1-电子发票,2-纸质发票")
    private Integer fapiaoType;

    /**
     * 发票状态,1-待开票,2-开票中,3-已开票,4-拒绝
     */
    @ApiModelProperty("发票状态,1-待开票,2-开票中,3-已开票,4-拒绝")
    private Integer fapiaoStatus;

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
