package cn.ijiami.job.task.handler;

import cn.ijiami.job.entity.AiReport;
import cn.ijiami.job.entity.enums.ReportStatus;
import cn.ijiami.job.mapper.AiReportMapper;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.AiReportData;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;

/*** @ClassName CreateAiReportHander
 * @Description 创建ai任务进行执行
 * @Author dds
 * @Date 2025/9/11 10:59
 */
@Slf4j
@Component
public class CreateAiReportHandler extends TaskLayoutHandler {

    @Autowired
    private RedissonClient redissonClient;

    private RSet<String> createAiReportTaskSet;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private TaskCenterManager taskCenterManager;


    @PostConstruct
    public void init() {
        this.createAiReportTaskSet = redissonClient.getSet("appcha:create_ai_report_task", new StringCodec());
        this.taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.START_AI_REPORT_CREATE;
    }

    @Override
    public Boolean isJumpTask() {
        return Boolean.FALSE;
    }


    @Override
    public void runTask(OfflineTask offlineTask) {
        JSONObject createAiReportData = JSONObject.parseObject(offlineTask.getLog());
        createAiReportData.put("reportId", Integer.valueOf(offlineTask.getTaskBusinessCode()));
        String msg = createAiReportData.toJSONString();
        createAiReportTaskSet.add(msg);
        log.info("发起ai报告生成任务：{}", msg);
    }




    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .taskInstruction(Constant.START_AI_REPORT_CREATE)
                .taskBusinessCode(createTaskData.getOtherData().getString("reportId"))
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.NO_POLL)
                .runLog(createTaskData.getOtherData().toJSONString())
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
    }

}
