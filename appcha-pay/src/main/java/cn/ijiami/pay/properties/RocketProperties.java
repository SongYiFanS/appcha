package cn.ijiami.pay.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class RocketProperties {

    @Value("${mq-config.rocketmq.topic.status:status-topic}")
    private String statusTopic;

}
