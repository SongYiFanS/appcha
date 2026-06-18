package cn.ijiami.job.task.handler;

import cn.ijiami.common.dto.SendShortMessageByUserIdDto;
import cn.ijiami.common.dto.UniAppPushDTO;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.service.offline.CommonQueryService;
import cn.ijiami.job.service.offline.CompanyOfflineService;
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
import cn.ijiami.server.openfeign.AppChaServerService;
import cn.ijiami.user.openfeign.MessageApiFeign;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Objects;

/*** @ClassName EnterpriseFinishAfterHandler
 * @Description 企业执行完成后的任务处理
 * @Author dds
 * @Date 2025/9/19 15:37
 */
@Slf4j
@Component
public class EnterpriseFinishAfterHandler extends TaskLayoutHandler {

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private MessageApiFeign messageApiFeign;

    @Autowired
    private AppChaServerService appChaServerService;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Value("${fg.notify.enterprise_finish.templateId:2048296}")
    private String templateId;

    @PostConstruct
    public void init() {
        this.taskCenterManager.registerTaskService(this);
    }


    @Override
    public String queryInstruction() {
        return Constant.COMPANY_FINISH_AFTER;
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {
        String companyId = offlineTask.getTaskBusinessCode();
        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
        if (Objects.isNull(esCompanyLifeIndex) || StringUtils.isEmpty(esCompanyLifeIndex.getFinishCalculate()) || !esCompanyLifeIndex.getFinishCalculate().equals("1")) {
            //log.info("企业人物未执行完成 {}", companyId);
            return;
        }
        JSONObject json = JSONObject.parseObject(offlineTask.getLog());
        Long userId = json.getLong("userId");
        SendShortMessageByUserIdDto sendShortMessageByUserIdDto = SendShortMessageByUserIdDto.builder()
                .userId(userId)
                .templateId(Integer.parseInt(templateId))
                .msg(esCompanyLifeIndex.getName())
                .build();

        log.info("企业计算完成发送消息中心开始----");
        UniAppPushDTO uniAppPushDTO = new UniAppPushDTO();
        uniAppPushDTO.setUserId(userId);
        uniAppPushDTO.setMessageType(MessageTypeEnum.SYSTEM);
        uniAppPushDTO.setMessageTitle("查询过的企业计算完成");
        uniAppPushDTO.setMessageNote(esCompanyLifeIndex.getName()+"查询过的企业计算完成");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("id", esCompanyLifeIndex.getId());
        uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
        appChaServerService.pushMessage(uniAppPushDTO);
        log.info("企业计算完成发送消息中心结束----");

        log.info("ai报告开始发送短信----");
        messageApiFeign.sendShortMessageByUserId(sendShortMessageByUserIdDto);
        log.info("ai报告结束发送短信----");

        TaskLayoutResult taskLayoutResult = TaskLayoutResult.builder()
                .taskId(offlineTask.getTaskId())
                .runStatus(Boolean.TRUE)
                .instruction(Constant.COMPANY_FINISH_AFTER)
                .build();

        try {
            kafkaProducerClient.getProducer()
                    .send(new ProducerRecord<>("task_layout_result", taskLayoutResult.getBusinessCode(), new ObjectMapper().writeValueAsString(taskLayoutResult)));
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean isJumpTask() {
        return Boolean.FALSE;
    }


    @Override
    public void createTask(CreateTaskData createTaskData) {
        // 查询 COMPANY_FINISH_AFTER 是否存在，如果存在就不创建
        LayoutTask layoutTasks = layoutTaskService.lambdaQuery()
                .eq(LayoutTask::getTaskInstruction, Constant.COMPANY_FINISH_AFTER)
                .eq(LayoutTask::getTaskBusinessCode, createTaskData.getEsCompanyInfo().getId())
                .last("limit 1").one();
        if (Objects.nonNull(layoutTasks)) {
            return;
        }
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.COMPANY_FINISH_AFTER)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.POLL)
                .runLog(createTaskData.getOtherData().toJSONString())
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
    }
}
