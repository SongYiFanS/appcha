package cn.ijiami.appcha.util;

import org.apache.commons.lang3.StringUtils;

/**
 * @author zhaibo
 */
public class RsaUtil {

    //加密字符串长度为117
    /**
     *  RSA解密
     * @param oldValue
     * @return
     */
    public static String rsaDecode(String oldValue) {
        if (StringUtils.isBlank(oldValue)){
            return "";
        }
        byte[] res = new byte[0];

        try {
            res = RsaEncrypt.decrypt(RsaEncrypt.loadPrivateKeyByStr(Key.PRIVATEKEY), Base64.decode(oldValue));
        } catch (Exception var4) {
        }

        String restr = new String(res);
        return restr;
    }

    /**
     *  RSA解密
     * @param oldValue
     * @return
     */
    public static String rsaDecodeJs(String oldValue) {
        if (StringUtils.isBlank(oldValue)){
            return "";
        }
        byte[] res = new byte[0];

        try {
            res = RsaEncrypt.decrypt(RsaEncrypt.loadPrivateKeyByStr(Key.PRIVATEKEYJS), Base64.decode(oldValue));
        } catch (Exception var4) {
        }

        String restr = new String(res);
        return restr;
    }

    /**
     *  RSA加密
     * @param oldValue
     * @return
     */
    public static String rsaEncryption(String oldValue) {
        if (StringUtils.isBlank(oldValue)){
            return "";
        }
        String cipher = null;

        try {
            byte[] cipherData = RsaEncrypt.encrypt(RsaEncrypt.loadPublicKeyByStr(Key.PUBLICKEYJS), oldValue.getBytes());
            cipher = Base64.encode(cipherData);
        } catch (Exception var4) {
        }

        return cipher;
    }

    /**
     *  RSA加密
     * @param oldValue
     * @return
     */
    public static String rsaEncryption1(String oldValue) {
        if (StringUtils.isBlank(oldValue)){
            return "";
        }
        String cipher = null;

        try {
            byte[] cipherData = RsaEncrypt.encrypt(RsaEncrypt.loadPublicKeyByStr(Key.PUBLICKEY), oldValue.getBytes());
            cipher = Base64.encode(cipherData);
        } catch (Exception var4) {
        }

        return cipher;
    }


    /**
     *  RSA加密
     * @param oldValue
     * @return
     */
    public static String rsaEncryption2(String oldValue) {
        if (StringUtils.isBlank(oldValue)){
            return "";
        }
        String cipher = null;

        try {
            byte[] cipherData = RsaEncrypt.encrypt(RsaEncrypt.loadPublicKeyByStr(Key.PRIVATEKEYJS), oldValue.getBytes());
            cipher = Base64.encode(cipherData);
        } catch (Exception var4) {
        }

        return cipher;
    }

}
