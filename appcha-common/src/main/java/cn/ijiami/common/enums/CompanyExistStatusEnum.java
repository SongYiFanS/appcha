package cn.ijiami.common.enums;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@JsonFormat(shape=JsonFormat.Shape.OBJECT)
public enum CompanyExistStatusEnum {

    ONE(1,"存续"),TWO(2,"在业"),THREE(3,"吊销"),
    FOUR(4,"注销"),FIVE(5,"迁入"),SIX(6,"迁出"),
    SEVEN(7,"停业"),EIGHT(8,"清算"),NINE(9,"其他");

    @Getter
    @Setter
    private int value;

    @Getter
    @Setter
    private String name;


    CompanyExistStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    /**
     * 通过value获取名称
     * @param value
     * @return
     */
    public static String getEnumName(@JsonProperty("value") int value) {
        CompanyExistStatusEnum[] companyExistStatusEnums = values();
        int len = companyExistStatusEnums.length;

        for (int i = 0; i < len; ++i) {
            CompanyExistStatusEnum export = companyExistStatusEnums[i];
            if (export.getValue() == value) {
                return export.getName();
            }
        }

        return null;
    }

    public int getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public int itemValue() {
        return this.value;
    }

    public String itemName() {
        return this.name;
    }
}
