package cn.ijiami.job.kafka.producer;

import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.kafka.KafkaProducerClient;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.UUID;

/*** @ClassName EnterpriseScoreTaskProducer
 * @Description TODO
 * @Author dds
 * @Date 2025/7/9 15:05
 */
@Slf4j
@Component
public class EnterpriseScoreTaskProducer {

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    /**
     * 发送离线任务 计算企业得分
     * @param esCompanyLifeIndex
     * @throws JsonProcessingException
     */
    public void send(EsCompanyLifeIndex esCompanyLifeIndex) throws JsonProcessingException {
        log.info("计算集群得分发送离线任务的公司 ：{}", esCompanyLifeIndex.getName());
        kafkaProducerClient.getProducer()
                .send(new ProducerRecord<>("enterprise_score_topic", UUID.randomUUID().toString(), new ObjectMapper().writeValueAsString(esCompanyLifeIndex)));

    }

    /**
     * 发送插队离线任务 计算企业得分
     * @param esCompanyLifeIndex
     * @throws JsonProcessingException
     */
    public void sendJumpTask(EsCompanyLifeIndex esCompanyLifeIndex) throws JsonProcessingException {
        log.info("计算集群得分发送离线任务的公司 ：{}", esCompanyLifeIndex.getName());
        kafkaProducerClient.getProducer()
                .send(new ProducerRecord<>("enterprise_score_jump__topic", UUID.randomUUID().toString(), new ObjectMapper().writeValueAsString(esCompanyLifeIndex)));

    }


}
