package cn.ijiami.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * @author liwei
 * @since 2025/02/26
 * @version 1.0
 * <p>
 *     本类主要用于EsAppLifeIndex的字段状态枚举，当然也可以用于其他符合状态的枚举
 * </p>
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum YesNoEnum {
    YES(1, "存在风险"),
    NO(0, "安全");

    private final int value;
    private final String description;

    YesNoEnum(int value, String description) {
        this.value = value;
        this.description = description;
    }

    @JsonCreator
    public static YesNoEnum fromValue(@JsonProperty("value") int value) {
        for (YesNoEnum yesNoEnum : values()) {
            if (yesNoEnum.value == value) {
                return yesNoEnum;
            }
        }
		return null;
    }

    public int getValue() {
        return value;
    }

    public String getDescription() {
        return description;
    }
}