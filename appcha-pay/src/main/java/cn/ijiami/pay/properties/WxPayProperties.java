package cn.ijiami.pay.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Description:对应yml文件中的com下的wxpay文件配置
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2022年11月28日 11:23:53
 */
@Component
@ConfigurationProperties(prefix = "ijiami.payservice.wxpay")
@Data
public class WxPayProperties {

    /**
     * appid
     */
    String appId;

    /**
     * 手机端appId
     */
    String appId1;

    /**
     * 小程序appId
     */
    String miniAppId;
    /**
     * 商户号
     */
    String merchantId;
    /**
     * 商户证书序列号
     */
    String merchantSerialNumber;
    /**
     * 商户API私钥路径
     */
    String privateKeyPath;
    /**
     * 商户APIV3密钥
     */
    String apiV3key;

    /**
     * 回调地址
     * @return
     */
    String payCallbackUrl;

    /**
     * app支付回调地址
     */
    String appPayCallbackUrl;

    /**
     * 小程序支付回调地址
     */
    String miniPayCallbackUrl;
}
