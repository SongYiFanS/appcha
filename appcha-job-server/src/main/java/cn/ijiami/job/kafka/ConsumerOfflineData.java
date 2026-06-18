package cn.ijiami.job.kafka;

import cn.ijiami.job.service.offline.CompanyOfflineServiceNew;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConditionalOnProperty(prefix = "listener.kafka", name = "enable", havingValue = "true")
public class ConsumerOfflineData {

    private static final Logger logger = LoggerFactory.getLogger(ConsumerOfflineData.class);

    @Autowired
    private CompanyOfflineServiceNew companyOfflineServiceNew;


    /*@KafkaListener(topics = "offline_company_all_topic", groupId = "offline_consumer_group", containerFactory = "singleListenerFactory")
    public void offlineCompanyBatch(ConsumerRecord<String, String> record, Acknowledgment ack) {
        List<String> companyIds;
        try {
            companyIds = new ObjectMapper().readValue(
                    record.value(),
                    new TypeReference<List<String>>() {}
            );
        } catch (Exception e) {
            logger.error("解析消息失败: {}", record.value(), e);
            return;
        }
        // 非阻塞尝试放入队列
        boolean offered = companyIdsQueue.offer(companyIds);
        if (offered) {
            logger.info("成功放入队列，当前队列大小为 {}", companyIdsQueue.size());
            // 放入队列成功，提交 offset
            ack.acknowledge();
        } else {
            // 队列满，暂不提交 offset
            logger.info("队列已满，暂停拉取 Kafka 分区 {}-{}", record.topic(), record.partition());
        }
    }*/

    @KafkaListener(topics = "incremental_offline_company_topic", groupId = "offline_consumer_group", containerFactory = "batchListenerFactory")
    public void incrementalOfflineCompany(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        records.parallelStream().forEach(record -> {
            try {
                String companyId = record.value().toString();
                companyOfflineServiceNew.incrementalOfflineCompany(companyId);
            }catch (Exception e){
                logger.error("Exception " + e.getMessage() + record.value().toString());
                e.printStackTrace();
            }
        });
        ack.acknowledge();
    }

}
