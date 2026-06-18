package cn.ijiami.appcha.entity.statistics;

import java.util.List;

import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.entity.CompanyEntity;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.ijiami.appcha.util.DateUtils;
import cn.zyn.framework.es.domain.EsBusinessObject;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;

@Accessors(chain = true)
@ToString
@Data
@ApiModel(value = "EsAppLifeIndex", description = "es中app指标实体类")
//@Document(indexName = EsAppInfoConstant.FILED_APP_LIFE_INDEX)
@Document(indexName = "#{@environment.getProperty('es.index.appLife')}")
public class EsAppLifeIndex extends EsBusinessObject {

    @ApiModelProperty("应用名称")
    @JsonProperty("name")
    @Field("name")
    private String name;

    @ApiModelProperty("最新版本存在安全检测结果应用包文件md5")
    @JsonProperty("safe_detect_package_md5")
    @Field("safe_detect_package_md5")
    private String safeDetectPackageMd5;
    
    @ApiModelProperty("最新版本存在隐私检测结果应用包文件md5")
    @JsonProperty("privacy_detect_package_md5")
    @Field("privacy_detect_package_md5")
    private String privacyDetectPackageMd5;

    @ApiModelProperty("应用类型(1-Android 2- iOS 3-公众号 4-小程序)")
    @JsonProperty("app_type")
    @Field("app_type")
    private String appType;

    @ApiModelProperty("版本号")
    @JsonProperty("app_version")
    @Field("app_version")
    private String appVersion;

    @ApiModelProperty("新行业")
    @JsonProperty("economy_industry_info")
    @Field("economy_industry_info")
    private EconomyIndustryEntity economyIndustryInfo;

