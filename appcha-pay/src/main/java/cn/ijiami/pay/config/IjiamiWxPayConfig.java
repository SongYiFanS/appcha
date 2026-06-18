package cn.ijiami.pay.config;

import cn.ijiami.pay.properties.WxPayProperties;
import com.wechat.pay.java.core.Config;
import com.wechat.pay.java.core.RSAAutoCertificateConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Description:LDAP配置
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月20日 12:17:45
 */
@Configuration
@EnableConfigurationProperties(WxPayProperties.class)
public class IjiamiWxPayConfig {

    @Autowired
    private WxPayProperties wxPayProperties;

    /**
     *  SpringLdap的javaConfig注入方式
     * @return
     */
    @Bean
    public Config wxConfig() throws Exception {
        // 使用自动更新平台证书的RSA配置
        // 一个商户号只能初始化一个配置，否则会因为重复的下载任务报错
//        String privateKeyPath = LoadLibAnalysis.loadFile("cert/apiclient_cert.p12");
                Config config =
                    new RSAAutoCertificateConfig.Builder()
                        .merchantId(wxPayProperties.getMerchantId())
                        .privateKeyFromPath(wxPayProperties.getPrivateKeyPath())
                        .merchantSerialNumber(wxPayProperties.getMerchantSerialNumber())
                        .apiV3Key(wxPayProperties.getApiV3key())
                        .build();
                return config;
    }
}
