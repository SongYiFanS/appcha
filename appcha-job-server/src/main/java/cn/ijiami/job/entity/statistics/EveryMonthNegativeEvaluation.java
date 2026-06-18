package cn.ijiami.job.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;

/**
 * @author dzy
 */
@Data
public class EveryMonthNegativeEvaluation implements Serializable {

    @ApiModelProperty("app当月负面评价数")
    @JsonProperty("negative_evaluation_count")
    @Field("negative_evaluation_count")
    private Long negativeEvaluationCount;

    @ApiModelProperty("app当月评价总数")
    @JsonProperty("evaluation_count")
    @Field("evaluation_count")
    private Long evaluationCount;

    @ApiModelProperty("app当月负面评价数占比")
    @JsonProperty("negative_evaluation_ratio")
    @Field("negative_evaluation_ratio")
    private Double negativeEvaluationRatio;

    @ApiModelProperty("app当月主流渠道评价总分平均分")
    @JsonProperty("total_comment_avg_score")
    @Field("total_comment_avg_score")
    private Double totalCommentAvgScore;

    @ApiModelProperty("月份")
    @JsonProperty("month")
    @Field("month")
    private Integer month;
}
