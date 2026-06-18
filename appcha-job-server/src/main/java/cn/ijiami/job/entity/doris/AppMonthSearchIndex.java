package cn.ijiami.job.entity.doris;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "AppMonthSearchIndex", description = "应用月度搜索指数")
@TableName("zy_masp_month_app")
public class AppMonthSearchIndex {

    @ApiModelProperty(value = "appid")
    @TableField(value = "armp_app_id")
    @JsonProperty("armp_app_id")
    private String armpAppId;

    @ApiModelProperty(value = "1:360 2:百度")
    @TableField(value = "platform_type")
    @JsonProperty("platform_type")
    private Integer platformType;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "搜索关键词")
    @TableField(value = "key_word")
    @JsonProperty("key_word")
    private String keyWord;

    @ApiModelProperty(value = "月度值")
    @TableField(value = "value")
    @JsonProperty("value")
    private Long value;
}
