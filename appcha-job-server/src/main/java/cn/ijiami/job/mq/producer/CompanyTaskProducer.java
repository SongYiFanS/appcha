package cn.ijiami.job.mq.producer;

import javax.annotation.Resource;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.stereotype.Service;

@Service
public class CompanyTaskProducer {

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public void sendPriorityTask(String companyId) {
        rocketMQTemplate.syncSendOrderly("company-offline-task-topic:priority", companyId,"company-offline-task-priority");
    }
}
