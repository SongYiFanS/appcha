package cn.ijiami.appcha.handler;


import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.ijiami.appcha.constants.MessageTplConstants;
import cn.ijiami.appcha.util.StompUtil;
import cn.ijiami.common.dto.EventPushDTO;
import cn.ijiami.common.dto.StatusPushStompDTO;
import cn.ijiami.common.enums.PushTypeEnum;
import cn.ijiami.common.enums.StatusPushTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 回调信息业务处理
 */
@Slf4j
@Service
public class MessageStatusHandler {
    @Autowired
    private StompUtil stompUtil;


    public void process(String pushInfo) {
        //填充为push到stomp的dto
        StatusPushStompDTO statusPushStompDTO = assembleStatusPushStompDTO(pushInfo);
        //加固 、订单、发票状态枚举
        StatusPushTypeEnum statusPushType = statusPushStompDTO.getStatusPushType();
        if(statusPushType == null){
            log.error("缺失 statusPushType, statusPushStompDTO 信息： {}", statusPushStompDTO);
            return;
        }

        PushTypeEnum pushTypeEnum = statusPushStompDTO.getPushTypeEnum();
        //目前状态推送 只支持点对点
        if(pushTypeEnum == PushTypeEnum.POINT_TO_POINT){
            point2pointSend(statusPushStompDTO);
        }

    }

    private StatusPushStompDTO assembleStatusPushStompDTO(String pushInfo) {
        EventPushDTO eventPushDTO = JSONUtil.toBean(pushInfo, EventPushDTO.class);
        JSONObject pushBody = (JSONObject) eventPushDTO.getPushBody();
        StatusPushTypeEnum statusPushType = StatusPushTypeEnum.getItem((Integer) pushBody.getJSONObject("statusPushType").get("value"));

        String content = null;
        String title = null;
        //reminder 分割赋值 content、title
        if(eventPushDTO.getReminder()){
            String reminderText = eventPushDTO.getReminderText();
            String[] split = reminderText.split("#");
            if(split.length == 2) {
                title = split[0];
                content = split[1];
            }
        }

        return StatusPushStompDTO.builder()
                .idList(pushBody.getJSONArray("idList").toList(String.class))
                .status(pushBody.getInt("status"))
                .extParam(pushBody.getStr("extParam"))
                .userId(pushBody.getLong("userId"))
                .username(pushBody.getStr("username"))
                .pushTypeEnum(eventPushDTO.getPushTypeEnum())
                .statusPushType(statusPushType)
                .content(content)
                .title(title)
                .build();
    }


    private void point2pointSend(StatusPushStompDTO statusPushStompDTO) {

        if(statusPushStompDTO.getUserId() == null){
            log.error("引用方提供的userId为null，对象信息:{}", statusPushStompDTO);
            return;
        }

        stompUtil.point2pointSend(getTopicName(statusPushStompDTO), statusPushStompDTO.getUserId(),
                statusPushStompDTO.getTitle(), statusPushStompDTO.getContent(), statusPushStompDTO);
    }


    private String getTopicName(StatusPushStompDTO dto) {
        switch (dto.getStatusPushType()) {
            case ENC:
                return MessageTplConstants.ENCRYPT_PUSH_STATUS_TOPIC_NAME;
            case FAPIAO:
                return MessageTplConstants.FAPIAO_PUSH_STATUS_TOPIC_NAME;
            case ORDER:
                return MessageTplConstants.ORDER_PUSH_STATUS_TOPIC_NAME;
            case DETEC:
                return MessageTplConstants.DETECTION_PUSH_STATUS_TOPIC_NAME;
            default:
                return "undefined";
        }
    }






}

