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
 * @date: 2023年4月11日 11:13:25
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT) @Getter public enum FapiaoOperateEnum implements BaseValueEnum {
    YES(1, "是"), NO(2, "否"),LOCK(3,"锁定");

    // 值
    private int value;

    // 名称
    private String name;

    FapiaoOperateEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator public static FapiaoOperateEnum getItem(@JsonProperty("value") int value) {
        for (FapiaoOperateEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    @Override public int itemValue() {
        return value;
    }

    @Override public String itemName() {
        return name;
    }

}

