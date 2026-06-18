package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsPrivaryDetectionConstant;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author zhaibo
 */
@ApiModel(value = "ESPrivaryDetectionInfo", description = "es中隐私检测结果实体类")
@Document(indexName = EsPrivaryDetectionConstant.INDEX_NAME)
public class EsPrivaryDetectionInfo extends EsBusinessObject {

    @ApiModelProperty("资产主键id")
    @Field(EsPrivaryDetectionConstant.FIELD_ASSETS_ID)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_ASSETS_ID)
    private String assetsId;

    @ApiModelProperty("文件MD5")
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_MD5)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_MD5)
    private String packageMd5;
    
    @ApiModelProperty("应用包包名")
    @Field(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("检测次数")
    @Field(EsPrivaryDetectionConstant.FIELD_DETECTION_COUNT)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DETECTION_COUNT)
    private Integer detectionCount;

    @ApiModelProperty("最后一次检测时间")
    @Field(EsPrivaryDetectionConstant.FIELD_LAST_DETECTION_TIME)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_LAST_DETECTION_TIME)
    private String lastDetectionTime;

    @ApiModelProperty("终端类型（1：android  2：iOS）")
    @Field(EsPrivaryDetectionConstant.FIELD_APP_TYPE)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_APP_TYPE)
    private Integer appType;

    @ApiModelProperty("是否删除 1是 0否")
    @Field(EsPrivaryDetectionConstant.FIELD_IS_DELETE)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_IS_DELETE)
    private Integer isDelete;

    @ApiModelProperty("创建人")
    @Field(EsPrivaryDetectionConstant.FIELD_CREATE_USER_ID)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_CREATE_USER_ID)
    private Integer createUserId;

    @ApiModelProperty("修改人")
    @Field(EsPrivaryDetectionConstant.FIELD_UPDATE_USER_ID)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_UPDATE_USER_ID)
    private Integer updateUserId;

    @ApiModelProperty("创建时间")
    @Field(EsPrivaryDetectionConstant.FIELD_CREATE_TIME)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改时间")
    @Field(EsPrivaryDetectionConstant.FIELD_UPDATE_TIME)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_UPDATE_TIME)
    private String updateTime;
    
    @ApiModelProperty("检测数据详情文件地址")
    @Field(EsPrivaryDetectionConstant.FIELD_DATA_PATH_URL)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_DATA_PATH_URL)
    private String dataPathUrl;

    @ApiModelProperty("应用行为集合")
    @Field(EsPrivaryDetectionConstant.FIELD_PRIVACY_ACTION_LIST)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PRIVACY_ACTION_LIST)
    private List<PrivacyAction> privacyActionList;

    @ApiModelProperty("网络通讯行为集合")
    @Field(EsPrivaryDetectionConstant.FIELD_PRIVACY_IP_ADDRESST_LIST)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PRIVACY_IP_ADDRESST_LIST)
    private List<PrivacyIpAddress> privacyIpAddresstList;

    @ApiModelProperty("敏感词集合")
    @Field(EsPrivaryDetectionConstant.FIELD_PRIVACY_SENSITIVE_WORD_LIST)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PRIVACY_SENSITIVE_WORD_LIST)
    private List<PrivacySensitiveWord> privacySensitiveWordList;

    @ApiModelProperty("个人信息集合")
    @Field(EsPrivaryDetectionConstant.FIELD_PRIVACY_PERSONAL_INFO_LIST)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PRIVACY_PERSONAL_INFO_LIST)
    private List<PrivacyPersonalInfo> privacyPersonalInfoList;

    @ApiModelProperty("合规风险集合")
    @Field(EsPrivaryDetectionConstant.FIELD_PRIVACY_POLICY_LIST)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_PRIVACY_POLICY_LIST)
    private List<PrivacyPolicy> privacyPolicyList;

    @ApiModelProperty("权限信息集合")
    @Field(EsPrivaryDetectionConstant.PERMISSION_DATA_INFO)
    @JsonProperty(EsPrivaryDetectionConstant.PERMISSION_DATA_INFO)
    private  List<PermissionDataInfo> permissionDataInfo;

    @ApiModelProperty("SDK信息集合")
    @Field(EsPrivaryDetectionConstant.FIELD_SDK_INFO)
    @JsonProperty(EsPrivaryDetectionConstant.FIELD_SDK_INFO)
    private  List<SdkInfo> sdkInfo;


    public String getAssetsId() {
        return assetsId;
    }

    public void setAssetsId(String assetsId) {
        this.assetsId = assetsId;
    }

    public String getPackageMd5() {
        return packageMd5;
    }

    public void setPackageMd5(String packageMd5) {
        this.packageMd5 = packageMd5;
    }

    public String getPackageName() {
		return packageName;
	}

	public void setPackageName(String packageName) {
		this.packageName = packageName;
	}

	public Integer getDetectionCount() {
        return detectionCount;
    }

    public void setDetectionCount(Integer detectionCount) {
        this.detectionCount = detectionCount;
    }

    public String getLastDetectionTime() {
        return lastDetectionTime;
    }

    public void setLastDetectionTime(String lastDetectionTime) {
        this.lastDetectionTime = lastDetectionTime;
    }

    public Integer getAppType() {
        return appType;
    }

    public void setAppType(Integer appType) {
        this.appType = appType;
    }

    public Integer getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(Integer isDelete) {
        this.isDelete = isDelete;
    }

    public Integer getCreateUserId() {
        return createUserId;
    }

    public void setCreateUserId(Integer createUserId) {
        this.createUserId = createUserId;
    }

    public Integer getUpdateUserId() {
        return updateUserId;
    }

    public void setUpdateUserId(Integer updateUserId) {
        this.updateUserId = updateUserId;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = updateTime;
    }

    public List<PrivacyAction> getPrivacyActionList() {
        return privacyActionList;
    }

    public void setPrivacyActionList(List<PrivacyAction> privacyActionList) {
        this.privacyActionList = privacyActionList;
    }

    public List<PrivacyIpAddress> getPrivacyIpAddresstList() {
        return privacyIpAddresstList;
    }

    public void setPrivacyIpAddresstList(List<PrivacyIpAddress> privacyIpAddresstList) {
        this.privacyIpAddresstList = privacyIpAddresstList;
    }

    public List<PrivacySensitiveWord> getPrivacySensitiveWordList() {
        return privacySensitiveWordList;
    }

    public void setPrivacySensitiveWordList(List<PrivacySensitiveWord> privacySensitiveWordList) {
        this.privacySensitiveWordList = privacySensitiveWordList;
    }

    public List<PrivacyPersonalInfo> getPrivacyPersonalInfoList() {
        return privacyPersonalInfoList;
    }

    public void setPrivacyPersonalInfoList(List<PrivacyPersonalInfo> privacyPersonalInfoList) {
        this.privacyPersonalInfoList = privacyPersonalInfoList;
    }

    public List<PrivacyPolicy> getPrivacyPolicyList() {
        return privacyPolicyList;
    }

    public void setPrivacyPolicyList(List<PrivacyPolicy> privacyPolicyList) {
        this.privacyPolicyList = privacyPolicyList;
    }

    public List<PermissionDataInfo> getPermissionDataInfo() {
        return permissionDataInfo;
    }

    public void setPermissionDataInfo(List<PermissionDataInfo> permissionDataInfo) {
        this.permissionDataInfo = permissionDataInfo;
    }

    public List<SdkInfo> getSdkInfo() {
        return sdkInfo;
    }

    public void setSdkInfo(List<SdkInfo> sdkInfo) {
        this.sdkInfo = sdkInfo;
    }

	public String getDataPathUrl() {
		return dataPathUrl;
	}

	public void setDataPathUrl(String dataPathUrl) {
		this.dataPathUrl = dataPathUrl;
	}
    
    
}
