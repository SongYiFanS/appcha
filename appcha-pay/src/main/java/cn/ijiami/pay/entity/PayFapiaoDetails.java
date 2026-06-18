package cn.ijiami.pay.entity;

import cn.ijiami.auth.entity.DbEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 
 * </p>
 *
 * @author cyl
 * @since 2023-03-27
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_fapiao_details")
@ApiModel(value="PayFapiaoDetails对象", description="")
public class PayFapiaoDetails extends DbEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "发票订单")
    @TableField("biz_fapiao_no")
    private String bizFapiaoNo;

    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "发票金额")
    @TableField("fapiao_money")
    private BigDecimal fapiaoMoney;

    @ApiModelProperty(value = "发票订单号")
    @TableField("biz_order_nos")
    private String bizOrderNos;

    @ApiModelProperty(value = "发票分类,1-普通发票,2-专票")
    @TableField("fapiao_classify")
    private Integer fapiaoClassify;

    @ApiModelProperty(value = "发票类型,1-电子发票,2-纸质发票")
    @TableField("fapiao_type")
    private Integer fapiaoType;

    @ApiModelProperty(value = "发票公司名称")
    @TableField("company_name")
    private String companyName;

    @ApiModelProperty(value = "纳税人识别号")
    @TableField("taxpay_no")
    private String taxpayNo;

    @ApiModelProperty(value = "公司地址")
    @TableField("company_address")
    private String companyAddress;

    @ApiModelProperty(value = "公司电话")
    @TableField("company_tel")
    private String companyTel;

    @ApiModelProperty(value = "开户行")
    @TableField("open_bank")
    private String openBank;

    @ApiModelProperty(value = "银行账户")
    @TableField("bank_account")
    private String bankAccount;

    @ApiModelProperty(value = "收件人名称")
    @TableField("receive_user_name")
    private String receiveUserName;

    @ApiModelProperty(value = "收件人地址")
    @TableField("receive_address")
    private String receiveAddress;

    @ApiModelProperty(value = "收件人电话")
    @TableField("receive_tel")
    private String receiveTel;

    @ApiModelProperty(value = "收件人邮箱")
    @TableField("receive_email")
    private String receiveEmail;

    @ApiModelProperty(value = "发票状态,1-待开票,2-开票中,3-已开票,4-拒绝")
    @TableField("fapiao_status")
    private Integer fapiaoStatus;

    @ApiModelProperty(value = "发票留言（拒绝理由）")
    @TableField("fapiao_message")
    private String fapiaoMessage;

    @ApiModelProperty(value = "开票人")
    @TableField("fapiao_handler")
    private String fapiaoHandler;

    @ApiModelProperty(value = "开票完成时间")
    @TableField("fapiao_finish_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime fapiaoFinishTime;

    @ApiModelProperty(value = "用户显示状态 2-不显示、1-显示")
    @TableField("is_show")
    private Integer isShow;


}
