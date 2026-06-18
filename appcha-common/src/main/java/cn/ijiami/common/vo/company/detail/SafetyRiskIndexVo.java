package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SafetyRiskIndexVo {
    @ApiModelProperty("行名称")
    private String name;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("安全风险-企业指数")
    private double safetyRiskIndex;

    @ApiModelProperty("安全风险-行业均值")
    private double safetyRiskIndustryAvg;

    @ApiModelProperty("安全风险-行业排名")
    private double safetyRiskIndustryRank;

    @ApiModelProperty("安全风险-排名情况")
    private String safetyRiskRankStatus;
}
