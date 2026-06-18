package cn.ijiami.appcha.data.ai;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName CompanyEdviData
 * @Description ai的指标数据列表
 * @Author dds
 * @Date 2025/8/28 11:33
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyEdviData {

    /**
     * 指数总得分
     */
    private Integer radarScore;

    /**
     * 指数总结论
     */
    private String conclusion;

    /**
     * 指标列表
     */
    private List<CompanyEdviIndexData> companyEdviIndexDataList;
}
