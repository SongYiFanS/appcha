package cn.ijiami.common.dto;

import lombok.Data;

@Data
public class MessageAddDTO {
    //消息类型 1:系统消息 2:订阅消息 3:报告消息
    private Integer messageType;
    private String messageNote;
    private String messageTitle;
    private String messageVariable;
    private String relationId;
    private Long userId;
}
