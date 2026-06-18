package cn.ijiami.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息来源枚举
 */
@Getter
@AllArgsConstructor
public enum MessageSourceEnum {
    
    /**
     * 企业端
     */
    COMPANY("company", "企业端"),
    
    /**
     * APP端
     */
    APP("app", "APP端");
    
    /**
     * 来源代码
     */
    private final String code;
    
    /**
     * 来源描述
     */
    private final String description;
    
    /**
     * 根据代码获取枚举
     *
     * @param code 来源代码
     * @return 消息来源枚举
     */
    public static MessageSourceEnum getByCode(String code) {
        if (code == null) {
            return null;
        }
        for (MessageSourceEnum source : values()) {
            if (source.getCode().equals(code)) {
                return source;
            }
        }
        return null;
    }
}
