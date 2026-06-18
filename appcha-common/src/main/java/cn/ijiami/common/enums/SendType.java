package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 短线验证码发送类型
 * @author wutao
 * @date 2023/3/29 12:14
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum SendType implements BaseValueEnum {

    REGISTER(1, "注册"),
    LOGIN(2, "登录"),
    FIND_PASSWORD(3, "找回密码"),
    CHECK_MOBILE(4, "校验原手机"),
    CHANGE_MOBILE(5, "修改手机"),
    CHANGE_PASSWORD(6, "修改密码"),
    BIND_EMAIL(7, "绑定邮箱");

    private int value;
    private String name;

    private SendType(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static SendType getItem(@JsonProperty("value") int value) {
        SendType[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            SendType item = var1[var3];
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
