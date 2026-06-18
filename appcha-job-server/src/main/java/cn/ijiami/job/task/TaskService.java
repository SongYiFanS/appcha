package cn.ijiami.job.task;

import cn.ijiami.job.task.data.CreateTaskData;
import cn.ijiami.job.task.data.OfflineTask;

/*** @ClassName TaskService
 * @Description 任务的接口类
 * @Author dds
 * @Date 2025/7/23 17:03
 */
public interface TaskService {
    String queryInstruction();

    void runTask(OfflineTask offlineTask);

    Boolean runBeforeTask(OfflineTask offlineTask);

    void runAfterTask(OfflineTask offlineTask);

    void notifyTask(OfflineTask offlineTask);

    void createTask(CreateTaskData createTaskData);

    /**
     * 激活任务 参数 parentId,指令
     */
    void activeTask(Integer parentId);

    Boolean isJumpTask();

}
