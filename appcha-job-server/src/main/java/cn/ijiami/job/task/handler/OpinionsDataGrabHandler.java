package cn.ijiami.job.task.handler;

import cn.ijiami.job.constant.StrConstant;
import cn.ijiami.job.entity.es.AppChannelEntity;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CommentData;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.task.util.EsUtil;
import com.alibaba.fastjson.JSON;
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
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/*** @ClassName OpinionsDataGrabHandler
 * @Description 采集意见相关的数据
 * @Author dds
 * @Date 2025/7/30 16:16
 */
@Slf4j
@Component
public class OpinionsDataGrabHandler extends TaskLayoutHandler {

    @Autowired
    private RedissonClient redissonClient;

    @Autowired
    private EsUtil esUtil;

    private RSet<String> opinionsCleanQueue;

    private RSet<String> opinionsCleanResultQueue;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    @PostConstruct
    public void init() {
        this.opinionsCleanQueue = redissonClient.getSet("appcha:company_opinions_highest_priority_queue", new StringCodec());

        this.opinionsCleanResultQueue = redissonClient.getSet("appcha:company_opinions_highest_priority_resultqi_queue", new StringCodec());
        this.taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.OPINIONS_DATA_GRAB;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {
        log.info("开始执行任务：{} 编号为 {}", Constant.OPINIONS_DATA_GRAB, offlineTask.getTaskBusinessCode());
        List<EsAppInfo> esAppInfos = esUtil.queryAppByCompany(offlineTask.getTaskBusinessCode());
        EsAppInfo esAppInfo = esAppInfos.get(0);
        // 获取到企业名称
        String enterpriseName = !CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId()) ? esAppInfo.getDevelopSubjectId().get(0).getName() :
                CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId()) ? "" : esAppInfo.getBussinessSubjectId().get(0).getName();
        // 遍历获取EsAppInfo
        // {"enterpriseId":"","enterpriseName":"","channel_list":{"xmappIds":["A","B"],"HW":["A","B"]}}
        CommentData commentData = CommentData.builder()
                .enterpriseId(offlineTask.getTaskBusinessCode())
                .enterpriseName(enterpriseName).build();
        Map<String, Set<String>> channel_list = new HashMap<>();
        for (EsAppInfo esAppInfoNew : esAppInfos) {
            List<AppChannelEntity> channelList = esAppInfoNew.getChannelList();
            if (CollectionUtils.isEmpty(channelList)) {
                continue;
            }
            for (AppChannelEntity appChannelEntity : channelList) {
                if (StringUtils.isEmpty(appChannelEntity.getChannelId()) || !StrConstant.AUTH_CHANNEL_ID_SET.contains(appChannelEntity.getChannelId())) {
                    continue;
                }
                if (!channel_list.containsKey(appChannelEntity.getChannelId())) {
                    channel_list.put(appChannelEntity.getChannelId(), new HashSet<>());
                }
                Set<String> appIds = channel_list.get(appChannelEntity.getChannelId());
                appIds.add(esAppInfoNew.getAppId());
            }
        }
        if (CollectionUtils.isEmpty(channel_list)) {

            return;
        }
        log.info("发送爬虫任务：{} 编号为 {}", Constant.OPINIONS_DATA_GRAB, offlineTask.getTaskBusinessCode());
        commentData.setChannel_list(channel_list);
        String msg = JSON.toJSONString(commentData);
        this.opinionsCleanQueue.add(msg);
    }


    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        log.info("开始执行任务：{} 编号为 {}", Constant.OPINIONS_DATA_GRAB, offlineTask.getTaskBusinessCode());
        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.OPINIONS_DATA_GRAB + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);
        if (Objects.isNull(result) || !result) {
            return Boolean.FALSE;
        }
        List<EsAppInfo> esAppInfos = esUtil.queryAppByCompany(offlineTask.getTaskBusinessCode());
        // 获取到企业名称
        if(CollectionUtils.isEmpty(esAppInfos)){
            return Boolean.FALSE;
        }

        // 遍历获取EsAppInfo
        // {"enterpriseId":"","enterpriseName":"","channel_list":{"xmappIds":["A","B"],"HW":["A","B"]}}
        Map<String, Set<String>> channel_list = new HashMap<>();
        for (EsAppInfo esAppInfoNew : esAppInfos) {
            List<AppChannelEntity> channelList = esAppInfoNew.getChannelList();
            if (CollectionUtils.isEmpty(channelList)) {
                continue;
            }
            for (AppChannelEntity appChannelEntity : channelList) {
                if (StringUtils.isEmpty(appChannelEntity.getChannelId()) || !StrConstant.AUTH_CHANNEL_ID_SET.contains(appChannelEntity.getChannelId())) {
                    continue;
                }
                if (!channel_list.containsKey(appChannelEntity.getChannelId())) {
                    channel_list.put(appChannelEntity.getChannelId(), new HashSet<>());
                }
                Set<String> appIds = channel_list.get(appChannelEntity.getChannelId());
                appIds.add(esAppInfoNew.getAppId());
            }
        }
        if (CollectionUtils.isEmpty(channel_list)) {
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {
        if (!this.opinionsCleanResultQueue.contains(offlineTask.getTaskBusinessCode())) {
            //log.info("没有获取到评论-清洗结果 {}", offlineTask.getTaskBusinessCode());
            return;
        }
        log.info("获取到舆情的结果信息- {}", offlineTask.getTaskBusinessCode());
        this.opinionsCleanResultQueue.remove(offlineTask.getTaskBusinessCode());
        // 监听通知-注册轮询
        TaskLayoutResult taskLayoutResult = TaskLayoutResult.builder()
                .taskId(offlineTask.getTaskId())
                .instruction(Constant.OPINIONS_DATA_GRAB)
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
     *
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.OPINIONS_DATA_GRAB)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.POLL)
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
        log.info("创建获取公司{} 的舆情数据任务id {}的任务", createTaskData.getEsCompanyInfo().getId(), layoutTask.getId());
    }
}
