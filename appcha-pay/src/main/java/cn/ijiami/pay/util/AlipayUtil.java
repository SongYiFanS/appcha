package cn.ijiami.pay.util;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月20日 11:00:22
 */
public class AlipayUtil {

    public static void main(String[] args) throws Exception {

//        ApiClient defaultClient = com.alipay.v3.Configuration.getDefaultApiClient();
//        defaultClient.setBasePath("https://openapi.alipay.com");
//        defaultClient.setAlipayConfig(getAlipayConfig());
//
//        //实例化客户端
//        AlipayTradeApi apiInstance = new AlipayTradeApi(defaultClient);
//
//        AlipayTradePrecreateModel alipayTradePrecreateModel =
//                new AlipayTradePrecreateModel().outTradeNo("20210817010101001")
//                        .totalAmount("800").subject("测试商品")
//                        .productCode("FAST_INSTANT_TRADE_PAY").qrCodeTimeoutExpress("30m")
//                        .passbackParams("111").notifyUrl("回调通知");
//        //发起调用
//        try {
//            AlipayTradePrecreateResponseModel result = apiInstance.precreate(alipayTradePrecreateModel);
////            QrCodePayResult qrCodePayResult =
////                    QrCodePayResult.builder().qrCode(result.getQrCode()).bizOrderNo(result.getOutTradeNo()).build();
//            System.out.println(result.getQrCode());
//        } catch (ApiException e) {
//            System.err.println("Exception when calling AlipayTradeApi#precreate");
//            System.err.println("Status code: " + e.getCode());
//            System.err.println("Reason: " + e.getResponseBody());
//            System.err.println("Response headers: " + e.getResponseHeaders());
//            e.printStackTrace();
//        }
        String privateKey  = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCQPcMLslEXtjAjFuz7j3LV6BHe+BLXxxt2VuhyFVwxlDrsMRKh1HBT1XwoV2AJiWVxVkAo0NcnYRg5nBulQJiKqxuNN0gj8z8CSPTbRZt2d2g9i5E5kayQUleVpSKDClTl/XdPkJw3gN41iuDmybaOdKtTho7oq+NUZ5ACe3FJW0DWYVs4hqtBAXIreUvzwhT7nCsF+/pcmWtQkLEB8ODjagGmhMl70bBzKGRDIkOfGJdYmEsrUKApcI6XNf5PJIV0rH/DOyAUPKZnos7SroXmIvOfvi51b/NiLm6Tmpu2FJhNGK24E4s0jEMW8zWmWMxUecomhmGH5xnoLKhafKXrAgMBAAECggEAMlkcqAyKOdiiXN03w2eDEh97fXTiPueFMn2LjabfE39GQgOvGUXqH5k5SWuWXj3TZwhQRO8A6wH9Tr6q97fghybK6zQMvl+98rI8pf1aErQDctgwzQOIVKgpYlbOASeuEsmyx9cWcFlPNylO78AhNQCMfQ9O+vBk3aV4oyUrmgr1RV1ib1FufK7PP8PjGD5RWLEY264rhRKOVcj7wlUkUXWgITJ0JXWLLBJRjZvPfdXeAS8ZGbmu5piKYaooTD5BOy5HTB4CdXgtz3JrgDFjG1MpVtzHxAc92jm1ZMlRHWRRwxNlTiB90xk2PVS5gIeMCdWKEKd6niI9FEqZ0mdxgQKBgQDXVIyA9cMvv66+JLzpaN297xASWK6Z68U+JLn44CKPxlK1hvttwKqj3dLVcBqQCU0XREDC9qL4dQ8aPTayAOC0p3fa8xHIwYL3eOw6DSNbkRQ1Iv06PUOqmKZ/OwUHicERcjmhlnH2hC0++5tBzQttUMDo/OvBStUMF82HqSP9uwKBgQCre/uHtbd3OqCuZvD+ilbICsYud8bIeoToXdjC1oyTMxe6KftxwWaEIJ7FqPACcHKDW5em525O77KwQ751jOeWUy/fBehFg2XlGZf5l/cB5zp4XZ6i1MPrqeNvVyqS47Rb2CwrfkVHqALg8Hjdz7YQzEmwb40pD6vS7BVhGHddkQKBgQCFwgl9WiyjDoj3qE6JFxEXGNd87gWXq3NcxOeZB3Gwqdta07x/Ur0tCXAcEYUOkBiJKWapNRfLCrwU6o19STpMPfMf2PnlIP+/xifHb73U9Wv+DfwLH19XK3fRdNIM+q8prTDLhW7JWRXaF+U7nKlKgG00zVeNPHTXDDop2RF4XQKBgANRXsh9Z5NS+xDkxPznyE4Oh08W2i2+0Rt91VfPtuCSOH9NmKPWzhj4WJoSbrJdYpnQB9se1y+Hy7lFVkYH9+McsOxrvNa7eBk6qYoWupy60JLLnOohm7jPjKr20MgOx8qPICunQcflJEkd3fjMsAUbLsHPJrgIqZZnIvLB+m1BAoGBAMPL7mrFf+yES9ZloEID80IPYiWWrF7tA17fykPlaIANFw6YZxbfCfVnNZzsaSAM8jXe2VRChxfv0W8zqgRHE1rz88aDp9MCQYIAyIGet6qz4TiL7+Sozf+rfrMlNq1ToPThQgZzTXluRoSOUN32BZJl+wKBGj4Brb66g8DCk6vb";
        String alipayPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwfuXaYkMz+L2kD6fEiGSNKYMyJsngtPMOGIMwAy33yGxVRoxdlwVKpCILIan3pYKFkFyOOs3MEHNEQBBaNZUZ4ZfvjGGrA0tc9EqDKCf1W1YDFY5S4M3Devmw+aSjsvrKJzyJp0vCQy6HMEeuPcpXoN6b0tv1EiFT+21tD5poxFs9dP8tki5Thx98XCvlohk6tUQ4h9eiRy2ft/A340lx5hMhDSMR5E2z4DqPCYfB8IivIK51TWJvUy4skwuQLLzw/hPD/SRIJ+fQLYBRdTEgfi/TmhZJRHog3c9PysYbCPQz/TJnDIPfYDx2fXKkezvgaXkoN7lqP3mWVhaZM6BvQIDAQAB";
        String appId = "2021005111612858";
        // 配置参数
//        String appId = "你的APPID";
//        String privateKey = "你的应用私钥";
//        String alipayPublicKey = "支付宝公钥";
        String serverUrl = "https://openapi.alipay.com/gateway.do";
        String format = "json";
        String charset = "UTF-8";
        String signType = "RSA2";

        // 使用SDK生成支付客户端
        AlipayClient alipayClient = new DefaultAlipayClient(serverUrl, appId, privateKey, format, charset, alipayPublicKey, signType);

        // 创建二维码支付请求
        AlipayTradePrecreateRequest precreateRequest = new AlipayTradePrecreateRequest();
//        precreateRequest.setBizContent("{" +
//                "\"out_trade_no\":\"20150320010101001\"," +
//                "\"total_amount\":88.88," +
//                "\"subject\":\"Iphone6\"," +
//                "\"seller_id\":\"2088102169834338\"," +
//                "\"body\":\"Iphone6 16G\"" +
//                "}");
        AlipayTradePrecreateModel alipayTradePrecreateModel =
                new AlipayTradePrecreateModel();
        alipayTradePrecreateModel.setOutTradeNo("20210817010101001");
        alipayTradePrecreateModel.setTotalAmount("800");
        alipayTradePrecreateModel.setSubject("测试商品");
//        alipayTradePrecreateModel.setProductCode("FAST_INSTANT_TRADE_PAY");
//        alipayTradePrecreateModel.setQrCodeTimeoutExpress("30m");
        alipayTradePrecreateModel.setPassbackParams("111");
        precreateRequest.setBizModel(alipayTradePrecreateModel);

        // 发起支付请求
        try {
            AlipayTradePrecreateResponse precreateResponse = alipayClient.execute(precreateRequest);


            if(precreateResponse.isSuccess()){
                System.out.println(precreateResponse.getQrCode());
//                AlipayTradePayRequest payRequest = new AlipayTradePayRequest();
//                payRequest.setBizContent("{" +
//                        "\"out_trade_no\":\"20150320010101001\"," +
//                        "\"total_amount\":88.88," +
//                        "\"subject\":\"Iphone6\"," +
//                        "\"seller_id\":\"2088102169834338\"," +
//                        "\"body\":\"Iphone6 16G\"," +
//                        "\"qr_code\":precreateResponse.getQrCode()}" +
//                        "}");
//
//                // 发起支付，这里需要用户扫描二维码进行支付
//                String result = alipayClient.sdkExecute(payRequest).getBody();
//                System.out.println(result);
            } else {
                // 处理错误
                System.err.println("创建预订单失败：" + precreateResponse.getSubCode() + " - " + precreateResponse.getSubMsg());
            }
        } catch (AlipayApiException e) {
            e.printStackTrace();
        }
    }

//    private static AlipayConfig getAlipayConfig() {
//        String privateKey  = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCQPcMLslEXtjAjFuz7j3LV6BHe+BLXxxt2VuhyFVwxlDrsMRKh1HBT1XwoV2AJiWVxVkAo0NcnYRg5nBulQJiKqxuNN0gj8z8CSPTbRZt2d2g9i5E5kayQUleVpSKDClTl/XdPkJw3gN41iuDmybaOdKtTho7oq+NUZ5ACe3FJW0DWYVs4hqtBAXIreUvzwhT7nCsF+/pcmWtQkLEB8ODjagGmhMl70bBzKGRDIkOfGJdYmEsrUKApcI6XNf5PJIV0rH/DOyAUPKZnos7SroXmIvOfvi51b/NiLm6Tmpu2FJhNGK24E4s0jEMW8zWmWMxUecomhmGH5xnoLKhafKXrAgMBAAECggEAMlkcqAyKOdiiXN03w2eDEh97fXTiPueFMn2LjabfE39GQgOvGUXqH5k5SWuWXj3TZwhQRO8A6wH9Tr6q97fghybK6zQMvl+98rI8pf1aErQDctgwzQOIVKgpYlbOASeuEsmyx9cWcFlPNylO78AhNQCMfQ9O+vBk3aV4oyUrmgr1RV1ib1FufK7PP8PjGD5RWLEY264rhRKOVcj7wlUkUXWgITJ0JXWLLBJRjZvPfdXeAS8ZGbmu5piKYaooTD5BOy5HTB4CdXgtz3JrgDFjG1MpVtzHxAc92jm1ZMlRHWRRwxNlTiB90xk2PVS5gIeMCdWKEKd6niI9FEqZ0mdxgQKBgQDXVIyA9cMvv66+JLzpaN297xASWK6Z68U+JLn44CKPxlK1hvttwKqj3dLVcBqQCU0XREDC9qL4dQ8aPTayAOC0p3fa8xHIwYL3eOw6DSNbkRQ1Iv06PUOqmKZ/OwUHicERcjmhlnH2hC0++5tBzQttUMDo/OvBStUMF82HqSP9uwKBgQCre/uHtbd3OqCuZvD+ilbICsYud8bIeoToXdjC1oyTMxe6KftxwWaEIJ7FqPACcHKDW5em525O77KwQ751jOeWUy/fBehFg2XlGZf5l/cB5zp4XZ6i1MPrqeNvVyqS47Rb2CwrfkVHqALg8Hjdz7YQzEmwb40pD6vS7BVhGHddkQKBgQCFwgl9WiyjDoj3qE6JFxEXGNd87gWXq3NcxOeZB3Gwqdta07x/Ur0tCXAcEYUOkBiJKWapNRfLCrwU6o19STpMPfMf2PnlIP+/xifHb73U9Wv+DfwLH19XK3fRdNIM+q8prTDLhW7JWRXaF+U7nKlKgG00zVeNPHTXDDop2RF4XQKBgANRXsh9Z5NS+xDkxPznyE4Oh08W2i2+0Rt91VfPtuCSOH9NmKPWzhj4WJoSbrJdYpnQB9se1y+Hy7lFVkYH9+McsOxrvNa7eBk6qYoWupy60JLLnOohm7jPjKr20MgOx8qPICunQcflJEkd3fjMsAUbLsHPJrgIqZZnIvLB+m1BAoGBAMPL7mrFf+yES9ZloEID80IPYiWWrF7tA17fykPlaIANFw6YZxbfCfVnNZzsaSAM8jXe2VRChxfv0W8zqgRHE1rz88aDp9MCQYIAyIGet6qz4TiL7+Sozf+rfrMlNq1ToPThQgZzTXluRoSOUN32BZJl+wKBGj4Brb66g8DCk6vb";
//        String alipayPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwfuXaYkMz+L2kD6fEiGSNKYMyJsngtPMOGIMwAy33yGxVRoxdlwVKpCILIan3pYKFkFyOOs3MEHNEQBBaNZUZ4ZfvjGGrA0tc9EqDKCf1W1YDFY5S4M3Devmw+aSjsvrKJzyJp0vCQy6HMEeuPcpXoN6b0tv1EiFT+21tD5poxFs9dP8tki5Thx98XCvlohk6tUQ4h9eiRy2ft/A340lx5hMhDSMR5E2z4DqPCYfB8IivIK51TWJvUy4skwuQLLzw/hPD/SRIJ+fQLYBRdTEgfi/TmhZJRHog3c9PysYbCPQz/TJnDIPfYDx2fXKkezvgaXkoN7lqP3mWVhaZM6BvQIDAQAB";
//        AlipayConfig alipayConfig = new AlipayConfig();
////        alipayConfig.setServerUrl("https://openapi.alipay.com/gateway.do");
//        alipayConfig.setAppId("2021005111612858");
//        alipayConfig.setPrivateKey(privateKey);
//        alipayConfig.setAlipayPublicKey(alipayPublicKey);
//        alipayConfig.setEncryptType("RSA2");
//        return alipayConfig;
//    }
}