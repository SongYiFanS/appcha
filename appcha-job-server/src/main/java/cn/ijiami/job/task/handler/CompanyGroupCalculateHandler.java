package cn.ijiami.job.task.handler;

import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.config.Constant;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.enums.PollTaskResult;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.data.enums.TaskType;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/*** @ClassName CompanyGroupCalculateHandler
 * @Description 企业计算的handler
 * @Author dds
 * @Date 2025/10/27 17:17
 */
@Slf4j
@Component
public class CompanyGroupCalculateHandler extends TaskLayoutHandler {

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @PostConstruct
    public void init(){
        taskCenterManager.registerTaskService(this);
    }

    @Override
    public String queryInstruction() {
        return Constant.COMPANY_GROUP_FINISH_AFTER;
    }

    /**
     * 创建 抓取天眼查-七星宝的任务数据
     * @param createTaskData
     */
    @Override
    public void createTask(CreateTaskData createTaskData) {
        LayoutTask layoutTask = LayoutTask.builder()
                .parentTaskId(createTaskData.getParentTaskId())
                .taskInstruction(Constant.COMPANY_GROUP_FINISH_AFTER)
                .taskBusinessCode(createTaskData.getEsCompanyInfo().getId())
                .taskStatus(TaskStatus.INIT)
                .pollTaskResult(PollTaskResult.NO_POLL)
                .taskType(TaskType.SUB)
                .build();
        layoutTaskService.save(layoutTask);
        log.info("创建整体重算的离线任务 {}", layoutTask.getTaskBusinessCode());
    }

    @Override
    public Boolean isJumpTask() {
        return Boolean.FALSE;
    }
}


