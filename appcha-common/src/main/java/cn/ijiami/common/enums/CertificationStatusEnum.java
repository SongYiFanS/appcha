package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * @author penghairong
 * @data 2023-03-17
 *
 * 认证状态枚举
 * 1=未认证; 2=个人认证; 3=企业认证
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum CertificationStatusEnum implements BaseValueEnum {

    NO_CERTIFIED(1, "未认证"),
    PERSON_CERTIFIED(2, "个人认证"),
    COMPANY_CERTIFIED(3, "企业认证"),
    PERSON_COMPANY_CERTIFIED(4, "个人+企业认证");

    private int value;
    private String name;

    private CertificationStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static CertificationStatusEnum getItem(@JsonProperty("value") int value) {
        CertificationStatusEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            CertificationStatusEnum item = var1[var3];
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