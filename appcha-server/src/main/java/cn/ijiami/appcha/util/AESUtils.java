package cn.ijiami.appcha.util;

import org.apache.commons.lang3.StringUtils;
import sun.misc.BASE64Decoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * @author SongYiFan
 * @create 2024-9-11
 */
public class AESUtils {

    private static final String KEY = "qwertyuiop123456";


    public static String decryptAES(String data) {
        try
        {
            if(StringUtils.isEmpty(data)){
                return null;
            }
            byte[] raw = KEY.getBytes(StandardCharsets.UTF_8);
            SecretKeySpec keyspec = new SecretKeySpec(raw, "AES");
            Cipher cipher = Cipher.getInstance("AES/ECB/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, keyspec);
            //先用base64解密
            byte[] encrypted = new BASE64Decoder().decodeBuffer(data);
            try {
                byte[] original = cipher.doFinal(encrypted);
                // 移除末尾的'h'字符并转换为字符串
                return new String(original, StandardCharsets.UTF_8).replaceAll("h+$", "");
            } catch (Exception e) {
                return null;
            }
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /*public static void main(String[] args) throws Exception {
        //{"web_url": "egvMRKQznrXY2xKUgAKU6b7evcqqSJcitAL8atYn2psdtdkEZjTWRhfqBHIeTPXb2Xz1o14rG9HmvFQlP+5JSaO+GUShinEEb1KtB9qgCw8xZxVRz60wuO7bt6P7ZKeuIRsfYqxm3bspzroEBFaBvHxZoOazNSy5GJQAISdg/zA=", "intelligence_title": "i2xWX5hbBqBBZv5Kx3rPakqOdDMJrX6/UauH6cWbFLZzSnQelNE06Wd+sn/FiAKG", "publish_time": "2024-09-07 19:16:30", "turnover": 0, "intelligence_content": "xR0FBCVpei1Hwyp9orSAoDk/tcWNqFA+pD3uFm6vtyJy8gLRtFjT1XuxFEJXbV+R0PSlh7y0kcm/CgV+uwXY6ukWb5oJ16FYUgDPjw8I2wwsSTL96zc1oJUX6qnAhWaL2zSLRW9TIqoZ5O3kglAhVwdAWgJ3o1HQlk24ihJtkEtH4PUGJDUCettRyHJXPK/S", "price": "166.00", "data_source": "bTPFYYCA+QB6dwyncOjr2A==", "spider_time": "2024-09-09 10:00:53"}
        String a = decryptAES("i2xWX5hbBqBBZv5Kx3rPakqOdDMJrX6/UauH6cWbFLZzSnQelNE06Wd+sn/FiAKG");
        System.out.println(a);
    }*/


}
