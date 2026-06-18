package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ComplianceRiskVo {
    @ApiModelProperty("行名称")
    private String name;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("合规风险-企业指数")
    private double complianceRiskIndex;

    @ApiModelProperty("合规风险-行业均值")
    private double complianceRiskIndustryAvg;

    @ApiModelProperty("合规风险-行业排名")
    private double complianceRiskIndustryRank;

    @ApiModelProperty("合规风险-排名情况")
    private String complianceRiskRankStatus;
}
