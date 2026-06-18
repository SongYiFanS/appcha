package cn.ijiami.appcha.data.ai;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/*** @ClassName AnalysisAppData
 * @Description ai分析的实体类
 * @Author dds
 * @Date 2025/8/15 10:15
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AnalysisAppData {
    @ApiModelProperty("app以及竞品相关数据")
    private List<CompetitiveLandscapeInfo> classifyAppCompetitorData;

    @ApiModelProperty("企业的基础信息")
    private EnterpriseBaseInfo enterpriseBaseInfo;

    @ApiModelProperty("数字扩张力")
    private CompanyEdviData expansionForce;

    @ApiModelProperty("数字影响力")
    private CompanyEdviData digitalInfluence;

    @ApiModelProperty("数字生命力")
    private CompanyEdviData digitalVitality;

    @ApiModelProperty("数据合规性")
    private CompanyEdviData dataCompliance;

    @ApiModelProperty("技术风险审查")
    private AppUpdateInfoData technicalRiskReview;

    @ApiModelProperty("法律风险审查")
    private String legalRiskResult;

    @ApiModelProperty("团队核心成员")
    private String teamResult;

    @ApiModelProperty("数据url 存放企业/应用名称对应的应用查链接")
    private List<DataUrl> dataUrlList;
}
