package cn.ijiami.pay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "ijiami.payservice.iospay")
@Data
public class AppleConfig {


    /** App Store Connect Issuer ID */
    private String issuerId;

    /** App Store Connect API Key ID */
    private String keyId;

    /** p8 私钥内容（去掉 BEGIN / END） */
    private String privateKey;

    /** bundleId */
    private String bundleId;

    /** 是否沙盒 */
    private boolean sandbox;
}
