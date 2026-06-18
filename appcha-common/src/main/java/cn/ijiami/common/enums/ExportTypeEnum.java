package cn.ijiami.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum ExportTypeEnum {
    /**
     * 负面风险
     */
    DOWNSIDERISK(1,"企业负面风险"),

    /**
     * 企业通报风险
     */
    BULLETINRISK(2,"企业通报风险"),

    /**
     * 企业运营风险
     */
    BUSINESSRISK(3,"企业运营风险"),

    /**
     * 企业创新力-行业布局
     */
    INDUSTRYLAYOUT(4,"企业创新力-行业布局"),

    /**
     * 企业创新力-功能布局
     */
    FUNCTIONLAYOUT(5,"企业创新力-功能布局"),

    /**
     * 企业应用变更
     */
    COMPANYAPPCHANGE(6,"企业应用变更"),

    /**
     * 企业知识产权
     */
    COMPANYKNOWLEDGE(7,"企业知识产权");


    @Getter
    @Setter
    private int value;

    @Getter
    @Setter
    private String name;


    ExportTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static ExportTypeEnum getItem(int value) {
        ExportTypeEnum[] var1 = values();
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            ExportTypeEnum item = var1[var3];
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    /**
     * 通过value获取名称
     * @param value
     * @return
     */
    public static String getEnumName(@JsonProperty("value") int value) {
        ExportTypeEnum[] exportEnums = values();
        int len = exportEnums.length;

        for (int i = 0; i < len; ++i) {
            ExportTypeEnum export = exportEnums[i];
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
