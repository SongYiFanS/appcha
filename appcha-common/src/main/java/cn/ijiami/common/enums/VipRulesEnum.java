package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum VipRulesEnum implements BaseValueEnum {

    VIP(1, "VIP"),
    SVIP(2, "SVIP"),
    CVIP(3, "企业版");

    private int value;
    private String name;

    private VipRulesEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static VipRulesEnum getItem(@JsonProperty("value") int value) {
        VipRulesEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            VipRulesEnum item = var1[var3];
            if (item.getValue() == value) {
                return item;
            }
        }

        return null;
    }


    /**
     * 通过名称获取value值
     * @param name
     * @return
     */
    public static Integer getEnumValue(String name) {
        VipRulesEnum[] evilEnums = values();
        int len = evilEnums.length;

        for (int i = 0; i < len; ++i) {
            VipRulesEnum status = evilEnums[i];
            if (status.getName().equals(name)) {
                return status.getValue();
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
