package cn.ijiami.appcha.data.ai;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName MarketSizeData
 * @Description 市场规模的实体类
 * @Author dds
 * @Date 2025/8/26 10:30
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MarketSizeData {

    /**
     * 行业名称
     */
    private String classifyName;

    /**
     * 应用类型
     */
    private String appType;

    /**
     * 行业内应用总下载量
     */
    private String industryAppTotalDownloadNum;

    /**
     * 行业内应用数量
     */
    private String industryAppNumber;

    /**
     * 行业内企业数量
     */
    private String industryCompanyNum;

    /**
     * 月平均增长率
     */
    private String monthlyAverageGrowthRate;
}
