package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsAppPackageInfoConstant;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.ToString;
import lombok.experimental.Accessors;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author zhaibo
 */
@Accessors(chain = true)
@ToString
@ApiModel(value = "ESAppPackageInfo", description = "es中apk实体类")
@Document(indexName = EsAppPackageInfoConstant.INDEX_NAME)
public class EsAppPackageInfo extends EsBusinessObject {

    @ApiModelProperty("appId")
    @Field(EsAppPackageInfoConstant.FIELD_APP_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_APP_ID)
    private String appId;

    @ApiModelProperty("应用包id")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_ID)
    private String packageId;

    @ApiModelProperty("应用名称")
    @Field(EsAppPackageInfoConstant.FIELD_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("包名")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("应用包md5")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_MD5)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_MD5)
    private String packageMd5;

    @ApiModelProperty("签名md5")
    @Field(EsAppPackageInfoConstant.FIELD_SIGN_MD5)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SIGN_MD5)
    private String signMd5;

    @ApiModelProperty("应用LOGO")
    @Field(EsAppPackageInfoConstant.FIELD_LOGO_PATH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_LOGO_PATH)
    private String logoPath;

    @ApiModelProperty("应用包路径")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_PATH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_PATH)
    private String packagePath;

    @ApiModelProperty("应用包大小")
    @Field(EsAppPackageInfoConstant.FIELD_PACKAGE_SIZE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PACKAGE_SIZE)
    private String packageSize;

    @ApiModelProperty("应用包版本")
    @Field(EsAppPackageInfoConstant.FIELD_APP_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_APP_VERSION)
    private String appVersion;

    @ApiModelProperty("应用包版本")
    @Field(EsAppPackageInfoConstant.FIELD_SUB_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SUB_VERSION)
    private String subVersion;

    @ApiModelProperty("应用包描述")
    @Field(EsAppPackageInfoConstant.FIELD_DESCRIPTION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DESCRIPTION)
    private String description;

    @ApiModelProperty("应用包简介")
    @Field(EsAppPackageInfoConstant.FIELD_INTRODUCTION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_INTRODUCTION)
    private String introduction;

    @ApiModelProperty("检测分数")
    @Field(EsAppPackageInfoConstant.FIELD_DETECTION_SCORE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECTION_SCORE)
    private Double detectionScore;

    @ApiModelProperty("核查依据 0:官方应用 1:备案数据 2:渠道官方标识 3:线下核查 4:未知 5:人工确认")
    @Field(EsAppPackageInfoConstant.FIELD_CHECK_ACCORDING)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CHECK_ACCORDING)
    private String checkAccording;

    @ApiModelProperty("ios原始账号id")
    @Field(EsAppPackageInfoConstant.FIELD_ACCOUNT_ORIGINAL_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_ACCOUNT_ORIGINAL_ID)
    private String accountOriginalId;

    @ApiModelProperty("开发主体id")
    @Field(EsAppPackageInfoConstant.FIELD_DEVELOP_SUBJECT_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DEVELOP_SUBJECT_ID)
    private List<CompanyEntity> developSubjectId;

    @ApiModelProperty("运营主体id")
    @Field(EsAppPackageInfoConstant.FIELD_BUSSINESS_SUBJECT_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_BUSSINESS_SUBJECT_ID)
    private List<CompanyEntity> bussinessSubjectId;

    @ApiModelProperty("应用包类型")
    @Field(EsAppPackageInfoConstant.FIELD_APP_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_APP_TYPE)
    private String appType;

    @ApiModelProperty("下载总量")
    @Field(EsAppPackageInfoConstant.FIELD_DOWNLOAD_TOTAL)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DOWNLOAD_TOTAL)
    private Long downloadTotal;

    @ApiModelProperty("录入方式")
    @Field(EsAppPackageInfoConstant.FIELD_ENTER_WAY)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_ENTER_WAY)
    private String enterWay;

    @ApiModelProperty("是否恶意")
    @Field(EsAppPackageInfoConstant.FIELD_IS_EVIL)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_EVIL)
    private Integer isEvil;

    @ApiModelProperty("是否高危")
    @Field(EsAppPackageInfoConstant.FIELD_IS_HIGH_BUG)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_HIGH_BUG)
    private Integer isHighBug;

    @ApiModelProperty("是否高敏感权限")
    @Field(EsAppPackageInfoConstant.FIELD_IS_HIGH_SENSITIVE_AUTH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_HIGH_SENSITIVE_AUTH)
    private Integer isHighSensitiveAuth;

    @ApiModelProperty("是否违规")
    @Field(EsAppPackageInfoConstant.FIELD_IS_ILLEGAL)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_ILLEGAL)
    private Integer isIllegal;


    @ApiModelProperty("是否个人隐私风险")
    @Field(EsAppPackageInfoConstant.FIELD_IS_PRIVACY_RISK)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_PRIVACY_RISK)
    private Integer isPrivacyRisk;

    @ApiModelProperty("是否加固")
    @Field(EsAppPackageInfoConstant.FIELD_IS_REINFORCE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_REINFORCE)
    private Integer isReinforce;

    @ApiModelProperty("是否最新版本")
    @Field(EsAppPackageInfoConstant.FIELD_IS_LATEST_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_LATEST_VERSION)
    private Integer isLatestVersion;

    @ApiModelProperty("高风险数量")
    @Field(EsAppPackageInfoConstant.FIELD_HIGH_RISK_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_HIGH_RISK_COUNT)
    private Integer highRiskCount;

    @ApiModelProperty("高敏感权限数量")
    @Field(EsAppPackageInfoConstant.FIELD_HIGH_SENSITIVE_AUTH_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_HIGH_SENSITIVE_AUTH_COUNT)
    private Integer highSensitiveAuthCount;

    @ApiModelProperty("中风险数量")
    @Field(EsAppPackageInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    private Integer middleRiskCount;

    @ApiModelProperty("中敏感权限数量")
    @Field(EsAppPackageInfoConstant.FIELD_MIDDLE_SENSITIVE_AUTH_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MIDDLE_SENSITIVE_AUTH_COUNT)
    private Integer middleSensitiveAuthCount;

    @ApiModelProperty("低风险数量")
    @Field(EsAppPackageInfoConstant.FIELD_LOW_RISK_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_LOW_RISK_COUNT)
    private Integer lowRiskCount;

    @ApiModelProperty("低敏感权限数量")
    @Field(EsAppPackageInfoConstant.FIELD_LOW_SENSITIVE_AUTH_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_LOW_SENSITIVE_AUTH_COUNT)
    private Integer lowSensitiveAuthCount;

    @ApiModelProperty("sdk数量")
    @Field(EsAppPackageInfoConstant.FIELD_SDK_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SDK_COUNT)
    private Integer sdkCount;

    @ApiModelProperty("sdk高危数量")
    @Field(EsAppPackageInfoConstant.FIELD_SDK_HIGH_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SDK_HIGH_COUNT)
    private Integer sdkHighCount;

    @ApiModelProperty("过度滥用授权")
    @Field(EsAppPackageInfoConstant.FIELD_OVER_ABUSE_AUTH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_OVER_ABUSE_AUTH)
    private Integer overAbuseAuth;

    @ApiModelProperty("过度声明身份验证")
    @Field(EsAppPackageInfoConstant.FIELD_OVER_STATEMENT_AUTH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_OVER_STATEMENT_AUTH)
    private Integer overStatementAuth;

    @ApiModelProperty("加固信息")
    @Field(EsAppPackageInfoConstant.FIELD_REINFORCE_INFO)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_REINFORCE_INFO)
    private String reinforceInfo;

    @ApiModelProperty("SDK类型")
    @Field(EsAppPackageInfoConstant.FIELD_SDK_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SDK_TYPE)
    private String sdkType;

    @ApiModelProperty(name = "应用来源",dataType = "1:人工，2：官网，3：应用商店，4：其他")
    @Field(EsAppPackageInfoConstant.FIELD_DATA_SOURCE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DATA_SOURCE)
    private String dataSource;

    @ApiModelProperty("审批状态")
    @Field(EsAppPackageInfoConstant.FIELD_APPROVE_STATUS)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_APPROVE_STATUS)
    private String approveStatus;

    @ApiModelProperty("录入状态")
    @Field(EsAppPackageInfoConstant.FIELD_ENTRY_STATUS)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_ENTRY_STATUS)
    private String entryStatus;

    @ApiModelProperty("创建人id")
    @Field(EsAppPackageInfoConstant.FIELD_CREATE_USER_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CREATE_USER_ID)
    private String createUserId;

    @ApiModelProperty("创建人登陆名称")
    @Field(EsAppPackageInfoConstant.FIELD_CREATE_USER_LOGINNAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CREATE_USER_LOGINNAME)
    private String createUserLoginname;

    @ApiModelProperty("修改人id")
    @Field(EsAppPackageInfoConstant.FIELD_MODIFY_USER_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MODIFY_USER_ID)
    private String modifyUserId;

    @ApiModelProperty("修改人用户登录名")
    @Field(EsAppPackageInfoConstant.FIELD_MODIFY_USER_LOGINNAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MODIFY_USER_LOGINNAME)
    private String modifyUserLoginname;

    @ApiModelProperty("租户id")
    @Field(EsAppPackageInfoConstant.FIELD_TENANT_ID)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_TENANT_ID)
    private String tenantId;

    @ApiModelProperty("租户名称")
    @Field(EsAppPackageInfoConstant.FIELD_TENANT_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_TENANT_NAME)
    private String tenantName;

    @ApiModelProperty("逻辑删除")
    @Field(EsAppPackageInfoConstant.FIELD_LOGIC_DELETE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_LOGIC_DELETE)
    private String logicDelete;

    @ApiModelProperty("上传文件名称")
    @Field(EsAppPackageInfoConstant.FIELD_UPLOAD_FILE_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_UPLOAD_FILE_NAME)
    private String uploadFileName;

    @ApiModelProperty("下载文件url")
    @Field(EsAppPackageInfoConstant.FIELD_DOWNLOAD_URL)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DOWNLOAD_URL)
    private String downloadUrl;

    @ApiModelProperty("apk区域列表")
    @Field(EsAppPackageInfoConstant.FIELD_AREA_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_AREA_LIST)
    private List<AreaEntity> areaList;

    @ApiModelProperty("漏洞列表")
    @Field(EsAppPackageInfoConstant.FIELD_BUG_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_BUG_LIST)
    private List<BugEntity> bugList;

    @ApiModelProperty("渠道列表")
    @Field(EsAppPackageInfoConstant.FIELD_CHANNEL_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CHANNEL_LIST)
    private List<ChannelEntity> channelList;

    @ApiModelProperty("渠道数量")
    @Field(EsAppPackageInfoConstant.FIELD_CHANNEL_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CHANNEL_COUNT)
    private Integer channelCount;

    @ApiModelProperty("恶意列表")
    @Field(EsAppPackageInfoConstant.FIELD_EVIL_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_EVIL_LIST)
    private List<EvilEntity> evilList;

    @ApiModelProperty("apk功能分类列表")
    @Field(EsAppPackageInfoConstant.FIELD_FUNCTION_CATEGORY_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_FUNCTION_CATEGORY_LIST)
    private List<FunctionCategoryEntity> functionCategoryList;

    @ApiModelProperty("app区域表")
    @Field(EsAppPackageInfoConstant.FIELD_AREA_INFO_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_AREA_INFO_LIST)
    private List<AreaEntity> areaInfoList;

    @ApiModelProperty("app功能类型表")
    @Field(EsAppPackageInfoConstant.FIELD_FUNCTION_INFO_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_FUNCTION_INFO_LIST)
    private List<FunctionCategoryEntity> functionInfoList;

    @ApiModelProperty("隐私授权列表")
    @Field(EsAppPackageInfoConstant.FIELD_PRIVACY_AUTH_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PRIVACY_AUTH_LIST)
    private List<PrivacyAuthEntity> privacyAuthList;

    @ApiModelProperty("个人信息")
    @Field(EsAppPackageInfoConstant.FIELD_PRIVACY_PERSONAL_INFO_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PRIVACY_PERSONAL_INFO_LIST)
    private List<PrivacyPersonalInfoEntity> privacyPersonalInfoList;

    @ApiModelProperty("个人信息违规类型")
    @Field(EsAppPackageInfoConstant.FIELD_PRIVACY_RISK_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PRIVACY_RISK_TYPE)
    private List<String> privacyRiskType;

    @ApiModelProperty("个人信息164违规类型")
    @Field(EsAppPackageInfoConstant.PRIVACY_RISK_164_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.PRIVACY_RISK_164_TYPE)
    private List<String> privacyRisk164Type;

    @ApiModelProperty("个人信息191违规类型")
    @Field(EsAppPackageInfoConstant.PRIVACY_RISK_191_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.PRIVACY_RISK_191_TYPE)
    private List<String> privacyRisk191Type;

    @ApiModelProperty("整改列表")
    @Field(EsAppPackageInfoConstant.FIELD_RECT_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_RECT_LIST)
    private List<RectInfo> rectList;

    @ApiModelProperty("个人信息违规项的数量")
    @Field(EsAppPackageInfoConstant.FIELD_PRIVACY_RISK_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PRIVACY_RISK_COUNT)
    private Integer privacyRiskCount;

    @ApiModelProperty("个人信息164违规项的数量")
    @Field(EsAppPackageInfoConstant.PRIVACY_RISK_164_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.PRIVACY_RISK_164_COUNT)
    private Integer privacyRisk164Count;

    @ApiModelProperty("个人信息191违规项的数量")
    @Field(EsAppPackageInfoConstant.PRIVACY_RISK_191_COUNT)
    @JsonProperty(EsAppPackageInfoConstant.PRIVACY_RISK_191_COUNT)
    private Integer privacyRisk191Count;

    @ApiModelProperty("sdk列表")
    @Field(EsAppPackageInfoConstant.FIELD_SDK_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SDK_LIST)
    private List<SdkEntity> sdkList;

    @ApiModelProperty("日")
    @Field(EsAppPackageInfoConstant.FIELD_DAY)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DAY)
    private String day;

    @ApiModelProperty("月")
    @Field(EsAppPackageInfoConstant.FIELD_MONTH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MONTH)
    private String month;

    @ApiModelProperty("正版标识")
    @Field(EsAppPackageInfoConstant.FIELD_GENUINE_LOGO)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_GENUINE_LOGO)
    private String genuineLogo;

    @ApiModelProperty("周")
    @Field(EsAppPackageInfoConstant.FIELD_WEEK)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_WEEK)
    private String week;

    @ApiModelProperty("采集时间")
    @Field(EsAppPackageInfoConstant.FIELD_COLLECT_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_COLLECT_TIME)
    private String collectTime;

    @ApiModelProperty("入库时间")
    @Field(EsAppPackageInfoConstant.FIELD_CREATE_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("出版时间")
    @Field(EsAppPackageInfoConstant.FIELD_PUBLISH_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PUBLISH_TIME)
    private String publishTime;

    @ApiModelProperty("检测时间")
    @Field(EsAppPackageInfoConstant.FIELD_DETECT_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECT_TIME)
    private String detectTime;

    @ApiModelProperty("隐私检测时间")
    @Field(EsAppPackageInfoConstant.FIELD_PRIVACY_DETECT_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_PRIVACY_DETECT_TIME)
    private String privacyDetectTime;

    @ApiModelProperty("修改时间")
    @Field(EsAppPackageInfoConstant.FIELD_MODIFY_TIME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MODIFY_TIME)
    private String modifyTime;

    @ApiModelProperty(value = "SDK官网入口地址")
    @Field(EsAppPackageInfoConstant.FIELD_OFFICIAL_WEBSITE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_OFFICIAL_WEBSITE)
    private String officialWebsite;

    @ApiModelProperty(value = "文件路径")
    @Field(EsAppPackageInfoConstant.FIELD_FILE_PATH)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_FILE_PATH)
    private String filePath;

    @ApiModelProperty(value = "申明权限名称")
    @Field(EsAppPackageInfoConstant.FIELD_AUTH_NAME)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_AUTH_NAME)
    private String authName;

    @ApiModelProperty(value = "最低编译版本")
    @Field(EsAppPackageInfoConstant.FIELD_MIN_SDK_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_MIN_SDK_VERSION)
    private String minSdkVersion;

    @ApiModelProperty(value = "新特性版本")
    @Field(EsAppPackageInfoConstant.FIELD_TARGET_SDK_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_TARGET_SDK_VERSION)
    private String targetSdkVersion;

    @ApiModelProperty(value = "编译版本")
    @Field(EsAppPackageInfoConstant.FIELD_COMPILED_SDK_VERSION)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_COMPILED_SDK_VERSION)
    private String compiledSdkVersion;

    @ApiModelProperty(value = "是否收费(0:否 1:是)")
    @Field(EsAppPackageInfoConstant.FIELD_IS_CHARGE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_CHARGE)
    private String isCharge;

    @ApiModelProperty(value = "系统类型(1-Android 2-ios)")
    @Field(EsAppPackageInfoConstant.FIELD_SYSTEM_TYPE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SYSTEM_TYPE)
    private String systemType;

    @ApiModelProperty(value = "检测列表")
    @Field(EsAppPackageInfoConstant.FIELD_DETECTION_LIST)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_DETECTION_LIST)
    private List<DetectionEntity> detectionList;

    @ApiModelProperty("违规标识")
    @Field(EsAppPackageInfoConstant.FIELD_ILLEGAL_LOGO)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_ILLEGAL_LOGO)
    private List<String> illegalLogoList;

    @ApiModelProperty("应用包关键字")
    @Field(EsAppPackageInfoConstant.FIELD_APP_KEYWORD)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_APP_KEYWORD)
    private String appKeyword;

    @ApiModelProperty("安全渗透上传数（初始为0）")
    @Field("safe_infiltration_upload_count")
    @JsonProperty("safe_infiltration_upload_count")
    private Integer safeInfiltrationUploadCount = 0;

    @ApiModelProperty("个人信息上传数（初始为0）")
    @Field("privacy_infiltration_upload_count")
    @JsonProperty("privacy_infiltration_upload_count")
    private Integer privacyInfiltrationUploadCount = 0;

    @ApiModelProperty("高危渗透风险数（初始为0）")
    @Field("high_infiltration_risk_count")
    @JsonProperty("high_infiltration_risk_count")
    private Integer highInfiltrationRiskCount = 0;

    @ApiModelProperty("中危渗透风险数（初始为0）:")
    @Field("middle_infiltration_risk_count")
    @JsonProperty("middle_infiltration_risk_count")
    private Integer middleInfiltrationRiskCount = 0;

    @ApiModelProperty("低危渗透风险数（初始为0）")
    @Field("low_infiltration_risk_count")
    @JsonProperty("low_infiltration_risk_count")
    private Integer lowInfiltrationRiskCount = 0;

    @ApiModelProperty("个人隐私渗透风险列表")
    @Field("privacy_infiltration_list")
    @JsonProperty("privacy_infiltration_list")
    private List<PrivacyInfiltrationItem> privacyInfiltrationList;

    @ApiModelProperty("安全渗透测试结果列表")
    @Field("safe_infiltration_list")
    @JsonProperty("safe_infiltration_list")
    private List<SafeInfiltrationItem> safeInfiltrationList;

    @ApiModelProperty("评估未达标个数")
    @Field("not_standard_count")
    @JsonProperty("not_standard_count")
    private Integer notStandardCount;

    @ApiModelProperty("境外传输风险")
    @Field("privacy_ip_address_list")
    @JsonProperty("privacy_ip_address_list")
    private List<PrivacyIpAddress> privacyIpAddressList;

    @ApiModelProperty("境外传输风险个数")
    @Field("privacy_ip_address_count")
    @JsonProperty("privacy_ip_address_count")
    private Integer privacyIpAddressCount;

    @ApiModelProperty("是否下架 1已下架 2未下架")
    @Field(EsAppPackageInfoConstant.IS_OFF_SHELF)
    @JsonProperty(EsAppPackageInfoConstant.IS_OFF_SHELF)
    private Integer isOffShelf;

    @ApiModelProperty("签名信息")
    @Field(EsAppPackageInfoConstant.FIELD_SIGNATURE)
    @JsonProperty(EsAppPackageInfoConstant.FIELD_SIGNATURE)
    public String signature;

    @ApiModelProperty("是否境外传输")
    @JsonProperty(EsAppPackageInfoConstant.FIELD_IS_OUTSIDE_TRANSMISSION)
    @Field(EsAppPackageInfoConstant.FIELD_IS_OUTSIDE_TRANSMISSION)
    private Integer isOutsideTransmission;

    @JsonProperty(EsAppPackageInfoConstant.MANIFEST_ACTIVITY)
    @Field(EsAppPackageInfoConstant.MANIFEST_ACTIVITY)
    private List<String> manifestActivity;

    @JsonProperty(EsAppPackageInfoConstant.MANIFEST_RECEIVER)
    @Field(EsAppPackageInfoConstant.MANIFEST_RECEIVER)
    private List<String> manifestReceiver;

    @JsonProperty(EsAppPackageInfoConstant.MANIFEST_PROVIDER)
    @Field(EsAppPackageInfoConstant.MANIFEST_PROVIDER)
    private List<List<EsXmlAttribute>> manifestProvider;

    @JsonProperty(EsAppPackageInfoConstant.MANIFEST_SERVICE)
    @Field(EsAppPackageInfoConstant.MANIFEST_SERVICE)
    private List<String> manifestService;

    @JsonProperty(EsAppPackageInfoConstant.CERT_SUBJECT)
    @Field(EsAppPackageInfoConstant.CERT_SUBJECT)
    private String certSubject;

    @JsonProperty(EsAppPackageInfoConstant.CERT_ISSUER)
    @Field(EsAppPackageInfoConstant.CERT_ISSUER)
    private String certIssuer;

    @JsonProperty(EsAppPackageInfoConstant.CERT_SHA1)
    @Field(EsAppPackageInfoConstant.CERT_SHA1)
    private String certSha1;

    @JsonProperty(EsAppPackageInfoConstant.CERT_SHA256)
    @Field(EsAppPackageInfoConstant.CERT_SHA256)
    private String certSha256;

    @JsonProperty(EsAppPackageInfoConstant.CERT_SERIAL_NUMBER)
    @Field(EsAppPackageInfoConstant.CERT_SERIAL_NUMBER)
    private String certSerialNumber;

    @JsonProperty(EsAppPackageInfoConstant.CERT_PUBLIC_ALGORITHM)
    @Field(EsAppPackageInfoConstant.CERT_PUBLIC_ALGORITHM)
    private String certPublicAlgorithm;

    @JsonProperty(EsAppPackageInfoConstant.CERT_ALGORITHM)
    @Field(EsAppPackageInfoConstant.CERT_ALGORITHM)
    private String certAlgorithm;

    @JsonProperty(EsAppPackageInfoConstant.CERT_ALGORITHM_OID)
    @Field(EsAppPackageInfoConstant.CERT_ALGORITHM_OID)
    private String certAlgorithmOid;

    @JsonProperty(EsAppPackageInfoConstant.CERT_VERSION)
    @Field(EsAppPackageInfoConstant.CERT_VERSION)
    private Integer certVersion;

    @JsonProperty(EsAppPackageInfoConstant.CERT_VALID_DATE_BEGIN)
    @Field(EsAppPackageInfoConstant.CERT_VALID_DATE_BEGIN)
    private String certValidDateBegin;

    @JsonProperty(EsAppPackageInfoConstant.CERT_VALID_DATE_END)
    @Field(EsAppPackageInfoConstant.CERT_VALID_DATE_END)
    private String certValidDateEnd;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_PACKAGE_NAME_PATH)
    @Field(EsAppPackageInfoConstant.ATOMIC_PACKAGE_NAME_PATH)
    private String atomicPackageNamePath;

    @JsonProperty(EsAppPackageInfoConstant.DEX_CLASS_NAME_PATH)
    @Field(EsAppPackageInfoConstant.DEX_CLASS_NAME_PATH)
    private String dexClassNamePath;

    @JsonProperty(EsAppPackageInfoConstant.INNER_FILE_NAME_PATH)
    @Field(EsAppPackageInfoConstant.INNER_FILE_NAME_PATH)
    private String innerFileNamePath;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_URL_LIST)
    @Field(EsAppPackageInfoConstant.ATOMIC_URL_LIST)
    private List<EsUrl> urlList;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_IP_LIST)
    @Field(EsAppPackageInfoConstant.ATOMIC_IP_LIST)
    private List<EsIp> ipList;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_DOMAIN_LIST)
    @Field(EsAppPackageInfoConstant.ATOMIC_DOMAIN_LIST)
    private List<EsDomain> domainList;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_PHONE_LIST)
    @Field(EsAppPackageInfoConstant.ATOMIC_PHONE_LIST)
    private List<EsPhone> phoneList;

    @JsonProperty(EsAppPackageInfoConstant.ATOMIC_EMAIL_LIST)
    @Field(EsAppPackageInfoConstant.ATOMIC_EMAIL_LIST)
    private List<EsEmail> emailList;

    @JsonProperty(EsAppPackageInfoConstant.ARSC_STRING_PATH)
    @Field(EsAppPackageInfoConstant.ARSC_STRING_PATH)
    private String arscStringPath;

    @JsonProperty(EsAppPackageInfoConstant.MANIFEST_USES_PERMISSION)
    @Field(EsAppPackageInfoConstant.MANIFEST_USES_PERMISSION)
    private List<String> manifestUsesPermission;

    @JsonProperty(EsAppPackageInfoConstant.PACKAGE_LANGUAGE)
    @Field(EsAppPackageInfoConstant.PACKAGE_LANGUAGE)
    private List<String> packageLanguage;

    public String getArscStringPath() {
        return arscStringPath;
    }

    public void setArscStringPath(String arscStringPath) {
        this.arscStringPath = arscStringPath;
    }

    public List<EsUrl> getUrlList() {
        return urlList;
    }

    public void setUrlList(List<EsUrl> urlList) {
        this.urlList = urlList;
    }

    public List<EsIp> getIpList() {
        return ipList;
    }

    public void setIpList(List<EsIp> ipList) {
        this.ipList = ipList;
    }

    public List<EsDomain> getDomainList() {
        return domainList;
    }

    public void setDomainList(List<EsDomain> domainList) {
        this.domainList = domainList;
    }

    public List<EsPhone> getPhoneList() {
        return phoneList;
    }

    public void setPhoneList(List<EsPhone> phoneList) {
        this.phoneList = phoneList;
    }

    public List<EsEmail> getEmailList() {
        return emailList;
    }

    public void setEmailList(List<EsEmail> emailList) {
        this.emailList = emailList;
    }

    public String getAtomicPackageNamePath() {
        return atomicPackageNamePath;
    }

    public void setAtomicPackageNamePath(String atomicPackageNamePath) {
        this.atomicPackageNamePath = atomicPackageNamePath;
    }

    public String getDexClassNamePath() {
        return dexClassNamePath;
    }

    public void setDexClassNamePath(String dexClassNamePath) {
        this.dexClassNamePath = dexClassNamePath;
    }

    public String getInnerFileNamePath() {
        return innerFileNamePath;
    }

    public void setInnerFileNamePath(String innerFileNamePath) {
        this.innerFileNamePath = innerFileNamePath;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getPackageId() {
        return packageId;
    }

    public void setPackageId(String packageId) {
        this.packageId = packageId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getPackageMd5() {
        return packageMd5;
    }

    public void setPackageMd5(String packageMd5) {
        this.packageMd5 = packageMd5;
    }

    public String getSignMd5() {
        return signMd5;
    }

    public void setSignMd5(String signMd5) {
        this.signMd5 = signMd5;
    }

    public String getLogoPath() {
        return logoPath;
    }

    public void setLogoPath(String logoPath) {
        this.logoPath = logoPath;
    }

    public String getPackagePath() {
        return packagePath;
    }

    public void setPackagePath(String packagePath) {
        this.packagePath = packagePath;
    }

    public String getPackageSize() {
        return packageSize;
    }

    public void setPackageSize(String packageSize) {
        this.packageSize = packageSize;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getSubVersion() {
        return subVersion;
    }

    public void setSubVersion(String subVersion) {
        this.subVersion = subVersion;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public Double getDetectionScore() {
        return detectionScore;
    }

    public void setDetectionScore(Double detectionScore) {
        this.detectionScore = detectionScore;
    }

    public String getCheckAccording() {
        return checkAccording;
    }

    public void setCheckAccording(String checkAccording) {
        this.checkAccording = checkAccording;
    }

    public String getAccountOriginalId() {
        return accountOriginalId;
    }

    public void setAccountOriginalId(String accountOriginalId) {
        this.accountOriginalId = accountOriginalId;
    }

    public List<CompanyEntity> getDevelopSubjectId() {
        return developSubjectId;
    }

    public void setDevelopSubjectId(List<CompanyEntity> developSubjectId) {
        this.developSubjectId = developSubjectId;
    }

    public List<CompanyEntity> getBussinessSubjectId() {
        return bussinessSubjectId;
    }

    public void setBussinessSubjectId(List<CompanyEntity> bussinessSubjectId) {
        this.bussinessSubjectId = bussinessSubjectId;
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType;
    }

    public Long getDownloadTotal() {
        return downloadTotal;
    }

    public void setDownloadTotal(Long downloadTotal) {
        this.downloadTotal = downloadTotal;
    }

    public String getEnterWay() {
        return enterWay;
    }

    public void setEnterWay(String enterWay) {
        this.enterWay = enterWay;
    }

    public Integer getIsEvil() {
        return isEvil;
    }

    public void setIsEvil(Integer isEvil) {
        this.isEvil = isEvil;
    }

    public Integer getIsHighBug() {
        return isHighBug;
    }

    public void setIsHighBug(Integer isHighBug) {
        this.isHighBug = isHighBug;
    }

    public Integer getIsHighSensitiveAuth() {
        return isHighSensitiveAuth;
    }

    public void setIsHighSensitiveAuth(Integer isHighSensitiveAuth) {
        this.isHighSensitiveAuth = isHighSensitiveAuth;
    }

    public Integer getIsIllegal() {
        return isIllegal;
    }

    public void setIsIllegal(Integer isIllegal) {
        this.isIllegal = isIllegal;
    }

    public Integer getIsPrivacyRisk() {
        return isPrivacyRisk;
    }

    public void setIsPrivacyRisk(Integer isPrivacyRisk) {
        this.isPrivacyRisk = isPrivacyRisk;
    }

    public Integer getIsReinforce() {
        return isReinforce;
    }

    public void setIsReinforce(Integer isReinforce) {
        this.isReinforce = isReinforce;
    }

    public Integer getIsLatestVersion() {
        return isLatestVersion;
    }

    public void setIsLatestVersion(Integer isLatestVersion) {
        this.isLatestVersion = isLatestVersion;
    }

    public Integer getHighRiskCount() {
        return highRiskCount;
    }

    public void setHighRiskCount(Integer highRiskCount) {
        this.highRiskCount = highRiskCount;
    }

    public Integer getHighSensitiveAuthCount() {
        return highSensitiveAuthCount;
    }

    public void setHighSensitiveAuthCount(Integer highSensitiveAuthCount) {
        this.highSensitiveAuthCount = highSensitiveAuthCount;
    }

    public Integer getMiddleRiskCount() {
        return middleRiskCount;
    }

    public void setMiddleRiskCount(Integer middleRiskCount) {
        this.middleRiskCount = middleRiskCount;
    }

    public Integer getMiddleSensitiveAuthCount() {
        return middleSensitiveAuthCount;
    }

    public void setMiddleSensitiveAuthCount(Integer middleSensitiveAuthCount) {
        this.middleSensitiveAuthCount = middleSensitiveAuthCount;
    }

    public Integer getLowRiskCount() {
        return lowRiskCount;
    }

    public void setLowRiskCount(Integer lowRiskCount) {
        this.lowRiskCount = lowRiskCount;
    }

    public Integer getLowSensitiveAuthCount() {
        return lowSensitiveAuthCount;
    }

    public void setLowSensitiveAuthCount(Integer lowSensitiveAuthCount) {
        this.lowSensitiveAuthCount = lowSensitiveAuthCount;
    }

    public Integer getSdkCount() {
        return sdkCount;
    }

    public void setSdkCount(Integer sdkCount) {
        this.sdkCount = sdkCount;
    }

    public Integer getSdkHighCount() {
        return sdkHighCount;
    }

    public void setSdkHighCount(Integer sdkHighCount) {
        this.sdkHighCount = sdkHighCount;
    }

    public Integer getOverAbuseAuth() {
        return overAbuseAuth;
    }

    public void setOverAbuseAuth(Integer overAbuseAuth) {
        this.overAbuseAuth = overAbuseAuth;
    }

    public Integer getOverStatementAuth() {
        return overStatementAuth;
    }

    public void setOverStatementAuth(Integer overStatementAuth) {
        this.overStatementAuth = overStatementAuth;
    }

    public String getReinforceInfo() {
        return reinforceInfo;
    }

    public void setReinforceInfo(String reinforceInfo) {
        this.reinforceInfo = reinforceInfo;
    }

    public String getSdkType() {
        return sdkType;
    }

    public void setSdkType(String sdkType) {
        this.sdkType = sdkType;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    public String getApproveStatus() {
        return approveStatus;
    }

    public void setApproveStatus(String approveStatus) {
        this.approveStatus = approveStatus;
    }

    public String getEntryStatus() {
        return entryStatus;
    }

    public void setEntryStatus(String entryStatus) {
        this.entryStatus = entryStatus;
    }

    public String getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(String createUserId) {
        this.createUserId = createUserId;
    }

    public String getCreateUserLoginname() {
        return createUserLoginname;
    }

    public void setCreateUserLoginname(String createUserLoginname) {
        this.createUserLoginname = createUserLoginname;
    }

    public String getModifyUserId() {
        return modifyUserId;
    }

    public void setModifyUserId(String modifyUserId) {
        this.modifyUserId = modifyUserId;
    }

    public String getModifyUserLoginname() {
        return modifyUserLoginname;
    }

    public void setModifyUserLoginname(String modifyUserLoginname) {
        this.modifyUserLoginname = modifyUserLoginname;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getTenantName() {
        return tenantName;
    }

    public void setTenantName(String tenantName) {
        this.tenantName = tenantName;
    }

    public String getLogicDelete() {
        return logicDelete;
    }

    public void setLogicDelete(String logicDelete) {
        this.logicDelete = logicDelete;
    }

    public String getUploadFileName() {
        return uploadFileName;
    }

    public void setUploadFileName(String uploadFileName) {
        this.uploadFileName = uploadFileName;
    }

    public String getDownloadUrl() {
        return downloadUrl;
    }

    public void setDownloadUrl(String downloadUrl) {
        this.downloadUrl = downloadUrl;
    }

    public List<AreaEntity> getAreaList() {
        return areaList;
    }

    public void setAreaList(List<AreaEntity> areaList) {
        this.areaList = areaList;
    }

    public List<BugEntity> getBugList() {
        return bugList;
    }

    public void setBugList(List<BugEntity> bugList) {
        this.bugList = bugList;
    }

    public List<ChannelEntity> getChannelList() {
        return channelList;
    }

    public void setChannelList(List<ChannelEntity> channelList) {
        this.channelList = channelList;
    }

    public List<EvilEntity> getEvilList() {
        return evilList;
    }

    public void setEvilList(List<EvilEntity> evilList) {
        this.evilList = evilList;
    }

    public List<FunctionCategoryEntity> getFunctionCategoryList() {
        return functionCategoryList;
    }

    public void setFunctionCategoryList(List<FunctionCategoryEntity> functionCategoryList) {
        this.functionCategoryList = functionCategoryList;
    }

    public List<AreaEntity> getAreaInfoList() {
        return areaInfoList;
    }

    public void setAreaInfoList(List<AreaEntity> areaInfoList) {
        this.areaInfoList = areaInfoList;
    }

    public List<FunctionCategoryEntity> getFunctionInfoList() {
        return functionInfoList;
    }

    public void setFunctionInfoList(List<FunctionCategoryEntity> functionInfoList) {
        this.functionInfoList = functionInfoList;
    }

    public List<PrivacyAuthEntity> getPrivacyAuthList() {
        return privacyAuthList;
    }

    public void setPrivacyAuthList(List<PrivacyAuthEntity> privacyAuthList) {
        this.privacyAuthList = privacyAuthList;
    }

    public List<PrivacyPersonalInfoEntity> getPrivacyPersonalInfoList() {
        return privacyPersonalInfoList;
    }

    public void setPrivacyPersonalInfoList(List<PrivacyPersonalInfoEntity> privacyPersonalInfoList) {
        this.privacyPersonalInfoList = privacyPersonalInfoList;
    }

    public List<String> getPrivacyRiskType() {
        return privacyRiskType;
    }

    public void setPrivacyRiskType(List<String> privacyRiskType) {
        this.privacyRiskType = privacyRiskType;
    }

    public List<RectInfo> getRectList() {
        return rectList;
    }

    public void setRectList(List<RectInfo> rectList) {
        this.rectList = rectList;
    }

    public Integer getPrivacyRiskCount() {
        return privacyRiskCount;
    }

    public void setPrivacyRiskCount(Integer privacyRiskCount) {
        this.privacyRiskCount = privacyRiskCount;
    }

    public List<SdkEntity> getSdkList() {
        return sdkList;
    }

    public void setSdkList(List<SdkEntity> sdkList) {
        this.sdkList = sdkList;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getGenuineLogo() {
        return genuineLogo;
    }

    public void setGenuineLogo(String genuineLogo) {
        this.genuineLogo = genuineLogo;
    }

    public String getWeek() {
        return week;
    }

    public void setWeek(String week) {
        this.week = week;
    }

    public String getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(String collectTime) {
        this.collectTime = collectTime;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(String publishTime) {
        this.publishTime = publishTime;
    }

    public String getDetectTime() {
        return detectTime;
    }

    public void setDetectTime(String detectTime) {
        this.detectTime = detectTime;
    }

    public String getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(String modifyTime) {
        this.modifyTime = modifyTime;
    }

    public String getOfficialWebsite() {
        return officialWebsite;
    }

    public void setOfficialWebsite(String officialWebsite) {
        this.officialWebsite = officialWebsite;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getAuthName() {
        return authName;
    }

    public void setAuthName(String authName) {
        this.authName = authName;
    }

    public String getMinSdkVersion() {
        return minSdkVersion;
    }

    public void setMinSdkVersion(String minSdkVersion) {
        this.minSdkVersion = minSdkVersion;
    }

    public String getTargetSdkVersion() {
        return targetSdkVersion;
    }

    public void setTargetSdkVersion(String targetSdkVersion) {
        this.targetSdkVersion = targetSdkVersion;
    }

    public String getCompiledSdkVersion() {
        return compiledSdkVersion;
    }

    public void setCompiledSdkVersion(String compiledSdkVersion) {
        this.compiledSdkVersion = compiledSdkVersion;
    }

    public String getIsCharge() {
        return isCharge;
    }

    public void setIsCharge(String isCharge) {
        this.isCharge = isCharge;
    }

    public String getSystemType() {
        return systemType;
    }

    public void setSystemType(String systemType) {
        this.systemType = systemType;
    }

    public List<DetectionEntity> getDetectionList() {
        return detectionList;
    }

    public void setDetectionList(List<DetectionEntity> detectionList) {
        this.detectionList = detectionList;
    }

    public List<String> getIllegalLogoList() {
        return illegalLogoList;
    }

    public void setIllegalLogoList(List<String> illegalLogoList) {
        this.illegalLogoList = illegalLogoList;
    }

    public String getAppKeyword() {
        return appKeyword;
    }

    public void setAppKeyword(String appKeyword) {
        this.appKeyword = appKeyword;
    }

    public Integer getSafeInfiltrationUploadCount() {
        return safeInfiltrationUploadCount;
    }

    public void setSafeInfiltrationUploadCount(Integer safeInfiltrationUploadCount) {
        this.safeInfiltrationUploadCount = safeInfiltrationUploadCount;
    }

    public Integer getPrivacyInfiltrationUploadCount() {
        return privacyInfiltrationUploadCount;
    }

    public void setPrivacyInfiltrationUploadCount(Integer privacyInfiltrationUploadCount) {
        this.privacyInfiltrationUploadCount = privacyInfiltrationUploadCount;
    }

    public Integer getHighInfiltrationRiskCount() {
        return highInfiltrationRiskCount;
    }

    public void setHighInfiltrationRiskCount(Integer highInfiltrationRiskCount) {
        this.highInfiltrationRiskCount = highInfiltrationRiskCount;
    }

    public Integer getMiddleInfiltrationRiskCount() {
        return middleInfiltrationRiskCount;
    }

    public void setMiddleInfiltrationRiskCount(Integer middleInfiltrationRiskCount) {
        this.middleInfiltrationRiskCount = middleInfiltrationRiskCount;
    }

    public Integer getLowInfiltrationRiskCount() {
        return lowInfiltrationRiskCount;
    }

    public void setLowInfiltrationRiskCount(Integer lowInfiltrationRiskCount) {
        this.lowInfiltrationRiskCount = lowInfiltrationRiskCount;
    }

    public List<PrivacyInfiltrationItem> getPrivacyInfiltrationList() {
        return privacyInfiltrationList;
    }

    public void setPrivacyInfiltrationList(List<PrivacyInfiltrationItem> privacyInfiltrationList) {
        this.privacyInfiltrationList = privacyInfiltrationList;
    }

    public List<SafeInfiltrationItem> getSafeInfiltrationList() {
        return safeInfiltrationList;
    }

    public void setSafeInfiltrationList(List<SafeInfiltrationItem> safeInfiltrationList) {
        this.safeInfiltrationList = safeInfiltrationList;
    }

    public Integer getNotStandardCount() {
        return notStandardCount;
    }

    public void setNotStandardCount(Integer notStandardCount) {
        this.notStandardCount = notStandardCount;
    }

    public List<PrivacyIpAddress> getPrivacyIpAddressList() {
        return privacyIpAddressList;
    }

    public void setPrivacyIpAddressList(List<PrivacyIpAddress> privacyIpAddressList) {
        this.privacyIpAddressList = privacyIpAddressList;
    }

    public Integer getPrivacyIpAddressCount() {
        return privacyIpAddressCount;
    }

    public void setPrivacyIpAddressCount(Integer privacyIpAddressCount) {
        this.privacyIpAddressCount = privacyIpAddressCount;
    }

    public Integer getIsOffShelf() {
        return isOffShelf;
    }

    public void setIsOffShelf(Integer isOffShelf) {
        this.isOffShelf = isOffShelf;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public Integer getIsOutsideTransmission() {
        return isOutsideTransmission;
    }

    public void setIsOutsideTransmission(Integer isOutsideTransmission) {
        this.isOutsideTransmission = isOutsideTransmission;
    }

    public List<String> getManifestActivity() {
        return manifestActivity;
    }

    public void setManifestActivity(List<String> manifestActivity) {
        this.manifestActivity = manifestActivity;
    }

    public List<String> getManifestReceiver() {
        return manifestReceiver;
    }

    public void setManifestReceiver(List<String> manifestReceiver) {
        this.manifestReceiver = manifestReceiver;
    }

    public List<List<EsXmlAttribute>> getManifestProvider() {
        return manifestProvider;
    }

    public void setManifestProvider(List<List<EsXmlAttribute>> manifestProvider) {
        this.manifestProvider = manifestProvider;
    }

    public List<String> getManifestService() {
        return manifestService;
    }

    public void setManifestService(List<String> manifestService) {
        this.manifestService = manifestService;
    }

    public String getCertSubject() {
        return certSubject;
    }

    public void setCertSubject(String certSubject) {
        this.certSubject = certSubject;
    }

    public String getCertIssuer() {
        return certIssuer;
    }

    public void setCertIssuer(String certIssuer) {
        this.certIssuer = certIssuer;
    }

    public String getCertSha1() {
        return certSha1;
    }

    public void setCertSha1(String certSha1) {
        this.certSha1 = certSha1;
    }

    public String getCertSha256() {
        return certSha256;
    }

    public void setCertSha256(String certSha256) {
        this.certSha256 = certSha256;
    }

    public String getCertSerialNumber() {
        return certSerialNumber;
    }

    public void setCertSerialNumber(String certSerialNumber) {
        this.certSerialNumber = certSerialNumber;
    }

    public String getCertPublicAlgorithm() {
        return certPublicAlgorithm;
    }

    public void setCertPublicAlgorithm(String certPublicAlgorithm) {
        this.certPublicAlgorithm = certPublicAlgorithm;
    }

    public String getCertAlgorithm() {
        return certAlgorithm;
    }

    public void setCertAlgorithm(String certAlgorithm) {
        this.certAlgorithm = certAlgorithm;
    }

    public String getCertAlgorithmOid() {
        return certAlgorithmOid;
    }

    public void setCertAlgorithmOid(String certAlgorithmOid) {
        this.certAlgorithmOid = certAlgorithmOid;
    }

    public Integer getCertVersion() {
        return certVersion;
    }

    public void setCertVersion(Integer certVersion) {
        this.certVersion = certVersion;
    }

    public String getCertValidDateBegin() {
        return certValidDateBegin;
    }

    public void setCertValidDateBegin(String certValidDateBegin) {
        this.certValidDateBegin = certValidDateBegin;
    }

    public String getCertValidDateEnd() {
        return certValidDateEnd;
    }

    public void setCertValidDateEnd(String certValidDateEnd) {
        this.certValidDateEnd = certValidDateEnd;
    }

    public List<String> getManifestUsesPermission() {
        return manifestUsesPermission;
    }

    public void setManifestUsesPermission(List<String> manifestUsesPermission) {
        this.manifestUsesPermission = manifestUsesPermission;
    }

    public List<String> getPrivacyRisk164Type() {
        return privacyRisk164Type;
    }

    public void setPrivacyRisk164Type(List<String> privacyRisk164Type) {
        this.privacyRisk164Type = privacyRisk164Type;
    }

    public Integer getPrivacyRisk164Count() {
        return privacyRisk164Count;
    }

    public void setPrivacyRisk164Count(Integer privacyRisk164Count) {
        this.privacyRisk164Count = privacyRisk164Count;
    }

    public List<String> getPrivacyRisk191Type() {
        return privacyRisk191Type;
    }

    public void setPrivacyRisk191Type(List<String> privacyRisk191Type) {
        this.privacyRisk191Type = privacyRisk191Type;
    }

    public Integer getPrivacyRisk191Count() {
        return privacyRisk191Count;
    }

    public void setPrivacyRisk191Count(Integer privacyRisk191Count) {
        this.privacyRisk191Count = privacyRisk191Count;
    }

    public Integer getChannelCount() {
        return channelCount;
    }

    public void setChannelCount(Integer channelCount) {
        this.channelCount = channelCount;
    }

    public List<String> getPackageLanguage() {
        return packageLanguage;
    }

    public void setPackageLanguage(List<String> packageLanguage) {
        this.packageLanguage = packageLanguage;
    }

    public void setPrivacyDetectTime(String privacyDetectTime) {
        this.privacyDetectTime = privacyDetectTime;
    }

    public String getPrivacyDetectTime() {
        return privacyDetectTime;
    }
}

