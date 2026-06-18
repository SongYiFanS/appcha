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

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "AppChannelCommentDetail", description = "应用渠道评论爬虫详情表")
@TableName("zy_masp_channel_comment_36")
public class AppChannelCommentDetail implements Serializable {

    @ApiModelProperty(value = "id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty(value = "渠道id")
    @TableField(value = "channel_id")
    @JsonProperty("channel_id")
    private String channelId;

    @ApiModelProperty(value = "数据更新时间")
    @TableField(value = "spider_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime spiderTime;

    @ApiModelProperty(value = "评论")
    @TableField(value = "comment_info")
    @JsonProperty("comment_info")
    private String commentInfo;

    @ApiModelProperty(value = "评论时间")
    @TableField(value = "comment_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime commentTime;

    @ApiModelProperty(value = "评论打分")
    @TableField(value = "comment_score")
    @JsonProperty("comment_score")
    private String commentScore;

    @ApiModelProperty(value = "评论版本")
    @TableField(value = "version_name")
    @JsonProperty("version_name")
    private String versionName;

    @ApiModelProperty(value = "评论手机型号")
    @TableField(value = "comment_phone")
    @JsonProperty("comment_phone")
    private String commentPhone;

    @ApiModelProperty(value = "评论用户名")
    @TableField(value = "account_name")
    @JsonProperty("account_name")
    private String accountName;

    @ApiModelProperty(value = "zy_masp_channel_comment表主键")
    @TableField(value = "comment_id")
    @JsonProperty("comment_id")
    private String commentId;

    @ApiModelProperty(value = "应用id")
    @TableField(value = "armp_app_id")
    @JsonProperty("armp_app_id")
    private String armpAppId;

}
