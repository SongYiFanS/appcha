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
 *通知状态：0.未通知 1.通知成功 2.通知失败
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年3月30日 17:17:29
 */
@JsonFormat(shape=JsonFormat.Shape.OBJECT)
@Getter
public enum NoticeStatusEnum implements BaseValueEnum {

    GETREADY(0,"还没有通知"),SUCCESS(1,"通知成功"),FAIL(2,"通知失败"),NOTSTART(3,"不发起通知");

    // 值
    private int value;

    // 名称
    private String name;

    NoticeStatusEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static NoticeStatusEnum getItem(@JsonProperty("value")int value) {
        for (NoticeStatusEnum item : values()) {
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

