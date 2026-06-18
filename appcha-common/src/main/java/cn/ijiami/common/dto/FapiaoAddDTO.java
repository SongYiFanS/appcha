package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月28日 09:41:59
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "FapiaoAddDTO", description = "发票添加参数对象")
public class FapiaoAddDTO extends BatchDTO {

    /**
     * 发票分类,1-普通发票,2-专票
     */
    @NotNull(message = "发票分类为空")
    @ApiModelProperty("发票分类,1-普通发票,2-专票")
    private Integer fapiaoClassify;
    /**
     * 发票公司名称
     */
    @NotBlank(message = "公司名称为空")
    @ApiModelProperty("发票公司名称")
    private String companyName;

    /**
     * 纳税人识别号
     */
    @NotBlank(message = "纳税人识别号为空")
    @ApiModelProperty("纳税人识别号")
    private String taxpayNo;

    /**
     * 公司地址
     */
    @ApiModelProperty("公司地址")
    private String companyAddress;

    /**
     * 公司电话
     */
    @ApiModelProperty("公司电话")
    private String companyTel;

    /**
     * 开户行
     */
    @ApiModelProperty("开户行")
    private String openBank;

    /**
     * 银行账户
     */
    @ApiModelProperty("银行账户")
    private String bankAccount;

    /**
     * 发票类型,1-电子发票,2-纸质发票
     */
    @NotNull(message = "发票类型为空")
    @ApiModelProperty("发票类型,1-电子发票,2-纸质发票")
    private Integer fapiaoType;

    /**
     * 收件人电话
     */
    @NotBlank(message = "收件人电话为空")
    @ApiModelProperty("收件人电话")
    private String receiveTel;

    /**
     * 收件人邮箱
     */
    @ApiModelProperty("收件人邮箱")
    private String receiveEmail;

    /**
     * 收件人名称
     */
    @ApiModelProperty("收件人名称")
    private String receiveUserName;

    /**
     * 收件人地址
     */
    @ApiModelProperty("收件人地址")
    private String receiveAddress;


    @ApiModelProperty("用户id")
    @NotNull(message = "用户id为空")
    private Long userId;
}
