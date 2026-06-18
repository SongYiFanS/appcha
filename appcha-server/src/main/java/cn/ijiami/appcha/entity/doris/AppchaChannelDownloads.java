package cn.ijiami.appcha.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.util.Date;

@Data
@ApiModel(value = "AppchaChannelDownloads", description = "应用查渠道下载量汇总表")
@TableName("zy_masp_appcha_channel_downloads")
public class AppchaChannelDownloads {

    @ApiModelProperty(value = "渠道id")
    @TableField(value = "channel_id")
    @JsonProperty("channel_id")
    private String channelId;

    @ApiModelProperty(value = "渠道名称")
    @TableField(value = "channel_name")
    @JsonProperty("channel_name")
    private String channelName;

    @ApiModelProperty("当天日期")
    @JsonProperty("every_day")
    @TableField("every_day")
    private LocalDate everyDay;

    @ApiModelProperty(value = "下载数量")
    @TableField(value = "total_download_count")
    @JsonProperty("total_download_count")
    private Integer totalDownloadCount;

}
