package cn.ijiami.job.task.handler;

import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CleanAppData;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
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
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/*** @ClassName AppIndustryCleanHandler
 * @Description 应用清洗任务
 * @Author dds
 * @Date 2025/7/30 18:21
 */
@Slf4j
@Component
public class AppIndustryCleanHandler extends TaskLayoutHandler {

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RedissonClient redissonClient;

    private RBlockingQueue<String> superVipAppPriorityQueue;

    // 声明一个redis的list队列
    private final String APP_INDUSTRY_CLEAN_QUEUE = "appcha:economy_industry_super_vip_app_priority";

    @PostConstruct
    public void init() {
        taskCenterManager.registerTaskService(this);
        this.superVipAppPriorityQueue = redissonClient.getBlockingQueue(APP_INDUSTRY_CLEAN_QUEUE,new StringCodec());
    }

    @Override
    public String queryInstruction() {
        return Constant.APP_INDUSTRY_CLEAN;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {

        log.info("应用行业清洗开始 {}", offlineTask.getTaskBusinessCode());
        EsAppInfo esAppInfo = esUtil.queryAppById(offlineTask.getTaskBusinessCode());
        CleanAppData cleanAppData = CleanAppData.builder()
                .appId(esAppInfo.getId())
                .appName(esAppInfo.getName())
                .introduction(esAppInfo.getIntroduction())
                .taskId(offlineTask.getTaskId())
                .build();
        try {
            this.superVipAppPriorityQueue.add(JSON.toJSONString(cleanAppData));
            /*kafkaProducerClient.getProducer()
                    .send(new ProducerRecord<>("economy_industry_super_vip_app_priority", offlineTask.getTaskBusinessCode(), new ObjectMapper().writeValueAsString(cleanAppData)));*/
        } catch (Exception e) {
            log.error("发送事件app清洗通知失败 {}", ExceptionMessage.getStackTrace(e));
        }
    }

    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.APP_INDUSTRY_CLEAN + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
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
    //@KafkaListener(topics = "economy_industry_super_vip_app_priority", groupId = "offline_consumer_group", containerFactory = "batchListenerFactory")
    public void offlineCompanyBatch(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        records.parallelStream().forEach(record -> {

            TaskLayoutResult taskLayoutResult = JSON.parseObject(record.value().toString(), TaskLayoutResult.class);
            log.info("应用行业清洗有结果信息-taskId {}", taskLayoutResult.getTaskId());
            taskLayoutResult.setInstruction(Constant.APP_INDUSTRY_CLEAN);
            Integer taskId = taskLayoutResult.getTaskId();
            // 查询任务数据
            LayoutTask task = layoutTaskService.getById(taskId);
            // 发事件通知 本节点已经做完。
            taskLayoutResult.setParentId(task.getParentTaskId());
            try {
                taskLayoutResult.setRunStatus(true);
                kafkaProducerClient.getProducer()
                        .send(new ProducerRecord<>("task_layout_result", taskLayoutResult.getBusinessCode(), new ObjectMapper().writeValueAsString(taskLayoutResult)));
            } catch (JsonProcessingException e) {
                log.error("发送事件通知失败 {}", ExceptionMessage.getStackTrace(e));
            }
        });
        ack.acknowledge();
    }

    /**
     * 创建app信息获取的信息
     *
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        List<EsAppLifeIndex> esAppInfos = createTaskData.getCleanAppInfoList();
        if (CollectionUtils.isEmpty(esAppInfos)) {
            return;
        }
        log.info("创建应用请求的任务-parentId {}", createTaskData.getParentTaskId());
        // 批量构建任务
        List<LayoutTask> layoutTasks = esAppInfos.stream().map(esAppInfo -> LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.APP_INDUSTRY_CLEAN)
                .taskBusinessCode(esAppInfo.getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.NO_POLL)
                // 子任务
                .taskType(TaskType.SUB)
                .build()).collect(Collectors.toList());
        // 批量新增任务
        layoutTaskService.saveBatch(layoutTasks);
    }

}
