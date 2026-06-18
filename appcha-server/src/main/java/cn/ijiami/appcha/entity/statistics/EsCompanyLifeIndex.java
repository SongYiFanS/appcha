package cn.ijiami.appcha.entity.statistics;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.ijiami.appcha.util.DateUtils;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Accessors(chain = true)
@ToString
@Data
@ApiModel(value = "EsCompanyLifeIndex", description = "es中企业指标实体类")
//@Document(indexName = EsAppInfoConstant.FILED_COMPANY_LIFE_INDEX)
@Document(indexName = "#{@environment.getProperty('es.index.companyLife')}")
public class EsCompanyLifeIndex extends EsBusinessObject {


    @ApiModelProperty("企业名称")
    @JsonProperty("name")
    @Field("name")
    private String name;

    @ApiModelProperty("新行业")
    @JsonProperty("economy_industry_info")
    @Field("economy_industry_info")
    private EconomyIndustryEntity economyIndustryInfo;

    @ApiModelProperty("企业寿命")
    @JsonProperty("number_assets_lifetime")
    @Field("number_assets_lifetime")
    private Integer numberAssetsLifetime;

    @ApiModelProperty("企业更新间隔")
    @JsonProperty("number_assets_update_interval")
    @Field("number_assets_update_interval")
    private Double numberAssetsUpdateInterval;

    @ApiModelProperty("资产生态依赖度")
    @JsonProperty("number_assets_implant_sdk_api")
    @Field("number_assets_implant_sdk_api")
    private Long numberAssetsImplantSdkApi;

    @ApiModelProperty("半年更新频数")
    @JsonProperty("number_assets_half_year_update_frequency")
    @Field("number_assets_half_year_update_frequency")
    private Double numberAssetsHalfYearUpdateFrequency;

    @ApiModelProperty("存活率")
    @JsonProperty("number_assets_survival_rate")
    @Field("number_assets_survival_rate")
    private Double numberAssetsSurvivalRate;

    @ApiModelProperty("企业指数-安全风险个数")
    @JsonProperty("safe_risk_count")
    @Field("safe_risk_count")
    private Integer safeRiskCount;
    
    @ApiModelProperty("合规风险评分")
    @JsonProperty("privacy_risk_score")
    @Field("privacy_risk_score")
    private Integer privacyRiskScore;

    @ApiModelProperty("负面评价数")
    @JsonProperty("negative_evaluation_count")
    @Field("negative_evaluation_count")
    private Long negativeEvaluationCount;

    @ApiModelProperty("评价总数")
    @JsonProperty("evaluation_count")
    @Field("evaluation_count")
    private Long evaluationCount;

    @ApiModelProperty("企业指数-负面评价数占比")
    @JsonProperty("negative_evaluation_ratio")
    @Field("negative_evaluation_ratio")
    private Double negativeEvaluationRatio;

    @ApiModelProperty("企业指数-数字可信度得分")
    @JsonProperty("credibility_score")
    @Field("credibility_score")
    private Integer credibilityScore;

//    @ApiModelProperty("监管风险得分")
//    @JsonProperty("monitor_risk_score")
//    @Field("monitor_risk_score")
//    private Integer monitorRiskScore;


