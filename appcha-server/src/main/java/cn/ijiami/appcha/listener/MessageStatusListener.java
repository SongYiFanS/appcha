package cn.ijiami.appcha.listener;

import cn.ijiami.appcha.handler.MessageStatusHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * 监听回调信息任务队列
 */
@RocketMQMessageListener(topic = "${operate.rocketmq.topic.status}",
        consumerGroup = "${rocketmq.consumer.group}",
        selectorExpression = "*")
@Component
@Slf4j
public class MessageStatusListener implements RocketMQListener<String> {
    @Autowired
    private MessageStatusHandler messageStatusHandler;

    @Value("${operate.rocketmq.topic.status}")
    private String topic;

    @Value("${rocketmq.consumer.group}")
    private String group;

    /**
     * 消费任务队列 回调 推送内容
     *
     * @param pushStatusInfo pushStatusInfo
     * @return void
     */
    @Override
    public void onMessage(String pushStatusInfo) {
        log.info("收到消息 topic:{}, consumer group{}, 状态推送信息：{}",  topic , group, pushStatusInfo);
        try {
            messageStatusHandler.process(pushStatusInfo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

