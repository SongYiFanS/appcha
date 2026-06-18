package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape=JsonFormat.Shape.OBJECT)
public enum StatusPushTypeEnum implements BaseValueEnum {
    ENC(1, "encrypt"),
    FAPIAO(2, "fapiao"),
    ORDER(3, "order"),
    DETEC(4, "detection");

    private int value;
    private String name;

    private StatusPushTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static StatusPushTypeEnum getItem(int value) {
        StatusPushTypeEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            StatusPushTypeEnum item = var1[var3];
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

    public void setValue(final int value) {
        this.value = value;
    }

    public String getName() {
        return this.name;
    }

    public void setName(final String name) {
        this.name = name;
    }
}
