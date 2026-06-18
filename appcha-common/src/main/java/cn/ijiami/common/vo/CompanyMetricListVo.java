package cn.ijiami.common.vo;

import cn.ijiami.common.vo.company.detail.ComplianceRiskVo;
import cn.ijiami.common.vo.company.detail.DigitalCredibilityIndustryAvgVo;
import cn.ijiami.common.vo.company.detail.NegativeReviewRatioIndexVo;
import cn.ijiami.common.vo.company.detail.SafetyRiskIndexVo;
import lombok.Data;

@Data
public class CompanyMetricListVo {
    private SafetyRiskIndexVo safetyRiskIndexVo;

    private NegativeReviewRatioIndexVo negativeReviewRatioIndexV;

    private ComplianceRiskVo companyMetricsVo;

    private DigitalCredibilityIndustryAvgVo digitalCredibilityIndustryAvgVo;
}
