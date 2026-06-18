package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName TaskResultEventData
 * @Description TODO
 * @Author dds
 * @Date 2025/7/31 10:04
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskResultEventData {
    /**
     * 任务id
     */
    private Integer taskId;

    /**
     * 任务业务编码
     */
    private String taskBusinessCode;

    /**
     * 任务运行结果
     */
    private Boolean runStatus;

    /**
     * 任务运行结果信息
     */
    private String msg;
}
