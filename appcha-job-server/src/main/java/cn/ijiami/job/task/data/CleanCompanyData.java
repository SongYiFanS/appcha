package cn.ijiami.job.task.data;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CleanCompanyData
 * @Description 清洗app的data
 * @Author dds
 * @Date 2025/7/31 14:11
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CleanCompanyData {

    /**
     * 公司id
     */
    private String company_id;

    /**
     * 公司名称
     */
    private String company_name;

    /**
     * 任务id
     */
    private Integer task_id;
}
