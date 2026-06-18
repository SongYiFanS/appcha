package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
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
@ApiModel(value = "FapiaoDetailDTO", description = "查询发票详情参数对象")
public class FapiaoDetailDTO implements Serializable {

    /**
     * 发票编号
     */
    @ApiModelProperty("发票编号")
    private String bizFapiaoNo;

    /**
     * 用户id
     */
    @ApiModelProperty("用户id")
    @NotNull(message = "用户id为空")
    private Long userId;

    /**
     * 用户显示状态 2-不显示、1-显示
     */
    @ApiModelProperty("用户显示状态 2-不显示、1-显示")
    private Integer isShow;

    /**
     * 业务订单号
     */
    @ApiModelProperty("业务订单号")
    private String bizOrderNo;

}
