package cn.ijiami.pay.service.impl;

import cn.ijiami.common.dto.EventPushDTO;
import cn.ijiami.common.dto.StatusPushDTO;
import cn.ijiami.common.enums.EventTypeEnum;
import cn.ijiami.common.enums.PushTypeEnum;
import cn.ijiami.common.enums.StatusPushTypeEnum;
import cn.ijiami.pay.service.IRocketPushService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2023年7月14日 12:19:27
 */

/**
 * @author chenyongle
 */
@Service
@Slf4j
public class SendMqService {

    @Autowired
    private IRocketPushService iRocketPushService;

    public void sendStatus(Long userId, String id, StatusPushTypeEnum statusPushType, Integer status, String extParam) {
        try {
            List<String> ids = new ArrayList<>();
            ids.add(id);
            StatusPushDTO body = StatusPushDTO.builder()
                    .idList(ids)
                    .status(status)
                    .userId(userId)
                    .statusPushType(statusPushType).build();;
            switch (statusPushType){
                case FAPIAO:
                    body.setExtParam(extParam);
                    break;
            }
            EventPushDTO eventPushDTo = EventPushDTO.builder().eventTypeEnum(EventTypeEnum.STATUS)
                    .pushBody(body).pushTypeEnum(PushTypeEnum.POINT_TO_POINT).reminder(false).build();
            iRocketPushService.eventPush(eventPushDTo);
        } catch (Exception e) {
            log.error("发送状态mq报错", e);
        }
    }

}
