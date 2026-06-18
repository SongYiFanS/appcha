package cn.ijiami.job.task.handler;

import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CleanCompanyData;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.task.service.IZySdsCompanyPriorityService;
import cn.ijiami.job.task.util.EsUtil;
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/*** @ClassName EnterpriseIndustryCleanHandler
 * @Description 清洗企业的行业
 * @Author dds
 * @Date 2025/7/30 17:24
 */
@Slf4j
@Component
public class EnterpriseIndustryCleanHandler extends TaskLayoutHandler {

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private IZySdsCompanyPriorityService zySdsCompanyPriorityService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    private RBlockingQueue<String> superVipCompanyPriorityQueue;

    private final String COMPANY_INDUSTRY_CLEAN_QUEUE = "appcha:economy_industry_company_super_vip_task";

    @PostConstruct
    public void init() {
        this.taskCenterManager.registerTaskService(this);
        this.superVipCompanyPriorityQueue = redissonClient.getBlockingQueue(COMPANY_INDUSTRY_CLEAN_QUEUE, new StringCodec());

    }

    @Override
    public String queryInstruction() {
        return Constant.ENTERPRISE_INDUSTRY_CLEAN;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {
        // 查询
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());

        CleanCompanyData cleanCompanyData = CleanCompanyData.builder()
                .company_id(offlineTask.getTaskBusinessCode())
                .company_name(esCompanyInfo.getName())
                .task_id(offlineTask.getTaskId())
                .build();
        try {
            superVipCompanyPriorityQueue.add(JSON.toJSONString(cleanCompanyData));
            log.info("进行企业的行业清洗数据为 {}", JSON.toJSONString(cleanCompanyData));
            /*kafkaProducerClient.getProducer()
                    .send(new ProducerRecord<>("economy_industry_company_super_vip_task", offlineTask.getTaskBusinessCode(), new ObjectMapper().writeValueAsString(cleanCompanyData)));*/
        } catch (Exception e) {
            log.error("发送企业清洗失败 {}", ExceptionMessage.getStackTrace(e));
        }
    }

    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        log.info("check-是否需要进行-企业行业清洗 {}", offlineTask.getTaskBusinessCode());
        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.ENTERPRISE_INDUSTRY_CLEAN + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return Boolean.FALSE;
        }
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());
        if (Objects.nonNull(esCompanyInfo.getEconomyIndustryInfo()) && !StringUtils.isEmpty(esCompanyInfo.getEconomyIndustryInfo())) {
            return Boolean.FALSE;
        }

        ZySdsCompanyPriority zySdsCompanyPriority = zySdsCompanyPriorityService.lambdaQuery()
                .eq(ZySdsCompanyPriority::getId, offlineTask.getTaskBusinessCode())
                .one();
        if (Objects.isNull(zySdsCompanyPriority)) {
            return Boolean.FALSE;
        }
        if (Objects.isNull(zySdsCompanyPriority.getTask2()) || zySdsCompanyPriority.getTask2() != 3 || Objects.isNull(zySdsCompanyPriority.getTask3()) || zySdsCompanyPriority.getTask3() != 3) {
            return Boolean.FALSE;
        }

        return Boolean.TRUE;
    }

    /**
     * 监听 企业的行业清洗结果
     *
     * @param records
     * @param ack
     */
    //@KafkaListener(topics = "economy_industry_company_super_vip_task_result", groupId = "offline_consumer_group", containerFactory = "batchListenerFactory")
    public void offlineCompanyBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        records.parallelStream().forEach(record -> {
            TaskLayoutResult taskLayoutResult = JSON.parseObject(record.value().toString(), TaskLayoutResult.class);
            // 发事件通知 本节点已经做完。
            taskLayoutResult.setInstruction(Constant.ENTERPRISE_INDUSTRY_CLEAN);
            try {
                log.info("获取到企业行业清洗结果的数据为 {}", JSON.toJSONString(taskLayoutResult));

                taskLayoutResult.setRunStatus(true);
                Integer taskId = taskLayoutResult.getTaskId();
                // 查询任务数据
                LayoutTask task = layoutTaskService.getById(taskId);
                // 发事件通知 本节点已经做完。
                taskLayoutResult.setParentId(task.getParentTaskId());
                kafkaProducerClient.getProducer()
                        .send(new ProducerRecord<>("task_layout_result", taskLayoutResult.getBusinessCode(), new ObjectMapper().writeValueAsString(taskLayoutResult)));
            } catch (JsonProcessingException e) {
                log.error("发送事件通知失败 {}", ExceptionMessage.getStackTrace(e));
            }
        });
        ack.acknowledge();
    }

    /**
     * 创建 抓取天眼查-七星宝的任务数据
     *
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.ENTERPRISE_INDUSTRY_CLEAN)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.NO_POLL)
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
    }

    /**
     * 重新激活任务
     *
     * @param parentId 任务的parentid
     */
    @Override
    public void activeTask(Integer parentId) {
        log.info("激活的parentId {}", parentId);
        layoutTaskService.lambdaUpdate()
                .eq(LayoutTask::getParentTaskId, parentId)
                .eq(LayoutTask::getTaskInstruction, Constant.ENTERPRISE_INDUSTRY_CLEAN)
                .set(LayoutTask::getTaskStatus, TaskStatus.INIT.getStatus()).update();
    }

}
