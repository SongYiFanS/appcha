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

/**
 * @author dzy
 * 用于取应用在某个渠道的评论分数
 */
@Data
@ApiModel(value = "AppChannelOnlyComment", description = "应用渠道评论唯一爬虫表")
@TableName("zy_masp_channel_comment_app")
public class AppChannelOnlyComment {

    @ApiModelProperty(value = "渠道id")
    @TableField(value = "channel_id")
    @JsonProperty("channel_id")
    private String channelId;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "总评论分数(标准数据，保留小数点后4位)")
    @TableField(value = "total_comment_score_standard")
    @JsonProperty("total_comment_score_standard")
    private String totalCommentScoreStandard;

    @ApiModelProperty(value = "应用id")
    @TableField(value = "armp_app_id")
    @JsonProperty("armp_app_id")
    private String armpAppId;
}
