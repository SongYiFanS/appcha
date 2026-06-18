package cn.ijiami.common.enums.company.detail;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * 终端类型枚举
 *
 * @author mxn
 * @date 15:19 2025/2/25
 **/
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum AppTypeEnum implements BaseValueEnum {
    /***/
    ANDROID(1, "android"),
    IOS(2, "iOS"),
    WECHAT(3, "公众号"),
    WECHAT_APPLET(4, "小程序");

    private Integer value;
    private String name;

    private AppTypeEnum(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static AppTypeEnum getItem(int value) {
        for (AppTypeEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    public static AppTypeEnum getItemByName(String name) {
        for (AppTypeEnum item : values()) {
            if (item.toString().equals(name)) {
                return item;
            }
        }
        return null;
    }

    public static AppTypeEnum getItemByStringValue(String value) {
        for (AppTypeEnum item : values()) {
            if (item.getValue() == Integer.parseInt(value)) {
                return item;
            }
        }
        return null;
    }

    public Integer getValue() {
        return value;
    }

    public void setValue(Integer value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int itemValue() {
        return value;
    }

    @Override
    public String itemName() {
        return name;
    }
}
