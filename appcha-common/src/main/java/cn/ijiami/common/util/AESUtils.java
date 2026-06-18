package cn.ijiami.common.util;

import cn.ijiami.framework.base.utils.EncryptRsaKeyUtil;
import cn.ijiami.framework.base.utils.RSAUtils;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sun.misc.BASE64Decoder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.X509EncodedKeySpec;

/**
 * @author SongYiFan
 * @create 2024-9-11
 */
public class AESUtils {

    private static final Logger logger = LoggerFactory.getLogger(AESUtils.class);

    private static final String KEY_ALGORITHM = "AES";

    private static final String KEY = "qwertyuiop123456";
    /**
     * 算法名称/加密模式/数据填充方式
     * 默认：AES/ECB/PKCS5Padding
     */
    private static final String ALGORITHMS = "AES/ECB/PKCS5Padding";
    private static final String RSA_ALG = "RSA";

    private static final String RSA_PKCS1 = "RSA/ECB/PKCS1Padding";
    private static final int RSA_MAX_ENCRYPT_BLOCK = 117; // 2048位 RSA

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
    public static String decrypt(String encryptStr, String decryptKey) throws Exception {
        //base64格式的key字符串转byte
        byte[] decodeBase64 = Base64.decodeBase64(encryptStr);

        //设置Cipher对象
        Cipher cipher = Cipher.getInstance(ALGORITHMS, new BouncyCastleProvider());
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(decryptKey.getBytes(), KEY_ALGORITHM));

