package cn.ijiami.user.constants;

/**
 * 正则常量类
 * @author wutao
 * @date 2023/3/29 11:37
 */
public class RegexConstant {

    /**
     * 数字、英文、字符中的2种
     */
    public static final String LETTER_DIGIT_CHARACTER_MATCH2 = "^(((?=.*\\d)(?=.*[a-zA-Z])|(?=.*\\d)(?=.*[\\W_])|(?=.*[a-zA-Z])(?=.*[\\W_]))[^\\s]+)$";

}
