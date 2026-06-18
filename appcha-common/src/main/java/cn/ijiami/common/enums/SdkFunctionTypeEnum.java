package cn.ijiami.common.enums;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * SDK功能类型枚举
 *
 * @author hj
 * @since 2026-05-19
 */
@ApiModel(value = "SdkFunctionTypeEnum", description = "SDK功能类型枚举")
public enum SdkFunctionTypeEnum {

    /**
     * 统计类
     */
    STATISTICS(1, "统计类"),

    /**
     * 第三方登录类
     */
    THIRD_PARTY_LOGIN(2, "第三方登录类"),

    /**
     * 支付类
     */
    PAYMENT(3, "支付类"),

    /**
     * 推送类
     */
    PUSH(4, "推送类"),

    /**
     * 基础功能类（平台）
     */
    BASIC_FUNCTION(5, "基础功能类（平台）"),

    /**
     * 地图类
     */
    MAP(6, "地图类"),

    /**
     * 社交类
     */
    SOCIAL(7, "社交类"),

    /**
     * 广告类
     */
    ADVERTISEMENT(8, "广告类"),

    /**
     * 框架类
     */
    FRAMEWORK(9, "框架类"),

    /**
     * 客服类
     */
    CUSTOMER_SERVICE(10, "客服类"),

    /**
     * 测试类
     */
    TEST(11, "测试类"),

    /**
     * 安全风控类
     */
    SECURITY_RISK_CONTROL(12, "安全风控类"),

    /**
     * crash监控类
     */
    CRASH_MONITOR(13, "crash监控类"),

    /**
     * 人脸识别类
     */
    FACE_RECOGNITION(14, "人脸识别类"),

    /**
     * 语音识别类
     */
    VOICE_RECOGNITION(15, "语音识别类"),

    /**
     * 短信验证类
     */
    SMS_VERIFICATION(16, "短信验证类"),

    /**
     * 其它
     */
    OTHER(17, "其它");

    @ApiModelProperty("功能类型值")
    private final Integer value;

    @ApiModelProperty("功能类型描述")
    private final String desc;

    SdkFunctionTypeEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public Integer getValue() {
        return value;
    }

    public String getDesc() {
        return desc;
    }

    /**
     * 根据值获取枚举
     *
     * @param value 功能类型值
     * @return 对应的枚举，未找到返回null
     */
    public static SdkFunctionTypeEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (SdkFunctionTypeEnum typeEnum : values()) {
            if (typeEnum.getValue().equals(value)) {
                return typeEnum;
            }
        }
        return null;
    }

    /**
     * 根据值获取描述
     *
     * @param value 功能类型值
     * @return 对应的描述，未找到返回null
     */
    public static String getDescByValue(Integer value) {
        SdkFunctionTypeEnum typeEnum = getByValue(value);
        return typeEnum != null ? typeEnum.getDesc() : null;
    }
}
