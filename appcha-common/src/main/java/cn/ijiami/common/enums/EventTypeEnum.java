package cn.ijiami.common.enums;

import cn.ijiami.framework.common.enums.BaseValueEnum;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

/**
 * 事件类型枚举
 * @author penghairong
 * @date 2023/11/30
 */
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
public enum EventTypeEnum implements BaseValueEnum {


    /**
     * 状态
     */
    STATUS(1,  "status"),

    /**
     * 公告
     */
    NOTICE(2,  "notice");



    @Getter
    @Setter
    private int value;

    @Getter
    @Setter
    private String name;

    EventTypeEnum(int value, String name) {
        this.value = value;
        this.name = name;
    }

    @JsonCreator
    public static EventTypeEnum getItem(int value) {
        for (EventTypeEnum item : values()) {
            if (item.getValue() == value) {
                return item;
            }
        }
        return null;
    }

    @Override
    public int itemValue() {
        return this.value;
    }

    @Override
    public String itemName() {
        return this.name;
    }

}
