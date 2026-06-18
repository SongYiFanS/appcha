package cn.ijiami.job.task;

import cn.ijiami.job.entity.AiReport;
import cn.ijiami.job.entity.enums.ReportStatus;
import cn.ijiami.job.mapper.AiReportMapper;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.AiReportData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.TaskLayoutResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import cn.ijiami.job.util.ExceptionMessage;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;

/*** @ClassName TaskLayoutResultConsumer
 * @Description TODO
 * @Author dds
 * @Date 2025/10/22 10:18
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "listener.listener-task-center", name = "enable", havingValue = "true")
public class TaskConsumer {

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private AiReportMapper aiReportMapper;

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @PostConstruct
    public void init(){
        System.out.println("初始化监听任务");
    }


    /**
     * 批量处理任务结果
     *
     * @param records 消息列表
     * @param ack     确认消费
     */
    @KafkaListener(topics = "task_layout_result", groupId = "offline_consumer_group", containerFactory = "batchListenerFactory")
    public void taskLayoutResultConsumer(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        Map<String, TaskService> taskServiceMap = taskCenterManager.getTaskServiceMap();
        records.parallelStream().forEach(record -> {
            TaskLayoutResult taskLayoutResult = JSON.parseObject(record.value().toString(), TaskLayoutResult.class);
            // 通知执行结果
            TaskService taskService = taskServiceMap.get(taskLayoutResult.getInstruction());
            taskService.notifyTask(OfflineTask.builder()
                    .taskId(taskLayoutResult.getTaskId())
                    .taskBusinessCode(taskLayoutResult.getBusinessCode())
                    .runStatus(taskLayoutResult.getRunStatus())
                    .parentTaskId(taskLayoutResult.getParentId())
                    .taskInstruction(taskLayoutResult.getInstruction())
                    .log(taskLayoutResult.getMessage())
                    .build());
            taskCenterManager.startCompanyTask(taskLayoutResult);
            // 后续实现
            //checkTaskGroupStatus(parentTaskId);
            // 激活新的任务- 后续实现
            //activeNewTask(parentTaskId);

        });
        ack.acknowledge();
    }

    /**
     * 接受ai报告返回的结果
     * @param records kafka中的消息
     * @param ack 确认机制
     */
    @KafkaListener(topics = "ai_report", groupId = "offline_consumer_group", containerFactory = "batchListenerFactory")
    public void taskAiReportResultConsumer(List<ConsumerRecord<?, ?>> records, Acknowledgment ack) {
        records.parallelStream().forEach(record -> {

            try {
                AiReportData aiReportData = JSON.parseObject(record.value().toString(), AiReportData.class);
                log.info("ai_id报告返回结果：{}", aiReportData.getReportId());
                AiReport aiReport = aiReportMapper.selectById(aiReportData.getReportId());
                if(aiReport.getStatus().equals(ReportStatus.REPORT_FINISH) || aiReport.getStatus().equals(ReportStatus.COMPLETED)){
                    log.info("ai报告{}已经生成完成,无须再重置", aiReport.getId());
                    return;
                }
                aiReport.setReportDesc(aiReportData.getReportDesc());
                aiReport.setReportContent(aiReportData.getReport());
                aiReport.setStatus(ReportStatus.REPORT_FINISH);
                // 修改ai报告
                aiReportMapper.updateById(aiReport);

                List<LayoutTask> layoutTasks = layoutTaskService.lambdaQuery()
                        .eq(LayoutTask::getTaskBusinessCode, aiReportData.getReportId() + "")
                        .eq(LayoutTask::getTaskInstruction, Constant.START_AI_REPORT_CREATE)
                        .list();
                if (CollectionUtils.isEmpty(layoutTasks)) {
                    return;
                }
                layoutTasks.forEach(item -> {
                    item.setTaskStatus(TaskStatus.SUCCESS);
                });
                // 更新任务
                layoutTaskService.updateBatchById(layoutTasks);
            } catch (Exception e) {
                log.error("回调ai报告失败{}", ExceptionMessage.getStackTrace(e));
            }
        });
        ack.acknowledge();
    }
}
