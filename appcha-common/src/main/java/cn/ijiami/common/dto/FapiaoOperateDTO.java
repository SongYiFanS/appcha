package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月29日 18:33:01
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FapiaoOperateDTO", description = "发票操作参数对象")
public class FapiaoOperateDTO implements Serializable {

    /**
     * 发票编号
     */
    @NotBlank(message = "发票为空")
    @ApiModelProperty("发票编号")
    private String bizFapiaoNo;

    /**
     * 发票人
     */
    @ApiModelProperty("发票人")
    private String fapiaoHandler;

    /**
     * 操作状态 ：FapiaoOperateEnum
     */
    @NotNull(message = "操作状态为空")
    @ApiModelProperty("操作状态 ：1是 2否 3锁定")
    private Integer operate;

    /**
     * 标记留言
     */
    @ApiModelProperty("标记留言")
    private String message;

}