    @ApiModelProperty("运营主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> bussinessSubjectId;

    @ApiModelProperty("开发主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> developSubjectId;

    @ApiModelProperty("app寿命")
    @JsonProperty("number_assets_lifetime")
    @Field("number_assets_lifetime")
    private Integer numberAssetsLifetime;

    @ApiModelProperty("app更新间隔")
    @JsonProperty("number_assets_update_interval")
    @Field("number_assets_update_interval")
    private Double numberAssetsUpdateInterval;

    @ApiModelProperty("资产生态依赖度")
    @JsonProperty("number_assets_implant_sdk_api")
    @Field("number_assets_implant_sdk_api")
    private Long numberAssetsImplantSdkApi;

    @ApiModelProperty("半年更新频数详情")
    @JsonProperty("number_assets_update_frequency")
    @Field("number_assets_update_frequency")
    private NumberAssetsUpdateFrequency numberAssetsUpdateFrequency;

    @ApiModelProperty("存活率")
    @JsonProperty("number_assets_survival_rate")
    @Field("number_assets_survival_rate")
    private Double numberAssetsSurvivalRate;

    @ApiModelProperty("是否下架 1下架 2 在架")
    @JsonProperty("is_off_shelf")
    @Field("is_off_shelf")
    private Integer isOffShelf;

    @ApiModelProperty("安全风险详情")
    @JsonProperty("safe_risk")
    @Field("safe_risk")
    private SafeRisk safeRisk;

    @ApiModelProperty("合规风险评分")
    @JsonProperty("privacy_risk_score")
    @Field("privacy_risk_score")
    private Integer privacyRiskScore;

    @ApiModelProperty("是否境外传输")
    @JsonProperty("is_outside_transmission")
    @Field("is_outside_transmission")
    private Integer isOutsideTransmission;

    @ApiModelProperty("数据安全合规风险")
    @JsonProperty("security_compliance_risks")
    @Field("security_compliance_risks")
    private Integer securityComplianceRisks;

    @ApiModelProperty("是否违规收集个人信息")
    @JsonProperty("is_illegal_collection")
    @Field("is_illegal_collection")
    private Integer isIllegalCollection;

    @ApiModelProperty("是否存在明文传输")
    @JsonProperty("is_plaintext_transmission")
    @Field("is_plaintext_transmission")
    private Integer isPlaintextTransmission;

    @ApiModelProperty("是否被通报")
    @JsonProperty("is_bulletin")
    @Field("is_bulletin")
    private Integer isBulletin;

    @ApiModelProperty("是否恶意")
    @JsonProperty("is_evil")
    @Field("is_evil")
    private Integer isEvil;

    @ApiModelProperty("是否仿冒")
    @JsonProperty("is_counterfeit")
    @Field("is_counterfeit")
    private Integer isCounterfeit;

    @ApiModelProperty("是否盗版")
    @JsonProperty("is_piracy")
    @Field("is_piracy")
    private Integer isPiracy;

    @ApiModelProperty("是否签名被盗用")
    @JsonProperty("is_sign_usurp")
    @Field("is_sign_usurp")
    private Integer isSignUsurp;
    
    @ApiModelProperty("数字可信度得分")
    @JsonProperty("credibility_score")
    @Field("credibility_score")
    private Integer credibilityScore;

    @ApiModelProperty("入库时间")
    @JsonProperty(EsAppInfoConstant.FIELD_CREATE_TIME)
    @Field(EsAppInfoConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改时间")
    @JsonProperty(EsAppInfoConstant.FIELD_MODIFY_TIME)
    @Field(EsAppInfoConstant.FIELD_MODIFY_TIME)
    private String modifyTime;

    @ApiModelProperty("企业扩张力-应用渠道覆盖率")
    @JsonProperty("channel_cover_ratio")
    @Field("channel_cover_ratio")
    private Double channelCoverRatio;

    @ApiModelProperty("企业扩张力-主流渠道")
    @JsonProperty("cover_channel")
    @Field("cover_channel")
    private List<String> coverChannel;

    @ApiModelProperty("应用上月搜索指数")
    @JsonProperty("app_search_index")
    @Field("app_search_index")
    private Long appSearchIndex;

    @ApiModelProperty("app每月指标信息-数字资产影响力-用户口碑-负面评价占比-市场份额-用户增长速度-数字资产生存力")
    @JsonProperty("app_brand_exposure")
    @Field("app_brand_exposure")
    private List<AppEveMonthIndexInfo> appEveMonthIndexInfo;

    @ApiModelProperty("最早发版时间")
    @JsonProperty(EsAppInfoConstant.FIELD_FIRST_PUBLISH_TIME)
    @Field(EsAppInfoConstant.FIELD_FIRST_PUBLISH_TIME)
    private String firstPublishTime;

    @ApiModelProperty("应用上月下载量")
    @JsonProperty("download_count")
    @Field("download_count")
    private Long downloadCount;

    @ApiModelProperty("应用上月增长下载量")
    @JsonProperty("increase_download_count")
    @Field("increase_download_count")
    private Long increaseDownloadCount;

    @ApiModelProperty("是否疑系标签，true为疑系")
    @JsonProperty("suspected_to_be")
    @Field("suspected_to_be")
    private Boolean suspectedToBe;
    
    public String getModifyTime() {
		return DateUtils.dateFormatConvert(modifyTime);
	}

    // 以下代码应添加到 EsAppLifeIndex.java 类中

    public Integer getNumberAssetsLifetime() {
        return numberAssetsLifetime == null ? 0 : numberAssetsLifetime;
    }

    public Double getNumberAssetsUpdateInterval() {
        return numberAssetsUpdateInterval == null ? 0.0 : numberAssetsUpdateInterval;
    }

    public Long getNumberAssetsImplantSdkApi() {
        return numberAssetsImplantSdkApi == null ? 0L : numberAssetsImplantSdkApi;
    }

    public Double getNumberAssetsSurvivalRate() {
        return numberAssetsSurvivalRate == null ? 0.0 : numberAssetsSurvivalRate;
    }

    public Integer getPrivacyRiskScore() {
        return privacyRiskScore == null ? 0 : privacyRiskScore;
    }

    public Integer getCredibilityScore() {
        return credibilityScore == null ? 0 : credibilityScore;
    }

    public Double getChannelCoverRatio() {
        return channelCoverRatio == null ? 0.0 : channelCoverRatio;
    }

    public Long getAppSearchIndex() {
        return appSearchIndex == null ? 0L : appSearchIndex;
    }

    public Long getDownloadCount() {
        return downloadCount == null ? 0L : downloadCount;
    }



}
