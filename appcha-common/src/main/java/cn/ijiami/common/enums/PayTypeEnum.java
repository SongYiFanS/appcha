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
public enum PayTypeEnum implements BaseValueEnum {

    ALIPAY(1,"支付宝"),WXPAY(2,"微信"),
    APPALIPAY(5,"支付宝"),APPWXPAY(6,"微信");

    // 值
    private int value;

    // 名称
    private String name;

    PayTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static PayTypeEnum getItem(@JsonProperty("value")int value) {
        for (PayTypeEnum item : values()) {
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