        //调用doFinal解密
        byte[] decryptBytes = cipher.doFinal(decodeBase64);
        return new String(decryptBytes);
    }

    public static String encrypt(String plainText, String encryptKey)  {
        try {
            // 指定算法/模式/填充，必须与解密时 ALGORITHMS 一致
            Cipher cipher = Cipher.getInstance(ALGORITHMS, new BouncyCastleProvider());
            SecretKeySpec keySpec = new SecretKeySpec(encryptKey.getBytes("UTF-8"), KEY_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);

            byte[] encryptedBytes = cipher.doFinal(plainText.getBytes("UTF-8"));
            return Base64.encodeBase64String(encryptedBytes);
        }catch (Exception e){
            return "";
        }

    }

    public static String decPwd(String password) {
        String plainPassword = password;
        if (password.length() > 100 && password.contains("|||")) {
            String[] rawPassPair = StringUtils.split(password, "|||");
            String resKey = rawPassPair[0];
            String encryptPassword = rawPassPair[1];
            encryptPassword = RegExUtils.replaceAll(encryptPassword, " ", "+");
            resKey = RegExUtils.replaceAll(resKey, " ", "+");
            String privateKey = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAIXvSPoQe43XrNJ9xEuGgH9c6hJxSZoeBetrs96E/kuvLL6xh2Squg47yWebJsBjWyz+LZANZdNDDQsYrTsHNfjH9uidi/lE6qUBGrTE7adCcl209THt9R8atR5L7evJHDzLNt5bc3HWVCNXegzgj4Yeh24C8w/TnN3wS1jzFmUrAgMBAAECgYBckS//3Mp4EzsX0+KKTHCdFiuVCYVUJjHzLuIHBiX3SyACwBISikjDM6EUoU/cIg9O/nGhIRFiPPJT2/9GT8qFl1rjGtHfbBMz7Woi2L6hZcX7U52kf9/AwYBuIdT4TrLLKyysgJOdRuJ4weHCgwu5w2TmqorX9nmcGJqTWd24QQJBAPesSajQf1XlSi8vOt0EApVLdirla0ZwPgHPJNzzG2wjnNZNukO9lg9dCjEBQ/v7iZuO0UtOHPFn9la/qzIPpGECQQCKcA5ca8uaYB4cMLWxFNywgFmRQa/NEvf1HwPH0gYY2Vkq51KrAgd2jWNm8e9whCgagpcUeQ80A4bpn2pKinULAkAyv/3z9o0xF6PE2WOxaCHzX5weHBaIP3WlP0HpeHM1DHMVwqWZPd7i1QjCk+TPXHKNCo2+ZYouuUPT8MBuqJ/hAkAgVO9lsl9I3K3rk4y7oM2yAyfn/tlaIdX7T5UIdAqsfwaOOJxcCAtKKtdOUa7ELnlXR6yVQXjFgxVdNrgSVKflAkB9kWfpJNxUr82Lf0aVki1i8MANW4PDHMMqcP/iKaW8HpxXmBr2GV1ni73jya8ZuwsNv0S9IMzQkO7E5yRF+0yj";

            try {
                String aesKey = RSAUtils.decode(resKey, privateKey);
                plainPassword = AESUtils.decrypt(encryptPassword, aesKey);
            } catch (Exception e) {
              logger.error("解密异常",e);
            }
        }
        return plainPassword;
    }

    /**
     * AES/ECB/PKCS7Padding 加密
     * @param plainData 明文数据
     * @param rawAesKey 原始 AES 密钥字节
     * @return 密文（未编码）
     */
    public static byte[] aesEncryptECB(byte[] plainData, byte[] rawAesKey) throws Exception {
        SecretKeySpec keySpec = new SecretKeySpec(rawAesKey, KEY_ALGORITHM);
        Cipher cipher = Cipher.getInstance(ALGORITHMS, new BouncyCastleProvider());
        cipher.init(Cipher.ENCRYPT_MODE, keySpec);
        return cipher.doFinal(plainData);
    }

    /**
     * RSA 公钥分段加密
     */
    public static byte[] rsaEncryptLong(byte[] data, PublicKey publicKey) throws Exception {
        Cipher cipher = Cipher.getInstance(RSA_PKCS1);
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int offset = 0;
        int i = 0;
        while (offset < data.length) {
            int len = Math.min(data.length - offset, RSA_MAX_ENCRYPT_BLOCK);
            byte[] encrypted = cipher.doFinal(data, offset, len);
            out.write(encrypted);
            offset += len;
        }
        return out.toByteArray();
    }

    /**
     * 从 Base64 加载 RSA 公钥（X.509 格式，无头尾）
     */
    public static PublicKey loadPublicKey(String base64Key) throws Exception {
        byte[] keyBytes = Base64.decodeBase64(base64Key);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(RSA_ALG);
        return kf.generatePublic(spec);
    }

    public static String encryptForDecPwd(String plainText) {
        if (StringUtils.isBlank(plainText)){
            return plainText;
        }
        try {
            String aesKeyStr = generateAesKeyAscii();
            byte[] rawAesKey = aesKeyStr.getBytes(StandardCharsets.UTF_8); // 长度 32

            byte[] plainBytes = plainText.getBytes(StandardCharsets.UTF_8);
            byte[] encryptedData = aesEncryptECB(plainBytes, rawAesKey);
            String encryptedDataBase64 = Base64.encodeBase64String(encryptedData);

            byte[] aesKeyBytesToEncrypt = aesKeyStr.getBytes(StandardCharsets.UTF_8);
            PublicKey rsaPublicKey = loadPublicKey(EncryptRsaKeyUtil.SERVER_PUBLIC_KEY);
            byte[] encryptedAesKey = rsaEncryptLong(aesKeyBytesToEncrypt, rsaPublicKey);
            String encryptedAesKeyBase64 = Base64.encodeBase64String(encryptedAesKey);

            return encryptedAesKeyBase64 + "|||" + encryptedDataBase64;
        }catch (Exception e){
            logger.error("加密异常plainText{},e",plainText,e);
            return "";
        }

    }
    private static final String ASCII_PRINTABLE = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-=[]{}|;:,.<>?";

    public static String generateAesKeyAscii() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            int idx = random.nextInt(ASCII_PRINTABLE.length());
            sb.append(ASCII_PRINTABLE.charAt(idx));
        }
        return sb.toString();
    }

}
