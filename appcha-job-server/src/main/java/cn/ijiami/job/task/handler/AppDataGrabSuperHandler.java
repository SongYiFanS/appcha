package cn.ijiami.job.task.handler;

import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.task.util.EsUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/*** @ClassName AppDataGrabSuperHandler
 * @Description TODO
 * @Author dds
 * @Date 2025/8/20 10:00
 */
@Component
@Slf4j
public class AppDataGrabSuperHandler extends TaskLayoutHandler {

    @Autowired
    private RedissonClient redissonClient;

    // 应用
    private RSet<String> appIndexGrabQueue;

    private RSet<String> appIndexGrabResultQueue;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private ILayoutTaskService layoutTaskService;


    @Autowired
    private EsUtil esUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PostConstruct
    public void init() {
        this.appIndexGrabQueue = redissonClient.getSet("appcha:app_highest_priority_queue", new StringCodec());
        this.appIndexGrabResultQueue = redissonClient.getSet("appcha:app_highest_priority_result_queue", new StringCodec());
        this.taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.APP_INDEX_SUPER_GRAB;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {
        log.info("run-应用获取-爬虫任务数据开始 {}", offlineTask.getTaskBusinessCode());
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());
        // 更彻底的清理方式，去除所有非预期字符
        String msg = (esCompanyInfo.getId() + "&&" + esCompanyInfo.getName()).trim();
        log.info("应用获取-爬虫任务数据开始 {}", msg);
        this.appIndexGrabQueue.add(msg);
    }

    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.APP_INDEX_GRAB + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {
        if (!appIndexGrabResultQueue.contains(offlineTask.getTaskBusinessCode())) {
            //log.info("没有-获取到爬虫-应用指数数据结果 {}", offlineTask.getTaskBusinessCode());
            return;
        }
        log.info("获取到应用-爬虫抓取结果的企业id {}", offlineTask.getTaskBusinessCode());
        appIndexGrabResultQueue.remove(offlineTask.getTaskBusinessCode());
        // 监听通知-注册轮询
        TaskLayoutResult taskLayoutResult = TaskLayoutResult.builder()
                .taskId(offlineTask.getTaskId())
                .parentId(offlineTask.getParentTaskId())
                .instruction(Constant.APP_INDEX_SUPER_GRAB)
                .businessCode(offlineTask.getTaskBusinessCode())
                .runStatus(Boolean.TRUE)
                .build();
        try {
            // 发事件通知
            kafkaProducerClient.getProducer()
                    .send(new ProducerRecord<>("task_layout_result", offlineTask.getTaskBusinessCode(), new ObjectMapper().writeValueAsString(taskLayoutResult)));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 创建app信息获取的信息
     *
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.APP_INDEX_SUPER_GRAB)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.POLL)
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
    }
}
