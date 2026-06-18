package cn.ijiami.job.task;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*** @ClassName EnterpriseCalculateFinishData
 * @Description 企业离线任务计算完成的 任务计算
 * @Author dds
 * @Date 2025/10/30 10:38
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnterpriseCalculateFinishData {
    /**
     * 企业id
     */
    private String enterpriseId;

    /**
     * 计算完成时间
     */
    private String calculateTime;
}
