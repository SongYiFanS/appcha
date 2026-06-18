package cn.ijiami.job.task.data;

import cn.ijiami.job.task.data.enums.TaskLayoutStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName TaskLayout
 * @Description 任务编排
 * @Author dds
 * @Date 2025/7/24 17:25
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskLayout {
    // 顺序
    private Integer order;

    // 指令
    private String instruction;

    // 状态 0初始化,1运行中,2成功,3失败
    private TaskLayoutStatus status;
}
