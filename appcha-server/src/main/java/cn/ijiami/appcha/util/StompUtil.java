package cn.ijiami.appcha.util;

import cn.ijiami.framework.websocket.enums.NotificationTypeEnum;
import cn.ijiami.framework.websocket.manager.IjiamiMessageManager;
import cn.ijiami.framework.websocket.vo.MessageReceiveTpl;
import cn.ijiami.framework.websocket.vo.MessageTpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
/**
 * 消息发送至前端 通过topic 支持点对点 以及广播
 */
public class StompUtil {

    @Autowired
    private IjiamiMessageManager messageManager;


    public void point2pointSend(String topic, Long userId, String title, String content, Object obj) {
        List<MessageReceiveTpl> receiveTpls = new ArrayList<>();
        MessageReceiveTpl messageReceiveTpl = new MessageReceiveTpl();
        messageReceiveTpl.setReceiverId(userId);
        receiveTpls.add(messageReceiveTpl);

        MessageTpl<Object> message = new MessageTpl<>();
        message.setReceiveTpls(receiveTpls);
        message.setData(obj);
        message.setNotificationType(NotificationTypeEnum.INFO);
        message.setTopicName(topic);
        message.setTitle(title);
        message.setContent(content);

        log.info("==> stompUtil sendUserMessage, message :{}", message);
        try {
            messageManager.sendUserMessage(message);
        }catch (Exception ex){
            log.error("", ex);
            ex.printStackTrace();
        }
    }

    public void broadcastSend(String topic, String title, String content, Object obj) {
        MessageTpl<Object> message = new MessageTpl<>();
        message.setData(obj);
        message.setNotificationType(NotificationTypeEnum.INFO);
        message.setTopicName(topic);
        message.setTitle(title);
        message.setContent(content);

        log.info("==> stompUtil sendBroadcastMessage, message :{}", message);
        try {
            messageManager.sendBroadcastMessage(message);
        }catch (Exception ex){
            log.error("", ex);
            ex.printStackTrace();
        }
    }

}
