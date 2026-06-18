package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum UserLoginTypeEnum implements BaseValueEnum {

    LOGIN_PC(1, "PC端登录"),
    LOGIN_MOBILE(2, "移动端登录");

    private int value;
    private String name;

    private UserLoginTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static UserLoginTypeEnum getItem(@JsonProperty("value") int value) {
        UserLoginTypeEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            UserLoginTypeEnum item = var1[var3];
            if (item.getValue() == value) {
                return item;
            }
        }

        return null;
    }

    public int itemValue() {
        return this.value;
    }

    public String itemName() {
        return this.name;
    }

    public int getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }
}
