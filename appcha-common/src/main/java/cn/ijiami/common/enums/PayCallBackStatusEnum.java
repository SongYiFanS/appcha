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
 * @date: 2022年10月21日 11:16:12
 */
@JsonFormat(shape=JsonFormat.Shape.OBJECT)
@Getter
public enum PayCallBackStatusEnum implements BaseValueEnum {
    SUCCESS(1,"回调成功"),FAIL(0,"回调失败"),NO(3,"没有回调");

    // 值
    private int value;

    // 名称
    private String name;

    PayCallBackStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static PayCallBackStatusEnum getItem(@JsonProperty("value")int value) {
        for (PayCallBackStatusEnum item : values()) {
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
