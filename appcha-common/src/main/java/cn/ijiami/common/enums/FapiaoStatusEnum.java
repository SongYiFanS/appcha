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
 * @date: 2022年10月12日 18:28:23
 */
@JsonFormat(shape=JsonFormat.Shape.OBJECT)
@Getter
public enum FapiaoStatusEnum implements BaseValueEnum {

    NOTSTART(0,"未申请"),WAITING(1,"待开票"),START(2,"开票中"),SUCCESS(3,"已开票")
    ,FAIL(4,"拒绝开票");

    // 值
    private int value;

    // 名称
    private String name;

    FapiaoStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static FapiaoStatusEnum getItem(@JsonProperty("value")int value) {
        for (FapiaoStatusEnum item : values()) {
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
