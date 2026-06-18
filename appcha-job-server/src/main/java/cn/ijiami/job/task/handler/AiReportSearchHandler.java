package cn.ijiami.job.task.handler;

import cn.hutool.json.JSONObject;
import cn.ijiami.job.entity.AiReport;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.mapper.AiReportMapper;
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
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;

/*** @ClassName LegalRiskHandler
 * @Description 获取ai报告相关的信息
 * @Author dds
 * @Date 2025/8/29 10:31
 */
@Slf4j
@Component
public class AiReportSearchHandler extends TaskLayoutHandler {
    @Autowired
    private RedissonClient redissonClient;

    private RSet<String> aiDataSearchQueue;

    private RSet<String> aiDataSearchResult;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private AiReportMapper aiReportMapper;

    @PostConstruct
    public void init() {
        this.aiDataSearchQueue = redissonClient.getSet("appcha:ai_data_search", new StringCodec());
        this.aiDataSearchResult = redissonClient.getSet("appcha:ai_data_search_result", new StringCodec());
        this.taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.AI_DATA_SEARCH;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(offlineTask.getTaskBusinessCode());
        String msg = (esCompanyInfo.getId() + "&&" + esCompanyInfo.getName()).trim();
        aiDataSearchQueue.add(msg);
        log.info("获取ai报告的基础信息 {}", msg);
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {
        // 从legalRiskResult中取出并移除一个元素
        String result = aiDataSearchResult.removeRandom();
        if (StringUtils.isEmpty(result)) {
            log.warn("legalRiskResult队列为空，未获取到元素");
            return;
        }
        log.info("获取ai报告基础信息 {}", result);
        JSONObject resultData = new JSONObject(result);
        // 监听通知-注册轮询
        try {
            String enterpriseId = resultData.getStr("id");
            layoutTaskService.lambdaUpdate()
                    .set(LayoutTask::getTaskStatus, TaskStatus.SUCCESS)
                    .eq(LayoutTask :: getTaskBusinessCode, enterpriseId)
                    .eq(LayoutTask :: getTaskInstruction,Constant.AI_DATA_SEARCH).update();
            LambdaQueryWrapper<AiReport> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(AiReport::getEnterpriseId, enterpriseId);
            List<AiReport> aiReports = aiReportMapper.selectList(queryWrapper);

            for (AiReport report : aiReports) {
                report.setLegalRiskResult(resultData.getStr("legalRiskResult"));
                report.setTeamResult(resultData.getStr("teamResult"));
                aiReportMapper.updateById(report);
            }
            log.info("更新");
        } catch (Exception e) {
            log.info("通知结果失败 {}", ExceptionMessage.getStackTrace(e));
        }
    }

    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.AI_DATA_SEARCH)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.POLL)
                .runLog(createTaskData.getOtherData().toJSONString())
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
    }

    @Override
    public Boolean isJumpTask() {
        return Boolean.FALSE;
    }


}
