package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName OfflineTask
 * @Description 离线任务的参数类
 * @Author dds
 * @Date 2025/7/23 17:11
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OfflineTask {
    /**
     * 任务id
     */
    private Integer taskId;

    private Integer parentTaskId;

    /**
     * 任务的业务编码
     */
    private String taskBusinessCode;

    /**
     * 状态
     */
    private Boolean runStatus;

    /**
     * 指令
     */
    private String taskInstruction;

    /**
     * log
     */
    private String log;
}
