package cn.ijiami.job.kafka;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.annotation.Resource;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;

import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.service.offline.CompanyOfflineService;
import cn.ijiami.job.task.EnterpriseCalculateFinishData;
import lombok.extern.slf4j.Slf4j;

/*** @ClassName EnterpriseScoreTaskConsumer
 * @Description 企业得分的任务消费--插队
 * @Author dds
 * @Date 2025/7/9 10:13
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "listener.jump-task", name = "enable", havingValue = "true")
public class EnterpriseScoreJumpTaskConsumer {

    @Autowired
    private CompanyOfflineService companyOfflineService;

    @Resource
    private KafkaProducerClient kafkaProducerClient;


    @KafkaListener(topics = "enterprise_score_jump__topic", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void processJumpTask(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) throws Exception {
        records.parallelStream().forEach(record -> {
            try {
                String esCompanyLifeIndexJson = record.value().toString();
                log.info("消费到企业插队任务-开始计算企业得分的公司为：{}", esCompanyLifeIndexJson);
                EsCompanyLifeIndex esCompanyLifeIndex = JSON.parseObject(esCompanyLifeIndexJson, EsCompanyLifeIndex.class);
                companyOfflineService.searchDigitalCompetitivenessByCompany(esCompanyLifeIndex);
                // 构建app维度新的es数据
                log.info("消费到-开始计算app聚合维度数据的公司为：{}", esCompanyLifeIndexJson);
                companyOfflineService.buildEsAppLifeAiIndexByCompany(esCompanyLifeIndex);
                // 发送事件- 企业已经计算完成
                EnterpriseCalculateFinishData enterpriseCalculateFinishData = EnterpriseCalculateFinishData.builder()
                        .enterpriseId(esCompanyLifeIndex.getId())
                        .calculateTime(LocalDateTime.now()
                                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                        .build();
                // 发送事件- 通知企业已经计算完成
                kafkaProducerClient.getProducer()
                        .send(new ProducerRecord<>("enterprise_calculate_finish", esCompanyLifeIndex.getId(), new ObjectMapper().writeValueAsString(enterpriseCalculateFinishData)));
                log.info("发送企业计算完成事件：{}", JSON.toJSONString(enterpriseCalculateFinishData));
            } catch (Exception e) {
                log.error("任务失败", e);
            }
        });
        ack.acknowledge();
    }

}
