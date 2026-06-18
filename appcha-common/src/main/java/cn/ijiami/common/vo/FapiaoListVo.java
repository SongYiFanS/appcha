package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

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
@ApiModel(value = "FapiaoListVo", description = "发票列表返回对象")
public class FapiaoListVo extends AbstractFapiaoVo {

    /**
     * 用户ID
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 发票业务订单
     */
    @ApiModelProperty("发票业务订单")
    private String bizFapiaoNo;

    /**
     * 开票人
     */
    @ApiModelProperty("开票人")
    private String fapiaoHandler;

    /**
     * 开票完成时间
     */
    @ApiModelProperty("开票完成时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fapiaoFinishTime;

    /**
     * 用户显示状态 2-不显示、1-显示
     */
    @ApiModelProperty("用户显示状态 2-不显示、1-显示")
    private Integer isShow;
}
