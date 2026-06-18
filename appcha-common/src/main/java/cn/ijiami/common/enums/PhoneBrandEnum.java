package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PhoneBrandEnum implements BaseValueEnum {

    APPLE("apple", "苹果"),
    HUAWEI("huawei", "华为"),
    XIAOMI("xiaomi", "小米"),
    OPPO("oppo", "OPPO"),
    VIVO("vivo", "VIVO"),
    SAMSUNG("samsung", "三星"),
    HONOR("honor", "荣耀"),
    ONEPLUS("oneplus", "一加"),
    REALME("realme", "真我"),
    MEIZU("meizu", "魅族");

    private String brand;
    private String description;

    private PhoneBrandEnum(String brand, String description) {
        this.brand = brand;
        this.description = description;
    }

    @JsonCreator
    public static PhoneBrandEnum getItem(@JsonProperty("brand") String brand) {
        if (brand == null) {
            return null;
        }
        PhoneBrandEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            PhoneBrandEnum item = var1[var3];
            if (brand.equals(item.getBrand())) {
                return item;
            }
        }

        return null;
    }

    @Override
    public int itemValue() {
        return this.ordinal();
    }

    @Override
    public String itemName() {
        return this.description;
    }

    public String getBrand() {
        return this.brand;
    }

    public String getDescription() {
        return this.description;
    }
}
