package cn.ijiami.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息类型枚举
 */
@Getter
@AllArgsConstructor
public enum MessageTypeEnum {
    
    /**
     * 系统消息
     */
    SYSTEM(1, "system", "系统消息"),
    
    /**
     * 订阅消息
     */
    SUBSCRIBE(2, "subscribe", "订阅消息"),
    
    /**
     * 报告消息
     */
    REPORT(3, "report", "报告消息");
    
    /**
     * 消息类型值（数字）
     */
    private final Integer value;
    
    /**
     * 消息类型代码（英文）
     */
    private final String code;
    
    /**
     * 消息类型描述
     */
    private final String description;
    
    /**
     * 根据值获取枚举
     *
     * @param value 消息类型值
     * @return 消息类型枚举
     */
    public static MessageTypeEnum getByValue(Integer value) {
        if (value == null) {
            return null;
        }
        for (MessageTypeEnum type : values()) {
            if (type.getValue().equals(value)) {
                return type;
            }
        }
        return null;
    }
    
    /**
     * 根据代码获取枚举
     *
     * @param code 消息类型代码
     * @return 消息类型枚举
     */
    public static MessageTypeEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MessageTypeEnum type : values()) {
            if (type.getCode().equals(code)) {
                return type;
            }
        }
        return null;
    }
}
