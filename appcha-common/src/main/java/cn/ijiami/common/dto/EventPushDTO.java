package cn.ijiami.common.dto;

import cn.ijiami.common.enums.EventTypeEnum;
import cn.ijiami.common.enums.PushTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class EventPushDTO<T> {


    /**
     * 是否提醒
     */
    @NotNull(message = "reminder 不能为null")
    private Boolean reminder;

    /**
     * 提醒文案  #分割   标题#内容
     */
    private String reminderText;

    /**
     * 事件类型  STATUS、NOTICE
     */
    @NotNull(message = "eventTypeEnum 不能为null")
    private EventTypeEnum eventTypeEnum;

    /**
     * BROADCAST POINT_TO_POINT
     */
    @NotNull(message = "pushTypeEnum 不能为null")
    private PushTypeEnum pushTypeEnum;

    /**
     * 推送消息体 目前支持 NoticePushDTO、 StatusPushDTO
     */
    @NotNull(message = "pushBody 不能为null")
    private T pushBody;

}
