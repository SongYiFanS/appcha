package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "PullHookMonthEvaluate", description = "拉钩网月份企业评分")
@TableName("pull_hook_month_evaluate")
public class PullHookMonthEvaluate {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "company_id")
    @JsonProperty("company_id")
    private String companyId;

    @ApiModelProperty(value = "企业名称")
    @TableField(value = "company_name")
    @JsonProperty("company_name")
    private String companyName;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "面试评价分")
    @TableField(value = "interview_evaluate_score")
    @JsonProperty("interview_evaluate_score")
    private String interviewEvaluateScore;

}
