package cn.ijiami.common.util;

import cn.ijiami.common.exception.PhoneCommonException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;

@Slf4j
public class PhoneUtils {
    public static String checkPhoneDecrypt(String phone) {
        if (StringUtils.isBlank(phone)) {
            return phone;
        }
        //解密
        String decryptPhone = AESUtils.decPwd(phone);
        boolean hasPhone = Pattern.compile("^(1[3-9]\\d{9}|0\\d{2,3}-?\\d{7,8})$").matcher(decryptPhone).find();
        if (!hasPhone) {
            throw new PhoneCommonException("电话号码格式不对");
        }
        return decryptPhone;
    }


    public static void main(String[] args) {
        String test = AESUtils.encryptForDecPwd("nihao");
        System.out.println(AESUtils.decPwd(test));
    }

}
