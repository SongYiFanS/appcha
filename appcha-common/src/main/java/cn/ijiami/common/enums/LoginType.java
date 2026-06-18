package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 登录方式
 *
 * @author wutao
 * @date 2023/3/22 18:14
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum LoginType implements BaseValueEnum {

    MOBILE(1, "手机号登录"),
    SMS(2, "短信登录");

    private int value;
    private String name;

    private LoginType(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static LoginType getItem(@JsonProperty("value") int value) {
        LoginType[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            LoginType item = var1[var3];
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
