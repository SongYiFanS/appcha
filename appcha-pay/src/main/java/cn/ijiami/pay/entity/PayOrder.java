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
 * @since 2023-03-20
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("pay_order")
@ApiModel(value="PayOrder对象", description="")
public class PayOrder extends DbEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户ID")
    @TableField("user_id")
    private Long userId;

    @ApiModelProperty(value = "服务client_id")
    @TableField("client_id")
    private String clientId;

    @ApiModelProperty(value = "业务订单")
    @TableField("biz_order_no")
    private String bizOrderNo;

    @ApiModelProperty(value = "支付订单号")
    @TableField("order_no")
    private String orderNo;

    @ApiModelProperty(value = "支付通道(1-官方)")
    @TableField("sdk_type")
    private Integer sdkType;

    @ApiModelProperty(value = "支付渠道/方式,1-支付宝,2-微信")
    @TableField("pay_type")
    private Integer payType;

    @ApiModelProperty(value = "总金额")
    @TableField("order_money")
    private BigDecimal orderMoney;

    @ApiModelProperty(value = "折扣比例")
    @TableField("discount_ratio")
    private Double discountRatio;

    @ApiModelProperty(value = "实付金额")
    @TableField("real_money")
    private BigDecimal realMoney;

    @ApiModelProperty(value = "商品名称")
    @TableField("goods_name")
    private String goodsName;

    @ApiModelProperty(value = "商品详情")
    @TableField("goods_desc")
    private String goodsDesc;

    @ApiModelProperty(value = "状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭")
    @TableField("pay_status")
    private Integer payStatus;

    @ApiModelProperty(value = "支付二维码地址")
    @TableField("pay_qr_code")
    private String payQrCode;

    @ApiModelProperty(value = "支付拓展参数")
    @TableField("extend_params")
    private String extendParams;

    @ApiModelProperty(value = "支付时间")
    @TableField("pay_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "通知业务时间")
    @TableField("notice_biz_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime noticeBizTime;

    @ApiModelProperty(value = "回调次数")
    @TableField("notice_number")
    private Integer noticeNumber;

    @ApiModelProperty(value = "回调通知业务url(-1=不需要通知业务即成功)")
    @TableField("notice_url")
    private String noticeUrl;

    @ApiModelProperty(value = "通知状态：0.未通知 1.通知成功 2.通知失败")
    @TableField("notice_status")
    private Integer noticeStatus;

    @ApiModelProperty(value = "通知描述")
    @TableField("notice_msg")
    private String noticeMsg;

    @ApiModelProperty(value = "退回金额")
    @TableField("already_refund_money")
    private BigDecimal alreadyRefundMoney;

    @ApiModelProperty(value = "退款时间")
    @TableField("refund_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;

    @ApiModelProperty(value = "用户显示状态 2-不显示、1-显示")
    @TableField("is_show")
    private Integer isShow;

    @ApiModelProperty(value = "发票状态,0-未申请,1-待开票,2-开票中,3-已开票,4-拒绝")
    @TableField("fapiao_status")
    private Integer fapiaoStatus;

}
