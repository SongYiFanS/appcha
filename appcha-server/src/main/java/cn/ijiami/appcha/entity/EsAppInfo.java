package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;

/**
 * @author zhaibo
 */
@Accessors(chain = true)
@ToString
@Data
@ApiModel(value = "EsAppInfo", description = "es中app实体类")
@Document(indexName = EsAppInfoConstant.INDEX_NAME)
public class EsAppInfo extends EsBusinessObject {

    @ApiModelProperty("appId")
    @JsonProperty(EsAppInfoConstant.FIELD_APP_ID)
    @Field(EsAppInfoConstant.FIELD_APP_ID)
    private String appId;

    @ApiModelProperty("包名")
    @JsonProperty(EsAppInfoConstant.FIELD_PACKAGE_NAME)
    @Field(EsAppInfoConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("应用名称")
    @JsonProperty(EsAppInfoConstant.FIELD_NAME)
    @Field(EsAppInfoConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("应用LOGO")
    @JsonProperty(EsAppInfoConstant.FIELD_LOGO_PATH)
    @Field(EsAppInfoConstant.FIELD_LOGO_PATH)
    private String logoPath;

    @ApiModelProperty("全部名称")
    @JsonProperty(EsAppInfoConstant.FIELD_ALL_APP_NAME)
    @Field(EsAppInfoConstant.FIELD_ALL_APP_NAME)
    private String allAppName;

    @ApiModelProperty("应用类型(1-Android 2- iOS 3-公众号 4-小程序)")
    @JsonProperty(EsAppInfoConstant.FIELD_APP_TYPE)
    @Field(EsAppInfoConstant.FIELD_APP_TYPE)
    private String appType;

    @ApiModelProperty("原始账号id")
    @JsonProperty(EsAppInfoConstant.FIELD_ACCOUNT_ORIGINAL_ID)
    @Field(EsAppInfoConstant.FIELD_ACCOUNT_ORIGINAL_ID)
    private String accountOriginalId;

    @ApiModelProperty("运营主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_BUSSINESS_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> bussinessSubjectId;

    @ApiModelProperty("签名Md5")
    @JsonProperty(EsAppInfoConstant.FIELD_CERT_MD5)
    @Field(EsAppInfoConstant.FIELD_CERT_MD5)
    private String certMd5;

    @ApiModelProperty("下载数量")
    @JsonProperty(EsAppInfoConstant.FIELD_ALL_CHANNEL_DOWN_TOTAL)
    @Field(EsAppInfoConstant.FIELD_ALL_CHANNEL_DOWN_TOTAL)
    private Long allChannelDownTotal;

    @ApiModelProperty("开发主体id")
    @JsonProperty(EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID)
    @Field(value = EsAppInfoConstant.FIELD_DEVELOP_SUBJECT_ID,type = FieldType.Nested)
    private List<CompanyEntity> developSubjectId;

    @ApiModelProperty("录入方式")
    @JsonProperty(EsAppInfoConstant.FIELD_ENTER_WAY)
    @Field(EsAppInfoConstant.FIELD_ENTER_WAY)
    private String enterWay;

    @ApiModelProperty("最早版本ID")
    @JsonProperty(EsAppInfoConstant.FIELD_FIRST_VERSION_ID)
    @Field(EsAppInfoConstant.FIELD_FIRST_VERSION_ID)
    private String firstVersionId;

    @ApiModelProperty("最早版本")
    @JsonProperty(EsAppInfoConstant.FIELD_FIRST_VERSION)
    @Field(EsAppInfoConstant.FIELD_FIRST_VERSION)
    private String firstVersion;

    @ApiModelProperty("最新版本ID")
    @JsonProperty(EsAppInfoConstant.FIELD_LATEST_VERSION_ID)
    @Field(EsAppInfoConstant.FIELD_LATEST_VERSION_ID)
    private String latestVersionId;

    @ApiModelProperty("最新版本")
    @JsonProperty(EsAppInfoConstant.FIELD_LATEST_VERSION)
    @Field(EsAppInfoConstant.FIELD_LATEST_VERSION)
    private String latestVersion;

    @ApiModelProperty("正版标识 0:正版应用 1:盗版应用 2:未知")
    @JsonProperty(EsAppInfoConstant.FIELD_GENUINE_LOGO)
    @Field(EsAppInfoConstant.FIELD_GENUINE_LOGO)
    private String genuineLogo;


    @ApiModelProperty("高风险数量")
    @JsonProperty(EsAppInfoConstant.FIELD_HIGH_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_HIGH_RISK_COUNT)
    private Integer highRiskCount;

    @ApiModelProperty("中风险数量")
    @JsonProperty(EsAppInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    private Integer middleRiskCount;

    @ApiModelProperty("低风险数量")
    @JsonProperty(EsAppInfoConstant.FIELD_LOW_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_LOW_RISK_COUNT)
    private Integer lowRiskCount;

    @ApiModelProperty("违规取证")
    @JsonProperty(EsAppInfoConstant.FIELD_ILLEGAL_EVIDENCE)
    @Field(value = EsAppInfoConstant.FIELD_ILLEGAL_EVIDENCE,type = FieldType.Nested)
    private List<String> illegalEvidenceList;

    @ApiModelProperty("违规标识")
    @JsonProperty(EsAppInfoConstant.FIELD_ILLEGAL_LOGO)
    @Field(value = EsAppInfoConstant.FIELD_ILLEGAL_LOGO,type = FieldType.Nested)
    private List<String> illegalLogo;

    @ApiModelProperty("应用简介")
    @JsonProperty(EsAppInfoConstant.FIELD_INTRODUCTION)
    @Field(EsAppInfoConstant.FIELD_INTRODUCTION)
    private String introduction;

    @ApiModelProperty("是否恶意")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_EVIL)
    @Field(EsAppInfoConstant.FIELD_IS_EVIL)
    private String isEvil;

    @ApiModelProperty("是否高危")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_HIGH_BUG)
    @Field(EsAppInfoConstant.FIELD_IS_HIGH_BUG)
    private String isHighBug;

    @ApiModelProperty("是否高敏感权限")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_HIGH_SENSITIVE_AUTH)
    @Field(EsAppInfoConstant.FIELD_IS_HIGH_SENSITIVE_AUTH)
    private String isHighSensitiveAuth;

    @ApiModelProperty("是否违规")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_ILLEGAL)
    @Field(EsAppInfoConstant.FIELD_IS_ILLEGAL)
    private Integer isIllegal;

