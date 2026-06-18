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

@Data
@ApiModel(value = "AppChannelPeaPodComment", description = "应用渠道评论360爬虫详情表")
@TableName("zy_masp_channel_comment_3")
public class AppChannelPeaPodComment implements Serializable {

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

    @ApiModelProperty(value = "赞成评论数")
    @TableField(value = "praise_num")
    @JsonProperty("praise_num")
    private Integer praiseNum;

    @ApiModelProperty(value = "是否推荐  豌豆荚")
    @TableField(value = "recommend_type")
    @JsonProperty("recommend_type")
    private String recommendType;

    @ApiModelProperty(value = "评论省份，部分为空")
    @TableField(value = "comment_province")
    @JsonProperty("comment_province")
    private String commentProvince;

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
