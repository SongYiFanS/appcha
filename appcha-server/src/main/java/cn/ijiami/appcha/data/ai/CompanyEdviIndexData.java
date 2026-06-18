package cn.ijiami.appcha.data.ai;

import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName CompanyEdviData
 * @Description 生命力指数的ai相关 数据
 * @Author dds
 * @Date 2025/8/28 10:47
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompanyEdviIndexData {
    /**
     * 指数名称
     */
    private String indexName;

    /**
     * 企业指数
     */
    private String companyIndex;

    /**
     * 行业均值
     */
    private String industryAvg;

    /**
     * 行业排名情况
     */
    private String industryRank;

    /**
     * 排名情况
     */
    private String rankLevel;
}
