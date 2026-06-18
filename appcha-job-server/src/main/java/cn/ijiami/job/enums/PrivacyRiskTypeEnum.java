package cn.ijiami.job.enums;

import cn.zyn.framework.web.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;

@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum PrivacyRiskTypeEnum implements BaseValueEnum {

    //盗版
    DEDUCTION("0001", "一揽子授权"),
    BEHAVIOR("0002", "个人信息保护政策检测"),
    STEAL("0003", "通信明文传输"),
    SPREAD("0004", "境外通信访问"),
    CONSUME("0005", "Androidmanifest.xml文件修改"),
    DESTRUCTION("0006", "使用cookie及其同类技术"),
    CHEAT("0007", "私自收集使用个人信息"),
    MANAGE("0008", "第三方私自收集个人信息");

    private String value;
    private String name;

    PrivacyRiskTypeEnum(String value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static PrivacyRiskTypeEnum getItem(String value) {
        PrivacyRiskTypeEnum[] var1 = values();
        int var2 = var1.length;

        for (int var3 = 0; var3 < var2; ++var3) {
            PrivacyRiskTypeEnum item = var1[var3];
            if (item.getValue().equals(value)) {
                return item;
            }
        }

        return null;
    }

    public static String getEnumName(String value) {
        PrivacyRiskTypeEnum[] arr$ = values();
        int len$ = arr$.length;

        for (int i$ = 0; i$ < len$; ++i$) {
            PrivacyRiskTypeEnum status = arr$[i$];
            if (status.getValue().equals(value)) {
                return status.getName();
            }
        }

        return null;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public int itemValue() {
        return 0;
    }

    @Override
    public String itemName() {
        return null;
    }
}
