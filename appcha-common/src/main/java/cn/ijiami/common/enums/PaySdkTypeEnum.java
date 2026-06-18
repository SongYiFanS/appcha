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
 * @date: 2023年3月21日 18:01:35
 */
@JsonFormat(shape=JsonFormat.Shape.OBJECT)
@Getter
public enum PaySdkTypeEnum implements BaseValueEnum {

    OFFICIAL(1,"官方");

    // 值
    private int value;

    // 名称
    private String name;

    PaySdkTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static PaySdkTypeEnum getItem(@JsonProperty("value")int value) {
        for (PaySdkTypeEnum item : values()) {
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
