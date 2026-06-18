package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CleanAppData
 * @Description 清洗app应用的实体类
 * @Author dds
 * @Date 2025/7/31 11:49
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CleanAppData {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用id
     */
    private String appId;
    /**
     *应用描述
     */
    private String introduction;

    /**
     * 任务id
     */
    private Integer taskId;
}
