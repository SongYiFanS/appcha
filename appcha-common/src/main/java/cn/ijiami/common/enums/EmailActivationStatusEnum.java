package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 是否激活邮箱提醒（1：是，2：否）
 *
 * @author penghairong
 * @date 2023/10/09
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum EmailActivationStatusEnum implements BaseValueEnum {

    YES(1, "是"),
    NO(2, "否");

    private int value;
    private String name;

    private EmailActivationStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static EmailActivationStatusEnum getItem(@JsonProperty("value") int value) {
        EmailActivationStatusEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            EmailActivationStatusEnum item = var1[var3];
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
