package cn.ijiami.appcha.entity.doris;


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

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "AppChannelComment", description = "应用渠道评论爬虫表")
@TableName("zy_masp_channel_comment")
public class AppChannelComment implements Serializable {

    @ApiModelProperty(value = "id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "评论总分数")
    @TableField(value = "total_comment_score")
    @JsonProperty("total_comment_score")
    private String totalCommentScore;

    @ApiModelProperty(value = "评论总人数")
    @TableField(value = "total_comment_people")
    @JsonProperty("total_comment_people")
    private String totalCommentPeople;

    @ApiModelProperty(value = "详情页url")
    @TableField(value = "app_url")
    @JsonProperty("app_url")
    private String appUrl;

    @ApiModelProperty(value = "采集时间")
    @TableField(value = "spider_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime spiderTime;

    @ApiModelProperty(value = "对应爬虫库的uuid")
    @TableField(value = "spider_id")
    @JsonProperty("spider_id")
    private String spiderId;

    @ApiModelProperty(value = "应用编号")
    @TableField(value = "app_request_id")
    @JsonProperty("app_request_id")
    private String appRequestId;

    @ApiModelProperty(value = "渠道id")
    @TableField(value = "channel_id")
    @JsonProperty("channel_id")
    private String channelId;

    @ApiModelProperty(value = "总评论分数(标准数据，保留小数点后4位)")
    @TableField(value = "total_comment_score_standard")
    @JsonProperty("total_comment_score_standard")
    private String totalCommentScoreStandard;

    @ApiModelProperty(value = "应用id")
    @TableField(value = "armp_app_id")
    @JsonProperty("armp_app_id")
    private String armpAppId;
}
