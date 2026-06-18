package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;

@Data
public class NumberAssetsCompanyIndustryRanking implements Serializable {

    @ApiModelProperty("行业id")
    @JsonProperty("industry_id")
    @Field("industry_id")
    private String industryId;

    @ApiModelProperty("行业名称")
    @JsonProperty("industry_name")
    @Field("industry_name")
    private String industryName;

    @ApiModelProperty("应用类型")
    @JsonProperty("app_type")
    @Field("app_type")
    private String appType;

    @ApiModelProperty("企业半年更新频率")
    @JsonProperty("number_assets_half_year_update_frequency")
    @Field("number_assets_half_year_update_frequency")
    private Double numberAssetsHalfYearUpdateFrequency;

    @ApiModelProperty("企业存活率")
    @JsonProperty("number_assets_survival_rate")
    @Field("number_assets_survival_rate")
    private Double numberAssetsSurvivalRate;

    @ApiModelProperty("企业指数-安全风险个数")
    @JsonProperty("safe_risk_count")
    @Field("safe_risk_count")
    private Integer safeRiskCount;

    @ApiModelProperty("企业指数-负面评价数占比")
    @JsonProperty("negative_evaluation_ratio")
    @Field("negative_evaluation_ratio")
    private Double negativeEvaluationRatio;


    public Double getNumberAssetsHalfYearUpdateFrequency() {
        return this.numberAssetsHalfYearUpdateFrequency != null ? this.numberAssetsHalfYearUpdateFrequency : 0.0;
    }

    public Double getNumberAssetsSurvivalRate() {
        return this.numberAssetsSurvivalRate != null ? this.numberAssetsSurvivalRate : 0.0;
    }

    public Integer getSafeRiskCount() {
        return this.safeRiskCount != null ? this.safeRiskCount : 0;
    }

    public Double getNegativeEvaluationRatio() {
        return this.negativeEvaluationRatio != null ? this.negativeEvaluationRatio : 0.0;
    }



}
