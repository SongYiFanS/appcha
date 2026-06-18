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
@ApiModel(value = "IndustrySearchIndex", description = "行业搜索指数")
@TableName("zy_masp_industry_index")
public class IndustrySearchIndex implements Serializable {

    @ApiModelProperty(value = "起始时间")
    @TableField(value = "first_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime firstTime;

    @ApiModelProperty(value = "起始时间")
    @TableField(value = "last_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime lastTime;

    @ApiModelProperty(value = "时间内搜索数据的值")
    @TableField(value = "value")
    @JsonProperty("value")
    private String value;

    @ApiModelProperty(value = "1:360 2:百度")
    @TableField(value = "platform_type")
    @JsonProperty("platform_type")
    private Integer platformType;

    @ApiModelProperty(value = "采集时间")
    @TableField(value = "spider_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime spiderTime;

    @ApiModelProperty(value = "搜索关键词")
    @TableField(value = "key_word")
    @JsonProperty("key_word")
    private String keyWord;

    @ApiModelProperty(value = "armpIndustryId")
    @TableField(value = "armp_industry_id")
    @JsonProperty("armp_industry_id")
    private String armpIndustryId;
}
