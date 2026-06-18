package cn.ijiami.pay.properties;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Description:对应yml文件中的com下的alipay文件配置
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2022年11月28日 11:23:53
 */
@Component
@ConfigurationProperties(prefix = "ijiami.payservice.alipay")
@Data
public class AliPayProperties {

    /**
     *
     */
    /**
     *开放平台上创建的应用的ID
     */
    String appId;

    /**
     * 手机端appI
     */
    String appId1;
    /**
     *商户私钥
     */
    String privateKey;

    /**
     * app商户私钥
     */
    String privateKey1;

    /**
     *支付宝公钥字符串（公钥模式下设置，证书模式下无需设置）
     */
    String alipayPublicKey;

    /**
     *敏感信息对称加密算法密钥:默认AES
     */
    String serverUrl;

    /**
     * 回调地址
     * @return
     */
    String payCallbackUrl;


    /**
     * app支付回调地址
     */
    String appPayCallbackUrl;
}
