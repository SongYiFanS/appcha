package cn.ijiami.pay.service.impl;

import cn.hutool.json.JSONUtil;
import cn.ijiami.common.dto.EventPushDTO;
import cn.ijiami.common.enums.EventTypeEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.rocketmq.service.RocketMqService;
import cn.ijiami.pay.properties.RocketProperties;
import cn.ijiami.pay.service.IRocketPushService;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * rocketmq实现类
 * @author dzy
 */
@Service
@Slf4j
public class RocketPushServiceImpl implements IRocketPushService {
    @Resource
    private RocketMqService rocketMqService;

    @Resource
    private RocketProperties properties;

    @Override
    public <T> BaseResponse eventPush(EventPushDTO<T> eventPushDTO) {

        String topic = getTopic(eventPushDTO);
        if(topic == null){
            return BaseResponse.FAIL("发送的事件，缺失相应的topic!");
        }
        SendResult sendResult = send(topic, "", JSONUtil.toJsonStr(eventPushDTO));

        //判断消息是否发送成功
        if (SendStatus.SEND_OK == sendResult.getSendStatus()) {
            return BaseResponse.OK();

        } else {
            return BaseResponse.FAIL(sendResult.getSendStatus());
        }
    }

    private String getTopic(EventPushDTO eventPushDTO) {
        EventTypeEnum eventTypeEnum = eventPushDTO.getEventTypeEnum();
        if(eventTypeEnum == EventTypeEnum.STATUS){
            return properties.getStatusTopic();
        }
        return null;
    }


    private SendResult send(String topic, String tag, String mqMessage) {
        log.info("mq发送topic:{}, 消息：{}", topic, mqMessage);
        return rocketMqService.syncSend(topic, tag, mqMessage);
    }

}
