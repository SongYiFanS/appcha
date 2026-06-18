package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * 数字资产类型枚举
 *
 * @author hj
 * @since 2026-05-18
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@Getter
public enum DigitalAssetTypeEnum implements BaseValueEnum {

    ALGORITHM(5, "算法"),
    LARGE_MODEL(6, "大模型"),
    MCP(7, "MCP"),
    SDK(8, "SDK");

    private int value;
    private String name;

    DigitalAssetTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static DigitalAssetTypeEnum getItem(@JsonProperty("value") int value) {
        for (DigitalAssetTypeEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    @Override
    public int itemValue() {
        return value;
    }

    @Override
    public String itemName() {
        return name;
    }
}
