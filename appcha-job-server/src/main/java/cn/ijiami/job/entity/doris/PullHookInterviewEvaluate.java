package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@ApiModel(value = "PullHookInterviewEvaluate", description = "拉钩网企业评分")
@TableName("pull_hook_interview_evaluate")
public class PullHookInterviewEvaluate {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "company_id")
    @JsonProperty("company_id")
    private String companyId;

    @ApiModelProperty(value = "企业名称")
    @TableField(value = "company_name")
    @JsonProperty("company_name")
    private String companyName;

    @ApiModelProperty(value = "企业url")
    @TableField(value = "company_url")
    @JsonProperty("company_url")
    private String companyUrl;

    @ApiModelProperty(value = "面试评价分")
    @TableField(value = "interview_evaluate_score")
    @JsonProperty("interview_evaluate_score")
    private String interviewEvaluateScore;

    @ApiModelProperty(value = "数据更新时间")
    @TableField(value = "spider_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime spiderTime;
}