    @ApiModelProperty("是否隐私风险")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_PRIVACY_RISK)
    @Field(EsAppInfoConstant.FIELD_IS_PRIVACY_RISK)
    private Integer isPrivacyRisk;

    @ApiModelProperty("是否加固")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_REINFORCE)
    @Field(EsAppInfoConstant.FIELD_IS_REINFORCE)
    private String isReinforce;

    @ApiModelProperty("(小程序或公众号地址)url")
    @JsonProperty(EsAppInfoConstant.FIELD_LINK_URL)
    @Field(EsAppInfoConstant.FIELD_LINK_URL)
    private String linkUrl;

    @ApiModelProperty("apk包数量")
    @JsonProperty(EsAppInfoConstant.FIELD_PACKAGE_COUNT)
    @Field(EsAppInfoConstant.FIELD_PACKAGE_COUNT)
    private Integer packageCount;

    @ApiModelProperty("来源类型（1-微信小程序 2-QQ小程序 3-支付宝小程序）")
    @JsonProperty(EsAppInfoConstant.FIELD_PROGRAM_PLATFORMTYPE)
    @Field(EsAppInfoConstant.FIELD_PROGRAM_PLATFORMTYPE)
    private String programPlatformtype;

    @ApiModelProperty("加固信息")
    @JsonProperty(EsAppInfoConstant.FIELD_REINFORCE_INFO)
    @Field(EsAppInfoConstant.FIELD_REINFORCE_INFO)
    private String reinforceInfo;


    @ApiModelProperty("状态")
    @JsonProperty(EsAppInfoConstant.FIELD_STATUS)
    @Field(value = EsAppInfoConstant.FIELD_STATUS,type = FieldType.Nested)
    private List<String> status;

    @ApiModelProperty("版本数量")
    @JsonProperty(EsAppInfoConstant.FIELD_VERSION_COUNT)
    @Field(EsAppInfoConstant.FIELD_VERSION_COUNT)
    private Integer versionCount;

    @ApiModelProperty("描述信息")
    @JsonProperty(EsAppInfoConstant.FIELD_DESCRIPTION)
    @Field(EsAppInfoConstant.FIELD_DESCRIPTION)
    private String description;

    @ApiModelProperty("区域列表")
    @JsonProperty(EsAppInfoConstant.FIELD_AREA_LIST)
    @Field(value = EsAppInfoConstant.FIELD_AREA_LIST,type = FieldType.Nested)
    private List<AreaEntity> areaList;

    @ApiModelProperty("漏洞列表")
    @JsonProperty(EsAppInfoConstant.FIELD_BUG_LIST)
    @Field(value = EsAppInfoConstant.FIELD_BUG_LIST,type = FieldType.Nested)
    private List<BugEntity> bugList;

    @ApiModelProperty("渠道列表")
    @JsonProperty(EsAppInfoConstant.FIELD_CHANNEL_LIST)
    @Field(value = EsAppInfoConstant.FIELD_CHANNEL_LIST,type = FieldType.Nested)
    private List<AppChannelEntity> channelList;

    @ApiModelProperty("恶意列表")
    @JsonProperty(EsAppInfoConstant.FIELD_EVIL_LIST)
    @Field(value = EsAppInfoConstant.FIELD_EVIL_LIST,type = FieldType.Nested)
    private List<EvilEntity> evilList;

    @ApiModelProperty("功能分类列表")
    @JsonProperty(EsAppInfoConstant.FIELD_FUNCTION_CATEGORY_LIST)
    @Field(value = EsAppInfoConstant.FIELD_FUNCTION_CATEGORY_LIST,type = FieldType.Nested)
    private List<FunctionCategoryEntity> functionCategoryList;

    @ApiModelProperty("过度滥用授权")
    @JsonProperty(EsAppInfoConstant.FIELD_OVER_ABUSE_AUTH)
    @Field(EsAppInfoConstant.FIELD_OVER_ABUSE_AUTH)
    private Integer overAbuseAuth;

    @ApiModelProperty("过度声明身份验证")
    @JsonProperty(EsAppInfoConstant.FIELD_OVER_STATEMENT_AUTH)
    @Field(EsAppInfoConstant.FIELD_OVER_STATEMENT_AUTH)
    private Integer overStatementAuth;

    @ApiModelProperty("入库时间")
    @JsonProperty(EsAppInfoConstant.FIELD_CREATE_TIME)
    @Field(EsAppInfoConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改时间")
    @JsonProperty(EsAppInfoConstant.FIELD_MODIFY_TIME)
    @Field(EsAppInfoConstant.FIELD_MODIFY_TIME)
    private String modifyTime;

    @ApiModelProperty("检测时间")
    @JsonProperty(EsAppInfoConstant.FIELD_DETECT_TIME)
    @Field(EsAppInfoConstant.FIELD_DETECT_TIME)
    private String detectTime;

    @ApiModelProperty("第一次收集时间")
    @JsonProperty(EsAppInfoConstant.FIELD_FIRST_COLLECT_TIME)
    @Field(EsAppInfoConstant.FIELD_FIRST_COLLECT_TIME)
    private String firstCollectTime;

    @ApiModelProperty("首次出版时间")
    @JsonProperty(EsAppInfoConstant.FIELD_FIRST_PUBLISH_TIME)
    @Field(EsAppInfoConstant.FIELD_FIRST_PUBLISH_TIME)
    private String firstPublishTime;

    @ApiModelProperty("最新采集时间")
    @JsonProperty(EsAppInfoConstant.FIELD_LATEST_COLLECT_TIME)
    @Field(EsAppInfoConstant.FIELD_LATEST_COLLECT_TIME)
    private String latestCollectTime;

    @ApiModelProperty("最新发布时间")
    @JsonProperty(EsAppInfoConstant.FIELD_LATEST_PUBLISH_TIME)
    @Field(EsAppInfoConstant.FIELD_LATEST_PUBLISH_TIME)
    private String latestPublishTime;

    @ApiModelProperty("隐私检测时间")
    @JsonProperty(EsAppInfoConstant.FIELD_PRIVACY_DETECT_TIME)
    @Field(EsAppInfoConstant.FIELD_PRIVACY_DETECT_TIME)
    private String privacyDetectTime;

    @ApiModelProperty("app版本")
    @JsonProperty("app_version_list")
    @Field("app_version_list")
    private List<EsAppVersion> appVersionList;

    @ApiModelProperty("二维码")
    @JsonProperty(EsAppInfoConstant.FIELD_QRCODE_PATH)
    @Field(EsAppInfoConstant.FIELD_QRCODE_PATH)
    private String qrcodePath;

    @ApiModelProperty("应用关键字")
    @JsonProperty(EsAppInfoConstant.FIELD_APP_KEYWORD)
    @Field(EsAppInfoConstant.FIELD_APP_KEYWORD)
    private String appKeyword;

    @ApiModelProperty("风险详情")
    @JsonProperty(EsAppInfoConstant.ASSETS_RISK_DETAIL)
    @Field(value = EsAppInfoConstant.ASSETS_RISK_DETAIL,type = FieldType.Nested)
    private List<RiskDetail> riskDetail;

    @ApiModelProperty("风险")
    @JsonProperty(EsAppInfoConstant.ASSETS_IS_RISK)
    @Field(EsAppInfoConstant.ASSETS_IS_RISK)
    private Integer isRisk;

    @ApiModelProperty("被仿冒应用")
    @JsonProperty(EsAppInfoConstant.FIELD_BE_COUNTERFEITED)
    @Field(value = EsAppInfoConstant.FIELD_BE_COUNTERFEITED,type = FieldType.Nested)
    private List<AppCounterfeitsEntity> beCounterfeited;

    @ApiModelProperty("是否下架 1已下架 2未下架")
    @JsonProperty(EsAppInfoConstant.IS_OFF_SHELF)
    @Field(EsAppInfoConstant.IS_OFF_SHELF)
    private Integer isOffShelf;

    @ApiModelProperty("最新版本最晚发布时间")
    @JsonProperty(EsAppInfoConstant.LATEST_VERSION_LAST_PUBLISH_TIME)
    @Field(EsAppInfoConstant.LATEST_VERSION_LAST_PUBLISH_TIME)
    public String latestVersionLastPublishTime;

    @ApiModelProperty("应用语言")
    @JsonProperty(EsAppInfoConstant.PACKAGE_LANGUAGE)
    @Field(EsAppInfoConstant.PACKAGE_LANGUAGE)
    private List<String> packageLanguage;

    @ApiModelProperty("备案类型和备案号")
    @JsonProperty(EsAppInfoConstant.FIELD_RECORD_INFO)
    @Field(value = EsAppInfoConstant.FIELD_RECORD_INFO,type = FieldType.Nested)
    private List<RecordEntity> recordNumberInfo;

    @ApiModelProperty("备案号")
    @JsonProperty(EsAppInfoConstant.FIELD_RECORD_NUMBER)
    @Field(EsAppInfoConstant.FIELD_RECORD_NUMBER)
    private String recordNumber;

    @ApiModelProperty("备案类型")
    @JsonProperty(EsAppInfoConstant.FIELD_RECORD_TYPE)
    @Field(EsAppInfoConstant.FIELD_RECORD_TYPE)
    private String recordType;

    @ApiModelProperty("功能分类列表-新")
    @JsonProperty(EsAppInfoConstant.FIELD_CATEGORY_LIST)
    @Field(EsAppInfoConstant.FIELD_CATEGORY_LIST)
    private List<CategoryEntity> categoryList;

    @ApiModelProperty("板块信息")
    @JsonProperty(EsAppInfoConstant.SECTION_LIST)
    @Field(EsAppInfoConstant.SECTION_LIST)
    private List<SectionEntity> sectionList;
}
