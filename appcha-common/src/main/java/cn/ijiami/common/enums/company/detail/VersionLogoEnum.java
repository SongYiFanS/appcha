package cn.ijiami.common.enums.company.detail;

/**
 * @author liwei
 * @since 2025/02/28
 * @version 1.0
 * <p>
 *     版本枚举
 * </p>
 */
public enum VersionLogoEnum {
    HISTORY_VERSION_III(1, "历史版本Ⅲ"),
    HISTORY_VERSION_II(2, "历史版本Ⅱ"),
    HISTORY_VERSION_I(3, "历史版本Ⅰ"),
    NEWER_VERSION(4, "较新版本"),
    SECOND_NEWEST_VERSION(5, "次新版本"),
    LATEST_VERSION(6, "最新版本");

    private final Integer code;
    private final String description;

    VersionLogoEnum(Integer code, String description) {
        this.code = code;
        this.description = description;
    }

    public Integer getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static VersionLogoEnum fromCode(Integer code) {
        for (VersionLogoEnum version : VersionLogoEnum.values()) {
            if (version.getCode() == code) {
                return version;
            }
        }
        throw new IllegalArgumentException("Unknown code: " + code);
    }
}