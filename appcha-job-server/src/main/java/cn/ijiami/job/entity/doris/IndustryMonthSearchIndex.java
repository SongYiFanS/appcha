package cn.ijiami.job.entity.doris;


import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "IndustryMonthSearchIndex", description = "行业搜索指数")
@TableName("zy_masp_month_industry")
public class IndustryMonthSearchIndex {

    @ApiModelProperty(value = "armp_industry_id")
    @TableField(value = "armp_industry_id")
    @JsonProperty("armp_industry_id")
    private String armpIndustryId;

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

    @ApiModelProperty(value = "1:360 2:百度")
    @TableField(value = "platform_type")
    @JsonProperty("platform_type")
    private Integer platformType;

    @ApiModelProperty(value = "月度值")
    @TableField(value = "value")
    @JsonProperty("value")
    private Long value;
}
