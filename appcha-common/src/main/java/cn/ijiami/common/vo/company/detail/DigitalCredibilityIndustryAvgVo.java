package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DigitalCredibilityIndustryAvgVo {
    @ApiModelProperty("行名称")
    private String name;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("数字可信度-企业指数")
    private double digitalCredibilityIndex;

    @ApiModelProperty("数字可信度-行业均值")
    private double digitalCredibilityIndustryAvg;

    @ApiModelProperty("数字可信度-行业排名")
    private double digitalCredibilityIndustryRank;

    @ApiModelProperty("数字可信度-排名情况")
    private String digitalCredibilityRankStatus;
}