    @ApiModelProperty("入库时间")
    @JsonProperty(EsAppInfoConstant.FIELD_CREATE_TIME)
    @Field(EsAppInfoConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改时间")
    @JsonProperty(EsAppInfoConstant.FIELD_MODIFY_TIME)
    @Field(EsAppInfoConstant.FIELD_MODIFY_TIME)
    private String modifyTime;

    @ApiModelProperty("注册时间")
    @JsonProperty(EsAppInfoConstant.FIELD_REGISTER_TIME)
    @Field(EsAppInfoConstant.FIELD_REGISTER_TIME)
    private String registerTime;

    @ApiModelProperty("数字资产企业排行")
    @JsonProperty("number_assets_company_industry_ranking")
    @Field("number_assets_company_industry_ranking")
    private List<NumberAssetsCompanyIndustryRanking> numberAssetsCompanyIndustryRankingList;

    @ApiModelProperty("企业应用的行业")
    @JsonProperty("company_app_industry")
    @Field("company_app_industry")
    private List<CompanyAppIndustryEntity> companyAppIndustry;

    @ApiModelProperty("企业扩张力-平台渗透率")
    @JsonProperty("platform_penetrate_ratio")
    @Field("platform_penetrate_ratio")
    private Double platformPenetrateRatio;

    @ApiModelProperty("企业扩张力-渠道覆盖率")
    @JsonProperty("channel_cover_ratio")
    @Field("channel_cover_ratio")
    private Double channelCoverRatio;

    @ApiModelProperty("企业扩张力-行业多样性")
    @JsonProperty("industry_multiple")
    @Field("industry_multiple")
    private Double industryMultiple;

    @ApiModelProperty("企业扩张力-数字资产矩阵规模")
    @JsonProperty("number_assets_matrix_size")
    @Field("number_assets_matrix_size")
    private Integer numberAssetsMatrixSize;

    @ApiModelProperty("品牌曝光次数")
    @JsonProperty("brand_exposure_count")
    @Field("brand_exposure_count")
    private Long brandExposureCount;

    @ApiModelProperty("企业曝光次数")
    @JsonProperty("company_exposure_count")
    @Field("company_exposure_count")
    private Long companyExposureCount;

    @ApiModelProperty("企业用户好感度")
    @JsonProperty("company_user_evaluate_score")
    @Field("company_user_evaluate_score")
    private Double companyUserEvaluateScore;

    @ApiModelProperty("企业口碑")
    @JsonProperty("company_reputation_score")
    @Field("company_reputation_score")
    private Double companyReputationScore;

    @ApiModelProperty("企业每月指标信息-企业曝光-企业口碑")
    @JsonProperty("company_eve_month_index_info")
    @Field("company_eve_month_index_info")
    private List<CompanyEveMonthIndexInfo> companyEveMonthIndexInfo;

    @ApiModelProperty("企业市场份额")
    @JsonProperty("company_market_share")
    @Field("company_market_share")
    private Double companyMarketShare;

    @ApiModelProperty("企业数字资产生存力")
    @JsonProperty("company_number_assets_lifetime")
    @Field("company_number_assets_lifetime")
    private Double companyNumberAssetsLifetime;

    @ApiModelProperty("企业竞争力指数")
    @JsonProperty("company_competitiveness")
    @Field("company_competitiveness")
    private Double companyCompetitiveness;

    @ApiModelProperty("企业用户增长速度")
    @JsonProperty("company_user_add_speed")
    @Field("company_user_add_speed")
    private Double companyUserAddSpeed;

    @ApiModelProperty("企业分值")
    @JsonProperty("company_score_value")
    @Field("company_score_value")
    private Double companyScoreValue;

    @ApiModelProperty("计算是否完成  1:是")
    @JsonProperty("finish_calculate")
    @Field("finish_calculate")
    private String finishCalculate;

    @ApiModelProperty("企业指数计算使用的代表性应用")
    @JsonProperty("company_index_representative_app")
    @Field("company_index_representative_app")
    private List<CompanyIndexRepresentativeApp> companyIndexRepresentativeApp;

    @ApiModelProperty("此字段表示当前索引是跑的那个月的数据")
    @JsonProperty("data_month")
    @Field("data_month")
    private Integer dataMonth;

    public BigDecimal queryPlatformPenetrateRatio(){
        if(!Objects.isNull(this.platformPenetrateRatio)){
            BigDecimal platformPenetrateRatio = new BigDecimal(this.platformPenetrateRatio);
            return platformPenetrateRatio.setScale(4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
        }
        return null;
    }

    public BigDecimal queryChannelCoverRatio() {
        if(!Objects.isNull(this.channelCoverRatio)){
            BigDecimal channelCoverRatio = new BigDecimal(this.channelCoverRatio);
            return channelCoverRatio.setScale(4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
        }
        return null;
    }

    public BigDecimal queryIndustryMultiple() {
        if(!Objects.isNull(this.industryMultiple)){
            BigDecimal industryMultiple = Objects.isNull(this.industryMultiple) ? BigDecimal.ZERO : new BigDecimal(this.industryMultiple);
            return industryMultiple.setScale(4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
        }
        return null;
    }

    public BigDecimal queryNumberAssetsMatrixSize() {
        if(!Objects.isNull(this.numberAssetsMatrixSize)){
            BigDecimal numberAssetsMatrixSize = Objects.isNull(this.numberAssetsMatrixSize) ? BigDecimal.ZERO : new BigDecimal(this.numberAssetsMatrixSize);
            return numberAssetsMatrixSize.setScale(4, BigDecimal.ROUND_HALF_UP);
        }
        return null;
    }

    public List<CompanyEveMonthIndexInfo> getCompanyEveMonthIndexInfo() {
        return CollectionUtils.isEmpty(this.companyEveMonthIndexInfo) ? new ArrayList<>() : this.companyEveMonthIndexInfo;
    }
    
    public String getModifyTime() {
		return DateUtils.dateFormatConvert(modifyTime);
	}
}
