package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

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
@ApiModel(value = "FapiaoDetailsVo", description = "发票详情返回对象")
public class FapiaoDetailsVo extends FapiaoListVo {

    /**
     * 纳税人识别号
     */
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

    /**
     * 收件人电话
     */
    @ApiModelProperty("收件人电话")
    private String receiveTel;

    /**
     * 发票留言（拒绝理由）
     */
    @ApiModelProperty("发票留言（拒绝理由/发票URL）")
    private String fapiaoMessage;

    /**
     * 发票凭证地址(多张)
     */
    @ApiModelProperty("发票凭证地址(多张)")
    private List<String> fapiaoVoucherUrl;

}
