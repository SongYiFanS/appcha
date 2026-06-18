package cn.ijiami.job.kafka;

import java.util.List;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import com.alibaba.fastjson.JSON;

import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.service.offline.CompanyOfflineService;
import cn.ijiami.job.task.EnterpriseCalculateFinishData;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import lombok.extern.slf4j.Slf4j;

/*** @ClassName EnterpriseScoreTaskConsumer
 * @Description 企业得分的任务消费
 * @Author dds
 * @Date 2025/7/9 10:13
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "listener.enterprise-score-task", name = "enable", havingValue = "true")
public class EnterpriseScoreTaskConsumer {

    @Autowired
    private CompanyOfflineService companyOfflineService;

    @Autowired
    private TaskCenterManager taskCenterManager;


    // 区分生产与预生产的离线任务，全量企业得分离线任务在预生产环境进行，生产不再消费
    @KafkaListener(topics = "enterprise_score_topic", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void process(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) throws Exception {
        records.parallelStream().forEach(record -> {
            try {

                String esCompanyLifeIndexJson = record.value().toString();
                EsCompanyLifeIndex esCompanyLifeIndex = JSON.parseObject(esCompanyLifeIndexJson, EsCompanyLifeIndex.class);
                log.info("消费到-开始计算企业得分的公司名称为：{}，ID：{}", esCompanyLifeIndex.getName(),esCompanyLifeIndex.getId());
                companyOfflineService.searchDigitalCompetitivenessByCompany(esCompanyLifeIndex);
                // 构建app维度新的es数据
                log.info("消费到-开始计算app聚合维度数据的名称为：{}，ID：{}", esCompanyLifeIndex.getName(),esCompanyLifeIndex.getId());
                companyOfflineService.buildEsAppLifeAiIndexByCompany(esCompanyLifeIndex);
            } catch (Exception e) {
                log.error("任务失败", e);
            }
        });
        ack.acknowledge();
    }

    /**
     * 监听企业计算完成的事件
     * @param records
     * @param ack
     * @throws Exception
     */
    @KafkaListener(topics = "enterprise_calculate_finish", groupId = "${spring.kafka.consumer.group-id}", containerFactory = "batchListenerFactory")
    public void monitorEnterpriseCalculate(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) throws Exception {
        records.parallelStream().forEach(record -> {
            String enterpriseCalculateFinish = record.value().toString();
            EnterpriseCalculateFinishData enterpriseCalculateFinishData = JSON.parseObject(enterpriseCalculateFinish, EnterpriseCalculateFinishData.class);
            log.info("消费到-结束计算企业得分的公司为：{}", enterpriseCalculateFinish);
            // 修改任务的状态
            // 判断当前时间与calculateTime相比是否超过1天
            taskCenterManager.updateLayoutTaskByBusinessCode(enterpriseCalculateFinishData.getEnterpriseId(), Constant.COMPANY_GROUP_FINISH_AFTER);
            log.info("enterprise_calculate_finish_修改任务状态成功 {}", enterpriseCalculateFinishData.getEnterpriseId());
        });
        ack.acknowledge();
    }

}
