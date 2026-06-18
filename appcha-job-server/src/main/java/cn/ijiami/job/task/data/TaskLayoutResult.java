package cn.ijiami.job.task.data;

import cn.hutool.json.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName TaskLayoutResult
 * @Description 任务执行的结果编码
 * @Author dds
 * @Date 2025/7/24 14:53
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaskLayoutResult {

    /**
     * 指令
     */
    private String instruction;

    /**
     * 执行结果
     */
    private Boolean runStatus;

    /**
     * 执行结果信息
     */
    private String message;

    /**
     * 业务码
     */
    private String businessCode;

    /**
     * task的父id
     */
    private Integer parentId;

    /**
     * 本次任务的id
     */
    private Integer taskId;

    /**
     * 数据
     */
    private JSONObject data;
}
