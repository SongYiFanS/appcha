package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月28日 14:36:36
 */
@JsonFormat(shape=JsonFormat.Shape.OBJECT)
@Getter
public enum FapiaoClassifyEnum implements BaseValueEnum {
    PLAIN(1,"普通发票"),SPECIAL(2,"专票");

    // 值
    private int value;

    // 名称
    private String name;

    FapiaoClassifyEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static FapiaoClassifyEnum getItem(@JsonProperty("value")int value) {
        for (FapiaoClassifyEnum item : values()) {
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
