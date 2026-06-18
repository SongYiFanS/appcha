package cn.ijiami.common.verify;

/**
 *
 * @author mxm
 * @date 2023/4/7
 */
public class ProVerifyConstants {
    /**
     * 默认名称最大长度
     */
    public static final int MAX_GOODS_NAME = 7;
    public static final String MESSAGE_MAX_GOODS_NAME = "长度不能超过" + MAX_GOODS_NAME + "个字符";

    public static final int MAX_PRODUCT_NAME = 8;
    public static final String MESSAGE_MAX_PRODUCT_NAME = "长度不能超过" + MAX_PRODUCT_NAME + "个字符";

    public static final int MAX_NAME_DEFAULT = 200;
    public static final String MESSAGE_MAX_NAME_DEFAULT = "长度不能超过" + MAX_NAME_DEFAULT + "个字符";

    public static final int MAX_NAME_DEFAULT255 = 255;
    public static final String MESSAGE_MAX_NAME_DEFAULT255 = "长度不能超过" + MAX_NAME_DEFAULT255 + "个字符";

    public static final int MAX_NAME_DEFAULT240 = 240;
    public static final String MESSAGE_MAX_NAME_DEFAULT240 = "长度不能超过" + MAX_NAME_DEFAULT240 + "个字符";

    /**
     * 版本号不能包含中文 ps： 此正则是匹配中文的正则，使用时需要false
     */
    public static final String REGEX_VERSION_DEFAULT = "[\\u4e00-\\u9fa5]+";
    public static final String MESSAGE_VERSION_DEFAULT = "不能包含中文";


    public static final String REGEX_ALIAS_SDK ="^[a-zA-Z0-9_]+$";
    public static final String MESSAGE_ALIAS_SDK = "只能包含数字字母_";

    public static final String REGEX_FAKECODE_NUM ="^(?:[1-9]?\\d|100)$";
    public static final String MESSAGE_FAKECODE_NUM = "只能输入0-100数字";
}
