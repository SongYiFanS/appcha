package cn.ijiami.appcha.entity.statistics;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Field;

@Data
public class AppEveMonthIndexInfo {

    @ApiModelProperty("企业数字影响力-每月数字资产影响力")
    @JsonProperty("eve_month_brand_exposure")
    @Field("eve_month_brand_exposure")
    private Long eveMonthBrandExposure;

    @ApiModelProperty("企业数字影响力-app每月用户口碑")
    @JsonProperty("eve_month_user_evaluate_score")
    @Field("eve_month_user_evaluate_score")
    private Double eveMonthUserEvaluateScore;

    @ApiModelProperty("app负面评价数占比")
    @JsonProperty("eve_month_negative_evaluation_ratio")
    @Field("eve_month_negative_evaluation_ratio")
    private Double eveMonthNegativeEvaluationRatio;

    @ApiModelProperty("app市场份额")
    @JsonProperty("eve_month_market_share")
    @Field("eve_month_market_share")
    private Double eveMonthMarketShare;

    @ApiModelProperty("app数字资产生存力")
    @JsonProperty("eve_month_number_assets_lifetime")
    @Field("eve_month_number_assets_lifetime")
    private Double eveMonthNumberAssetsLifetime;

    @ApiModelProperty("数字资产生存力在行业中排行")
    @JsonProperty("number_assets_industry_ranking")
    @Field("number_assets_industry_ranking")
    private Integer numberAssetsIndustryRanking;

    @ApiModelProperty("app用户增长速度")
    @JsonProperty("eve_month_user_add_speed")
    @Field("eve_month_user_add_speed")
    private Double eveMonthUserAddSpeed;

    @ApiModelProperty("月份")
    @JsonProperty("month")
    @Field("month")
    private Integer month;


}
