package cn.ijiami.appcha.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * @author dzy
 * 发送钉钉配置
 */
@Configuration
@Data
public class DingTalkConfig {

    @Value("${notify.dingtalk.enable:false}")
    private boolean robotEnable;
    @Value("${notify.dingtalk.access-token:}")
    private String accessToken;
    @Value("${notify.dingtalk.sign-secret:}")
    private String signSecret;
    @Value("${notify.dingtalk.enable-signature:true}")
    private boolean enableSignature;
}
