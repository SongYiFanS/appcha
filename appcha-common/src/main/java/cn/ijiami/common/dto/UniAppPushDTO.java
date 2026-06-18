package cn.ijiami.common.dto;

import cn.ijiami.common.enums.MessageSourceEnum;
import cn.ijiami.common.enums.MessageTypeEnum;
import lombok.Data;

@Data
public class UniAppPushDTO {
    private Long userId;
    private String businessId;
    private MessageSourceEnum messageSourceEnum;
    private String relationId;
    //MessageTypeEnum
    private MessageTypeEnum messageType;
    private String messageNote;
    private String messageTitle;
    private String messageVariable;
}
