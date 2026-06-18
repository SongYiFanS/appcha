package cn.ijiami.appcha.entity.statistics;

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
import org.springframework.data.elasticsearch.annotations.Field;

import java.time.LocalDateTime;

/**
 * @author dzy
 * 企业月度各项指标得分
 */
@Data
@ApiModel(value = "CompanyMonthVariousIndicatorsScore", description = "企业月度各项指标得分")
@TableName("company_month_various_indicators_score")
public class CompanyMonthVariousIndicatorsScore {

    @ApiModelProperty(value = "企业id")
    @TableField(value = "id")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty("主行业id")
    @JsonProperty("industry_id")
    @TableField("industry_id")
    private String industryId;

    @ApiModelProperty(value = "年份")
    @TableField(value = "year")
    @JsonProperty("year")
    private Integer year;

    @ApiModelProperty(value = "月份")
    @TableField(value = "month")
    @JsonProperty("month")
    private Integer month;

    @ApiModelProperty(value = "采集时间")
    @TableField(value = "register_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime registerTime;

    @ApiModelProperty("企业生命力得分")
    @JsonProperty("company_life_score")
    @TableField("company_life_score")
    private Double companyLifeScore;

    @ApiModelProperty("企业风险得分")
    @JsonProperty("company_risk_score")
    @TableField("company_risk_score")
    private Double companyRiskScore;

    @ApiModelProperty("企业扩张力得分")
    @JsonProperty("company_digital_tension_score")
    @TableField("company_digital_tension_score")
    private Double companyDigitalTensionScore;

    @ApiModelProperty("企业影响力得分")
    @JsonProperty("company_influence_score")
    @TableField("company_influence_score")
    private Double companyInfluenceScore;

    @ApiModelProperty("企业竞争力得分")
    @JsonProperty("company_competitiveness_score")
    @TableField("company_competitiveness_score")
    private Double companyCompetitivenessScore;
}
