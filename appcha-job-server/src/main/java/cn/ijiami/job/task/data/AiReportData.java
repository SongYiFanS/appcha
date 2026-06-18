package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName AiReportData
 * @Description ai报告返回的实体累
 * @Author dds
 * @Date 2025/9/11 11:44
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiReportData {
    /**
     * 报告id
     */
    private Integer reportId;

    /**
     * 报告的具体内容
     */
    private String report;

    /**
     * 报告总结
     */
    private String reportDesc;
}
