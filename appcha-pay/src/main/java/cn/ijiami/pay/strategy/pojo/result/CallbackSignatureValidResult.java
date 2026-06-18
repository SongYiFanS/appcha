package cn.ijiami.pay.strategy.pojo.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author cyl
 * @title: CallbackSignatureValidResult
 * @projectName
 * @description: TODO
 * @date 2023年4月4日 11:26:34
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CallbackSignatureValidResult {

    /**
     * 签名结果
     */
    private Boolean validFlag;

    /**
     * 交易状态
     */
    private Boolean tradeStatus;

    /**
     * 自身业务订单
     */
    private String bizOrderNo;

    /**
     * 支付宝/微信生成的订单号
     */
    private String orderNo;


    /**
     * 第三方（渠道）账号（微信openid、支付宝buyer_id）
     */
    private String channelBuyerId;

    /**
     * 支付时间
     */
    private Date payTime;

    /**
     * 第三方支付通知时间
     */
    private Date thirdPayNoticeTime;

    /*********************************以下是渠道回调通知对应结果***************************************/
    /**
     * 回调成功字符串
     */
    private String callbackSuccess;

    /**
     * 回调失败字符串
     */
    private String callbackFail;
}
