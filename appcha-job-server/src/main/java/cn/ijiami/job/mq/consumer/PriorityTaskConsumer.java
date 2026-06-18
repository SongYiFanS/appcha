package cn.ijiami.job.mq.consumer;

import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.service.offline.*;
import com.alibaba.nacos.shaded.org.checkerframework.checker.units.qual.A;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RocketMQMessageListener(
        topic = "company-offline-task-topic",
        consumerGroup = "priority-task-group",
        selectorExpression = "priority",
        consumeMode = ConsumeMode.ORDERLY,
        maxReconsumeTimes = 3
)
@ConditionalOnProperty(prefix = "listener.rocketmq", name = "enable", havingValue = "true")
public class PriorityTaskConsumer implements RocketMQListener<String> {


    @Autowired
    private CompanyJumpService companyJumpService;

    @Override
    public void onMessage(String companyId) {
        try {
            companyJumpService.jumpCompanyOfflineTaskStart(companyId);
        } catch (Exception e) {
            log.warn("企业优先离线任务错误");
        }
    }
}
