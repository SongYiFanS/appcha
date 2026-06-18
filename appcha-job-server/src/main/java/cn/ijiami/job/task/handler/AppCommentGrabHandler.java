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

/*** @ClassName AppCommentGrabHandler
 * @Description 应用评论获取
 * @Author dds
 * @Date 2025/7/30 16:54
 */
@Slf4j
@Component
public class AppCommentGrabHandler extends TaskLayoutHandler {

    @Autowired
    private RedissonClient redissonClient;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    private RSet<String> criticizeCleanQueue;

    private RSet<String> criticizeCleanResultQueue;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private EsUtil esUtil;

    @PostConstruct
    public void init() {
        this.criticizeCleanQueue = redissonClient.getSet("appcha:app_comment_highest_priority_queue", new StringCodec());
        this.criticizeCleanResultQueue = redissonClient.getSet("appcha:app_comment_highest_priority_result_queue", new StringCodec());
        taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.APP_COMMENT_GRAB;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {

        log.info("开始执行任务：{} 编号为 {}", Constant.APP_COMMENT_GRAB, offlineTask.getTaskBusinessCode());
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
            log.info("发送给爬虫的清洗应用评论内容为_没有常规渠道 {}", JSON.toJSONString(offlineTask));
            return;
        }
        commentData.setChannel_list(channel_list);
        String msg = JSON.toJSONString(commentData);
        log.info("发送给爬虫的清洗应用评论内容为 {}", JSON.toJSONString(offlineTask));
        this.criticizeCleanQueue.add(msg);
    }

    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        log.info("开始执行任务：{} 编号为 {}", Constant.OPINIONS_DATA_GRAB, offlineTask.getTaskBusinessCode());
        // 使用redisTemplate 的setnx命令进行存数据
        Boolean result = redisTemplate.opsForValue().setIfAbsent(Constant.APP_COMMENT_GRAB + offlineTask.getTaskBusinessCode(), "1", 20, TimeUnit.SECONDS);

        if (Objects.isNull(result) || !result) {
            return Boolean.FALSE;
        }
        List<EsAppInfo> esAppInfos = esUtil.queryAppByCompany(offlineTask.getTaskBusinessCode());

        if(CollectionUtils.isEmpty(esAppInfos)){
            return Boolean.FALSE;
        }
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
        // 监听结果
        if (!criticizeCleanResultQueue.contains(offlineTask.getTaskBusinessCode())) {
            //log.info("没有-获取到清洗应用评论结果 {}", offlineTask.getTaskBusinessCode());
            return;
        }
        log.info("获取到应用评论清洗结果为 {}", JSON.toJSONString(offlineTask));
        criticizeCleanResultQueue.remove(offlineTask.getTaskBusinessCode());
        // 监听通知-注册轮询
        TaskLayoutResult taskLayoutResult = TaskLayoutResult.builder()
                .taskId(offlineTask.getTaskId())
                .parentId(offlineTask.getParentTaskId())
                .instruction(Constant.APP_COMMENT_GRAB)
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
     * 创建平台获取的任务
     *
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        // 构造任务的实体
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.APP_COMMENT_GRAB)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                // 默认设置状态为初始化
                .taskStatus(TaskStatus.INIT)
                .parentTaskId(createTaskData.getParentTaskId())
                .pollTaskResult(PollTaskResult.POLL)
                .taskType(TaskType.SUB)
                .build();
        // 进行保存
        layoutTaskService.save(layoutTask);
        log.info("创建获取应用评论任务成功 {}", JSON.toJSONString(layoutTask));
    }
}
