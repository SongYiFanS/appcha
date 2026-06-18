package cn.ijiami.pay.strategy.enums;

import lombok.Getter;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月21日 18:28:17
 */
@Getter
public enum PayMethodEnum {
    /**
     * 订单二维码支付
     */
    ORDER_QRCODE_PAY("order.qrcode.pay"),
    /**
     * 订单查询
     */
    ORDER_QUERY("order.query"),

    /**
     * 关闭订单
     */
    ORDER_CLOSE_PAY("order.close.pay"),

    /**
     * 订单退款
     */
    ORDER_REFUND("order.refund"),

    /**
     * 订单退款查询
     */
    ORDERREFUNDQUERY("order.refund.query"),

    /**
     * 签名计算
     */
    SIGNATURE("signature"),

    /**
     * 回调通知校验签名
     */
    CALLBACK_VALID_SIGNATURE("callback.valid.signature"),

    /**
     * app支付回调
     */
    APP_CALLBACK_VALID_SIGNATURE("app.callback.valid.signature");

    ;

    private String method;

    PayMethodEnum(String method){
        this.method = method;
    }
}
