package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NegativeReviewRatioIndexVo {
    @ApiModelProperty("行名称")
    private String name;

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("负面评价占比-企业指数")
    private double negativeReviewRatioIndex;

    @ApiModelProperty("负面评价占比-行业均值")
    private double negativeReviewRatioIndustryAvg;

    @ApiModelProperty("负面评价占比-行业排名")
    private double negativeReviewRatioIndustryRank;

    @ApiModelProperty("负面评价占比-排名情况")
    private String negativeReviewRatioRankStatus;
}
