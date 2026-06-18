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

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ApiModel(value = "PayOrderVo", description = "订单返回对象")
public class PayOrderVo implements Serializable {

    /**
     * 业务主键
     */
    @ApiModelProperty(value = "自增ID")
    private Long id;

    @ApiModelProperty(value = "用户ID")
    private Long userId;

    @ApiModelProperty(value = "服务client_id")
    private String clientId;

    @ApiModelProperty(value = "业务订单")
    private String bizOrderNo;

    @ApiModelProperty(value = "支付订单号")
    private String orderNo;

    @ApiModelProperty(value = "支付通道(1-官方)")
    private Integer sdkType;

    @ApiModelProperty(value = "支付渠道/方式,1-支付宝,2-微信")
    private Integer payType;

    @ApiModelProperty(value = "总金额")
    private BigDecimal orderMoney;

    @ApiModelProperty(value = "折扣比例")
    private Double discountRatio;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal realMoney;

    @ApiModelProperty(value = "商品名称")
    private String goodsName;

    @ApiModelProperty(value = "商品id")
    private Integer goodsId;

    @ApiModelProperty(value = "ios商品id")
    private String iosGoodsId;

    @ApiModelProperty(value = "商品详情")
    private String goodsDesc;

    @ApiModelProperty(value = "状态 0-未支付、1-已支付、2-支付失败、3-已退款、4-已关闭")
    private Integer payStatus;

    @ApiModelProperty(value = "支付二维码地址")
    private String payQrCode;

    @ApiModelProperty(value = "支付拓展参数")
    private String extendParams;

    @ApiModelProperty(value = "支付时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime payTime;

    @ApiModelProperty(value = "通知业务时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime noticeBizTime;

    @ApiModelProperty(value = "回调次数")
    private Integer noticeNumber;

    @ApiModelProperty(value = "回调通知业务url(-1=不需要通知业务即成功)")
    private String noticeUrl;

    @ApiModelProperty(value = "通知状态：0.未通知 1.通知成功 2.通知失败")
    private Integer noticeStatus;

    @ApiModelProperty(value = "通知描述")
    private String noticeMsg;

    @ApiModelProperty(value = "退回金额")
    private BigDecimal alreadyRefundMoney;

    @ApiModelProperty(value = "退款时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;

    @ApiModelProperty(value = "用户显示状态 2-不显示、1-显示")
    private Integer isShow;

    @ApiModelProperty(value = "发票状态,0-未申请,1-待开票,2-开票中,3-已开票,4-拒绝")
    private Integer fapiaoStatus;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private LocalDateTime updatedTime;

    /**
     * 修改人
     */
    @ApiModelProperty(value = "修改人")
    private Long updatedBy;

    /**
     * 收款人
     */
    @ApiModelProperty("收款人")
    private String payee;

}
