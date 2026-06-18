package cn.ijiami.job.task.handler;

import cn.ijiami.job.task.TaskService;
import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;
import cn.ijiami.job.task.data.enums.TaskStatus;
import cn.ijiami.job.task.entity.LayoutTask;
import cn.ijiami.job.task.service.ILayoutTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/*** @ClassName TaskLayoutHandler
 * @Description TODO
 * @Author dds
 * @Date 2025/7/31 11:12
 */
@Component
public class TaskLayoutHandler implements TaskService {

    @Autowired
    private ILayoutTaskService layoutTaskService;

    @Override
    public String queryInstruction() {
        return null;
    }

    @Override
    public void runTask(OfflineTask offlineTask) {

    }

    @Override
    public Boolean runBeforeTask(OfflineTask offlineTask) {
        return Boolean.TRUE;
    }

    @Override
    public void runAfterTask(OfflineTask offlineTask) {

    }

    @Override
    public void notifyTask(OfflineTask offlineTask) {
        TaskStatus taskStatus = offlineTask.getRunStatus() ? TaskStatus.SUCCESS : TaskStatus.FAILED;
        layoutTaskService.lambdaUpdate()
                .set(LayoutTask::getTaskStatus, taskStatus.getStatus())
                .eq(LayoutTask::getId, offlineTask.getTaskId()).update();
    }

    @Override
    public void createTask(CreateTaskData createTaskData) {

    }

    /**
     * 重新激活任务
     *
     * @param parentId 任务的parentid
     */
    @Override
    public void activeTask(Integer parentId) {
    }

    @Override
    public Boolean isJumpTask() {
        return Boolean.TRUE;
    }
}
