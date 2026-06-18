package cn.ijiami.pay.util;


import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.AlipayConfig;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.AlipayTradePrecreateModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import org.apache.http.HttpResponse;
import org.springframework.web.bind.annotation.RequestMapping;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class AliOtherUtil {

    public static void main(String[] args) throws Exception{

        // 初始化SDK
        AlipayClient alipayClient = new DefaultAlipayClient(getAlipayConfig());
        AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();

//        //内网穿透：1.将自己本地的ip 发布到公网上
//        request.setReturnUrl( "http://zrwmuj.natappfree.cc/#/paySuccess" );
//        //异步返回的结果 ---》当用户支付成功后，支付宝通过post请求到了你的接口的地址，将支付的参数携带，并且用户进行验签
//        request.setNotifyUrl( "http://331t2j2729.zicp.vip/notifyUrl" );
        AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
        // 设置商户订单号
        model.setOutTradeNo("20150320010101001");
        // 设置订单总金额
        model.setTotalAmount("88.88");
        // 设置订单标题
        model.setSubject("Iphone6 16G");
        // 设置产品码
        model.setProductCode("QR_CODE_OFFLINE");
        request.setBizModel(model);
        AlipayTradePrecreateResponse response = alipayClient.execute(request,"POST");
        //可以将此字符串返回到客户端，使用二维码生成工具来生成二维码图片即可
        System.out.println("支付地址："+response.getQrCode());

        if (response.isSuccess()) {
            System.out.println("调用成功");
        } else {
            System.out.println("调用失败");
        }
    }

    @RequestMapping("/returnUrl") //配置需与你的请求支付中的return_url中的路径保持一致
    public void returnUrl(HttpServletRequest request , HttpResponse httpResp) throws AlipayApiException {
        Map<String, String> stringStringMap = convertRequestParamsToMap(request);
        boolean  signVerified = AlipaySignature.rsaCheckV1(stringStringMap, "alipay_public_key", "utf-8", "RSA2");  //调用SDK验证签名
        //证书回调验签方式
        // boolean  signVerified = AlipaySignature.rsaCertCheckV1(stringStringMap, "alipay_public_key", "utf-8","RSA2");  //调用SDK验证签名

        if (signVerified){
            // TODO 验签成功后，按照支付结果异步通知中的描述，对支付结果中的业务内容进行二次校验，校验成功后在response中返回success并继续商户自身业务处理，校验失败返回failure
            System.out.println(stringStringMap);
        } else {
            // TODO 验签失败则记录异常日志，并在response中返回failure.
        }
    }

    // 将request中的参数转换成Map
    private static Map<String, String> convertRequestParamsToMap(HttpServletRequest request) {
        Map<String, String> retMap = new HashMap<String, String>();

        Set<Map.Entry<String, String[]>> entrySet = request.getParameterMap().entrySet();

        for (Map.Entry<String, String[]> entry : entrySet) {
            String name = entry.getKey();
            String[] values = entry.getValue();
            int valLen = values.length;

            if (valLen == 1) {
                retMap.put(name, values[0]);
            } else if (valLen > 1) {
                StringBuilder sb = new StringBuilder();
                for (String val : values) {
                    sb.append(",").append(val);
                }
                retMap.put(name, sb.toString().substring(1));
            } else {
                retMap.put(name, "");
            }
        }

        return retMap;
    }

    private static AlipayConfig getAlipayConfig() {
        String privateKey  = "MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCQPcMLslEXtjAjFuz7j3LV6BHe+BLXxxt2VuhyFVwxlDrsMRKh1HBT1XwoV2AJiWVxVkAo0NcnYRg5nBulQJiKqxuNN0gj8z8CSPTbRZt2d2g9i5E5kayQUleVpSKDClTl/XdPkJw3gN41iuDmybaOdKtTho7oq+NUZ5ACe3FJW0DWYVs4hqtBAXIreUvzwhT7nCsF+/pcmWtQkLEB8ODjagGmhMl70bBzKGRDIkOfGJdYmEsrUKApcI6XNf5PJIV0rH/DOyAUPKZnos7SroXmIvOfvi51b/NiLm6Tmpu2FJhNGK24E4s0jEMW8zWmWMxUecomhmGH5xnoLKhafKXrAgMBAAECggEAMlkcqAyKOdiiXN03w2eDEh97fXTiPueFMn2LjabfE39GQgOvGUXqH5k5SWuWXj3TZwhQRO8A6wH9Tr6q97fghybK6zQMvl+98rI8pf1aErQDctgwzQOIVKgpYlbOASeuEsmyx9cWcFlPNylO78AhNQCMfQ9O+vBk3aV4oyUrmgr1RV1ib1FufK7PP8PjGD5RWLEY264rhRKOVcj7wlUkUXWgITJ0JXWLLBJRjZvPfdXeAS8ZGbmu5piKYaooTD5BOy5HTB4CdXgtz3JrgDFjG1MpVtzHxAc92jm1ZMlRHWRRwxNlTiB90xk2PVS5gIeMCdWKEKd6niI9FEqZ0mdxgQKBgQDXVIyA9cMvv66+JLzpaN297xASWK6Z68U+JLn44CKPxlK1hvttwKqj3dLVcBqQCU0XREDC9qL4dQ8aPTayAOC0p3fa8xHIwYL3eOw6DSNbkRQ1Iv06PUOqmKZ/OwUHicERcjmhlnH2hC0++5tBzQttUMDo/OvBStUMF82HqSP9uwKBgQCre/uHtbd3OqCuZvD+ilbICsYud8bIeoToXdjC1oyTMxe6KftxwWaEIJ7FqPACcHKDW5em525O77KwQ751jOeWUy/fBehFg2XlGZf5l/cB5zp4XZ6i1MPrqeNvVyqS47Rb2CwrfkVHqALg8Hjdz7YQzEmwb40pD6vS7BVhGHddkQKBgQCFwgl9WiyjDoj3qE6JFxEXGNd87gWXq3NcxOeZB3Gwqdta07x/Ur0tCXAcEYUOkBiJKWapNRfLCrwU6o19STpMPfMf2PnlIP+/xifHb73U9Wv+DfwLH19XK3fRdNIM+q8prTDLhW7JWRXaF+U7nKlKgG00zVeNPHTXDDop2RF4XQKBgANRXsh9Z5NS+xDkxPznyE4Oh08W2i2+0Rt91VfPtuCSOH9NmKPWzhj4WJoSbrJdYpnQB9se1y+Hy7lFVkYH9+McsOxrvNa7eBk6qYoWupy60JLLnOohm7jPjKr20MgOx8qPICunQcflJEkd3fjMsAUbLsHPJrgIqZZnIvLB+m1BAoGBAMPL7mrFf+yES9ZloEID80IPYiWWrF7tA17fykPlaIANFw6YZxbfCfVnNZzsaSAM8jXe2VRChxfv0W8zqgRHE1rz88aDp9MCQYIAyIGet6qz4TiL7+Sozf+rfrMlNq1ToPThQgZzTXluRoSOUN32BZJl+wKBGj4Brb66g8DCk6vb";
        String alipayPublicKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwfuXaYkMz+L2kD6fEiGSNKYMyJsngtPMOGIMwAy33yGxVRoxdlwVKpCILIan3pYKFkFyOOs3MEHNEQBBaNZUZ4ZfvjGGrA0tc9EqDKCf1W1YDFY5S4M3Devmw+aSjsvrKJzyJp0vCQy6HMEeuPcpXoN6b0tv1EiFT+21tD5poxFs9dP8tki5Thx98XCvlohk6tUQ4h9eiRy2ft/A340lx5hMhDSMR5E2z4DqPCYfB8IivIK51TWJvUy4skwuQLLzw/hPD/SRIJ+fQLYBRdTEgfi/TmhZJRHog3c9PysYbCPQz/TJnDIPfYDx2fXKkezvgaXkoN7lqP3mWVhaZM6BvQIDAQAB";
        AlipayConfig alipayConfig = new AlipayConfig();
        alipayConfig.setServerUrl("https://openapi.alipay.com/gateway.do");
        alipayConfig.setAppId("2021005111612858");
        alipayConfig.setPrivateKey(privateKey);
        alipayConfig.setFormat("json");
        alipayConfig.setAlipayPublicKey(alipayPublicKey);
        alipayConfig.setCharset("UTF-8");
        alipayConfig.setSignType("RSA2");
        return alipayConfig;
    }
}
