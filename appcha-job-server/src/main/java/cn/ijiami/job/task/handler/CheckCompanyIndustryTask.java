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
import cn.ijiami.job.task.entity.ZySdsCompanyPriority;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.task.service.IZySdsCompanyPriorityService;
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

/*** @ClassName CheckCompanyIndustryTask
 * @Description 校验公司维度的数据是否需要发送清洗
 * @Author dds
 * @Date 2025/7/28 9:52
 */
@Slf4j
@Component
public class CheckCompanyIndustryTask extends TaskLayoutHandler {

    @Autowired
    private RedissonClient redissonClient;
    // 基础指令

    @Autowired
    private IZySdsCompanyPriorityService zySdsCompanyPriorityService;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private TaskCenterManager taskCenterManager;

    private RSet<String> cleanQueue;

    private RSet<String> resultQueue;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @PostConstruct
    public void init() {
        cleanQueue = redissonClient.getSet("appcha:company_highest_priority_queue", new StringCodec());
        resultQueue = redissonClient.getSet("appcha:company_highest_priority_result_queue", new StringCodec());
        // 把自己注册到任务中心
        taskCenterManager.registerTaskService(this);

    }

    @Override
    public String queryInstruction() {
        return Constant.CHECK_COMPANY_INDUSTRY;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());
        String msg = esCompanyInfo.getId() + "&&" + esCompanyInfo.getName();
        // 发送消息
        cleanQueue.add(msg);
        log.info("爬虫-天眼查-七星宝的行业数据 {}", msg);
    }

    /**
     * 校验是否需要去发送任务执行
     *
     * @param offlineTask
     * @return
     */
    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        log.info("发起校验-天眼查-七星宝的数据为 {}", offlineTask.getTaskBusinessCode());

        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.CHECK_COMPANY_INDUSTRY + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return Boolean.FALSE;
        }

        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());
        ZySdsCompanyPriority zySdsCompanyPriority = zySdsCompanyPriorityService.getById(esCompanyInfo.getId());

        if (Objects.isNull(zySdsCompanyPriority)) {
            zySdsCompanyPriorityService.addZySdsCompanyPriority(esCompanyInfo);
            return Boolean.TRUE;
        }
        if (Objects.isNull(zySdsCompanyPriority.getTask2()) || zySdsCompanyPriority.getTask2() != 3 || Objects.isNull(zySdsCompanyPriority.getTask3()) || zySdsCompanyPriority.getTask3() != 3) {
            return Boolean.TRUE;
        }

        if (zySdsCompanyPriority.getTask2() == 3 && zySdsCompanyPriority.getTask3() == 3) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {
        if (!resultQueue.contains(offlineTask.getTaskBusinessCode())) {
            //log.info("没有-获取到爬虫-天眼查-七星宝的行业数据结果 {}", offlineTask.getTaskBusinessCode());
            return;
        }
        log.info("获取到爬虫-天眼查-七星宝的行业数据结果 {}", offlineTask.getTaskBusinessCode());
        resultQueue.remove(offlineTask.getTaskBusinessCode());
        // 监听通知-注册轮询
        TaskLayoutResult taskLayoutResult = TaskLayoutResult.builder()
                .taskId(offlineTask.getTaskId())
                .parentId(offlineTask.getParentTaskId())
                .instruction(Constant.CHECK_COMPANY_INDUSTRY)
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
     * 创建 抓取天眼查-七星宝的任务数据
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.CHECK_COMPANY_INDUSTRY)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.POLL)
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
        log.info("创建获取到爬虫-天眼查-七星宝的行业数据的任务 {}", layoutTask.getTaskBusinessCode());
    }
}
