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
public enum PayStatusEnum implements BaseValueEnum {

    LOADING  (0,"未支付"),SUCCESS(1,"已支付"),FAIL(2,"支付失败")
    ,REFUND(3,"已退款"),CLOSE(4,"已关闭");

    // 值
    private int value;

    // 名称
    private String name;

    PayStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static PayStatusEnum getItem(@JsonProperty("value")int value) {
        for (PayStatusEnum item : values()) {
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
