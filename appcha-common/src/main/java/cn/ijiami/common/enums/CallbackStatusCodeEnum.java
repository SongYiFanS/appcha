package cn.ijiami.common.enums;

import lombok.Getter;

/**
 * @author cyl
 * @title: CallbackStatusCodeEnum
 * @projectName
 * @description: 回调通知状态码
 * @date 2023年4月4日 11:26:46
 */
@Getter
public enum CallbackStatusCodeEnum {

    /**
     * 支付宝回调成功状态码
     */
    ALI_SUCCESS("success"),

    /**
     * 支付宝回调失败状态码
     */
    ALI_FAIL("fail"),

    /**
     * 微信回调成功状态码
     */
    WX_SUCCESS("SUCCESS"),

    /**
     * 微信回调失败状态码
     */
    WX_FAIL("FAIL")


    ;

    private String code;

    CallbackStatusCodeEnum(String code){
        this.code = code;
    }
}
