package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum UserTypeEnum implements BaseValueEnum {

    FREE(1, "免费用户"),
    PERSONAL(2, "个人用户"),
    ENTERPRISE(3, "企业用户");

    private int value;
    private String name;

    private UserTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static UserTypeEnum getItem(@JsonProperty("value") int value) {
        UserTypeEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            UserTypeEnum item = var1[var3];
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
