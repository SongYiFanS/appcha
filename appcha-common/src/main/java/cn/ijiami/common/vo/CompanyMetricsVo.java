package cn.ijiami.common.vo;
import cn.ijiami.common.vo.company.detail.DigitalCredibilityIndustryAvgVo;
import cn.ijiami.common.vo.company.detail.NegativeReviewRatioIndexVo;
import cn.ijiami.common.vo.company.detail.SafetyRiskIndexVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @author liwei
 * @since 2025/02/24
 * @version 1.0
 * <p>
 *     企业指标Vo
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ApiModel(value = "CompanyMetrics", description = "企业指标")
public class CompanyMetricsVo {

    private SafetyRiskIndexVo safetyRiskIndexVo;

    private NegativeReviewRatioIndexVo negativeReviewRatioIndexV;

    private CompanyMetricsVo companyMetricsVo;

    private DigitalCredibilityIndustryAvgVo digitalCredibilityIndustryAvgVo;


    @ApiModelProperty("行名称")
    private String name;

    @ApiModelProperty("安全风险-企业指数")
    private Double safetyRiskIndex;

    @ApiModelProperty("安全风险-行业均值")
    private BigDecimal safetyRiskIndustryAvg;

    @ApiModelProperty("安全风险-行业排名")
    private Double safetyRiskIndustryRank;

    @ApiModelProperty("安全风险-排名情况")
    private String safetyRiskRankStatus;

    @ApiModelProperty("合规风险-企业指数")
    private Double complianceRiskIndex;

    @ApiModelProperty("合规风险-行业均值")
    private BigDecimal complianceRiskIndustryAvg;

    @ApiModelProperty("合规风险-行业排名")
    private Double complianceRiskIndustryRank;

    @ApiModelProperty("合规风险-排名情况")
    private String complianceRiskRankStatus;

    @ApiModelProperty("负面评价占比-企业指数")
    private Double negativeReviewRatioIndex;

    @ApiModelProperty("负面评价占比-行业均值")
    private BigDecimal negativeReviewRatioIndustryAvg;

    @ApiModelProperty("负面评价占比-行业排名")
    private Double negativeReviewRatioIndustryRank;

    @ApiModelProperty("负面评价占比-排名情况")
    private String negativeReviewRatioRankStatus;

    @ApiModelProperty("数字可信度-企业指数")
    private Double digitalCredibilityIndex;

    @ApiModelProperty("数字可信度-行业均值")
    private BigDecimal digitalCredibilityIndustryAvg;

    @ApiModelProperty("数字可信度-行业排名")
    private Double digitalCredibilityIndustryRank;

    @ApiModelProperty("数字可信度-排名情况")
    private String digitalCredibilityRankStatus;

    @ApiModelProperty("企业数字风险雷达图数据")
    private EntDigRiskRadarChartVo entDigRiskRadarChartVo;

    @ApiModelProperty("更新时间")
    private String updateTime;
}