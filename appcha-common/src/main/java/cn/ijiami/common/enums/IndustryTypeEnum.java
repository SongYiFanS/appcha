package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.Setter;

/**
 * 行业分类枚举
 * @author syf
 */

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum IndustryTypeEnum implements BaseValueEnum {

    MEDICAL(1,  "医疗"),
    BANK(2,  "银行"),
    EDUCATION(3,  "教育"),
    TRAVEL(4,  "旅游"),
    FUND(5,  "基金"),
    COMMERCE(6,  "电商"),
    GAME(7,  "游戏"),
    INFORMATION(8,  "资讯"),
    EXERCISE(9,  "运动"),
    VIDEO(10,  "视频"),
    GOVERNMENT(11,  "政企")
    ;



    @Getter
    @Setter
    private int value;

    @Getter
    @Setter
    private String name;

    IndustryTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static IndustryTypeEnum getItem(int value) {
        for (IndustryTypeEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    @Override
    public int itemValue() {
        return this.value;
    }

    @Override
    public String itemName() {
        return this.name;
    }

    @JsonValue
    public Integer getValue() {
        return this.value;
    }

    public static String getNameByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (IndustryTypeEnum item : values()) {
            if (item.getValue().equals(value)) {
                return item.getName();
            }
        }
        return null;
    }

}
