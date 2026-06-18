package cn.ijiami.common.enums.company.detail;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;
import java.util.List;
public enum CompanyIndexTypeEnum {

    //生命力指数
    NUMBER_ASSETS_LIFETIME("数字资产寿命", "number_assets_lifetime"),
    NUMBER_ASSETS_UPDATE_INTERVAL("数字资产更新间隔", "number_assets_update_interval"),
    NUMBER_ASSETS_IMPLANT_SDK_API("数字资产生态依赖度", "number_assets_implant_sdk_api"),
    NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY("数字资产半年更新频率", "number_assets_half_year_update_frequency"),

    //扩张力指数
    CHANNEL_COVER_RATIO("渠道覆盖率", "channel_cover_ratio"),

    //风险指数
    SAFE_RISK_COUNT("安全风险评分", "safe_risk_count"),
    PRIVACY_RISK_SCORE("数字合规评分", "privacy_risk_score"),
    NEGATIVE_EVALUATION_RATIO("负面评价占比", "negative_evaluation_ratio"),
    CREDIBILITY_SCORE("数字可信度评分", "credibility_score"),

    //影响力指数
    BRAND_EXPOSURE("数字资产影响力", "brand_exposure"),
    USER_FEELING("用户口碑", "company_exposure"),

    //竞争力指数
    COMPANY_MARKET_SHARE("市场份额", "company_market_share"),
    COMPANY_USER_ADD_SPEED("用户增长速度", "company_user_add_speed");

    private final String name;

    private final String value;

    CompanyIndexTypeEnum(String name, String value) {
        this.name = name;
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonIgnore
    public String getName() {
        return name;
    }

    // 通过value获取枚举
    public static CompanyIndexTypeEnum getByValue(String value) {
        for (CompanyIndexTypeEnum e : CompanyIndexTypeEnum.values()) {
            if (e.value.equals(value)) {
                return e;
            }
        }
        return null;
    }

    /**
     * 获取生命力指数相关的value列表
     * 包括：数字资产寿命、数字资产更新间隔、数字资产生态依赖度、数字资产半年更新频率
     *
     * @return 生命力指数value列表
     */
    public static List<String> getVitalityIndexValues() {
        return Arrays.asList(
                NUMBER_ASSETS_LIFETIME.getValue(),
                NUMBER_ASSETS_UPDATE_INTERVAL.getValue(),
                NUMBER_ASSETS_IMPLANT_SDK_API.getValue(),
                NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue()
        );
    }


    public static List<String> getSafeRiskIndexValues() {
        return Arrays.asList(
                SAFE_RISK_COUNT.getValue(),
                PRIVACY_RISK_SCORE.getValue(),
                NEGATIVE_EVALUATION_RATIO.getValue(),
                CREDIBILITY_SCORE.getValue()
        );
    }

    public static List<String> getInfluenceIndexValues() {
        return Arrays.asList(
                BRAND_EXPOSURE.getValue(),
                USER_FEELING.getValue()
        );
    }

    public static List<String> getCompetitiveIndexValues() {
        return Arrays.asList(
                COMPANY_MARKET_SHARE.getValue(),
                COMPANY_USER_ADD_SPEED.getValue()
        );
    }

}
