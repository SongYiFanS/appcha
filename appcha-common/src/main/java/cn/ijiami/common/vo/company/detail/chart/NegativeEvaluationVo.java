package cn.ijiami.common.vo.company.detail.chart;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NegativeEvaluationVo {

    @ApiModelProperty("月份")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty("负面评价占比")
    @JsonProperty("negative_evaluation_ratio")
    private Double negativeEvaluationRatio;
}