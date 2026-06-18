package cn.ijiami.job.entity.doris;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "AppChannelCommentMonthSummary", description = "应用渠道评论每月汇总表")
@TableName("zy_masp_app_comment_month_summary")
public class AppChannelCommentMonthSummary implements Serializable {

    @ApiModelProperty(value = "应用id")
    @TableField(value = "armp_app_id")
    @JsonProperty("armp_app_id")
    private String armpAppId;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "负面评论数")
    @TableField(value = "total_bad_comment")
    @JsonProperty("total_bad_comment")
    private Long totalBadComment;

    @ApiModelProperty(value = "总评论数")
    @TableField(value = "total_comment_number")
    @JsonProperty("total_comment_number")
    private Long totalCommentNumber;

}
