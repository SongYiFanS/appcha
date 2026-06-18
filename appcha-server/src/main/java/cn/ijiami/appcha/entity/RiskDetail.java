package cn.ijiami.appcha.entity;


import cn.ijiami.appcha.constant.EsAppInfoConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;

/**
 * @author zhaibo
 */
@ApiModel(value = "RiskDetail", description = "es中app风险详情冗余信息实体类")
public class RiskDetail {

    @ApiModelProperty("是否存在漏洞1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_BUG)
    @Field(EsAppInfoConstant.FIELD_IS_BUG)
    private Integer isBug;

    @ApiModelProperty("是否存在高危漏洞1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_HIGH_BUG)
    @Field(EsAppInfoConstant.FIELD_IS_HIGH_BUG)
    private Integer isHighBug;

    @ApiModelProperty("高危漏洞数量")
    @JsonProperty(EsAppInfoConstant.FIELD_HIGH_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_HIGH_RISK_COUNT)
    private Integer highRiskCount;

    @ApiModelProperty("中危漏洞数量")
    @JsonProperty(EsAppInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_MIDDLE_RISK_COUNT)
    private Integer middleRiskCount;

    @ApiModelProperty("低危漏洞数量")
    @JsonProperty(EsAppInfoConstant.FIELD_LOW_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_LOW_RISK_COUNT)
    private Integer lowRiskCount;

    @ApiModelProperty("集成的sdk数量")
    @JsonProperty(EsAppInfoConstant.FIELD_SDK_COUNT)
    @Field(EsAppInfoConstant.FIELD_SDK_COUNT)
    private Integer sdkCount;

    @ApiModelProperty("集成的高位sdk数量")
    @JsonProperty(EsAppInfoConstant.FIELD_SDK_HIGH_COUNT)
    @Field(EsAppInfoConstant.FIELD_SDK_HIGH_COUNT)
    private Integer sdkHighCount;

    @ApiModelProperty("是否加固1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_REINFORCE)
    @Field(EsAppInfoConstant.FIELD_IS_REINFORCE)
    private Integer isReinforce;

    @ApiModelProperty("加固厂商")
    @JsonProperty(EsAppInfoConstant.FIELD_REINFORCE_INFO)
    @Field(EsAppInfoConstant.FIELD_REINFORCE_INFO)
    private String reinforceInfo;

    @ApiModelProperty("正版标识 0:正版应用 1:盗版应用 2:未知")
    @JsonProperty(EsAppInfoConstant.FIELD_GENUINE_LOGO)
    @Field(EsAppInfoConstant.FIELD_GENUINE_LOGO)
    private String genuineLogo;

    @ApiModelProperty("仿冒标识")
    @JsonProperty(EsAppInfoConstant.FIELD_FAKE_LOGO)
    @Field(EsAppInfoConstant.FIELD_FAKE_LOGO)
    private String fakeLogo;

    @ApiModelProperty("是否境外传输1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_OUTSIDE_TRANSMISSION)
    @Field(EsAppInfoConstant.FIELD_IS_OUTSIDE_TRANSMISSION)
    private Integer isOutsideTransmission;

    @ApiModelProperty("违规标识")
    @JsonProperty(EsAppInfoConstant.FIELD_ILLEGAL_LOGO)
    @Field(EsAppInfoConstant.FIELD_ILLEGAL_LOGO)
    private List<String> illegalLogoList;

    @ApiModelProperty("是否恶意1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_EVIL)
    @Field(EsAppInfoConstant.FIELD_IS_EVIL)
    private Integer isEvil;

    @ApiModelProperty("是否隐私风险1:是")
    @JsonProperty(EsAppInfoConstant.FIELD_IS_PRIVACY_RISK)
    @Field(EsAppInfoConstant.FIELD_IS_PRIVACY_RISK)
    private Integer isPrivacyRisk;

    @ApiModelProperty("漏洞列表")
    @JsonProperty(EsAppInfoConstant.FIELD_BUG_LIST)
    @Field(EsAppInfoConstant.FIELD_BUG_LIST)
    private List<BugEntity> bugList;

    @ApiModelProperty("恶意列表")
    @JsonProperty(EsAppInfoConstant.FIELD_EVIL_LIST)
    @Field(EsAppInfoConstant.FIELD_EVIL_LIST)
    private List<EvilEntity> evilList;

    @ApiModelProperty("个人信息违规类型集合")
    @JsonProperty(EsAppInfoConstant.FIELD_PRIVACY_RISK_TYPE)
    @Field(EsAppInfoConstant.FIELD_PRIVACY_RISK_TYPE)
    private List<String> privacyRiskType;

    @ApiModelProperty("个人信息违规数量")
    @JsonProperty(EsAppInfoConstant.FIELD_PRIVACY_RISK_COUNT)
    @Field(EsAppInfoConstant.FIELD_PRIVACY_RISK_COUNT)
    private Integer privacyRiskCount;


    @ApiModelProperty("191号文风险类型")
    @JsonProperty(EsAppInfoConstant.PRIVACY_RISK_191_TYPE)
    @Field(EsAppInfoConstant.PRIVACY_RISK_191_TYPE)
    public List<String> privacyRisk191Type;
    
    @ApiModelProperty("191号文风险类型数量")
    @JsonProperty(EsAppInfoConstant.PRIVACY_RISK_191_COUNT)
    @Field(EsAppInfoConstant.PRIVACY_RISK_191_COUNT)
    public Integer privacyRisk191Count;


    @ApiModelProperty("164号文风险类型")
    @JsonProperty(EsAppInfoConstant.PRIVACY_RISK_164_TYPE)
    @Field(EsAppInfoConstant.PRIVACY_RISK_164_TYPE)
    public List<String> privacyRisk164Type;
    
    @ApiModelProperty("164号文风险类型数量")
    @JsonProperty(EsAppInfoConstant.PRIVACY_RISK_164_COUNT)
    @Field(EsAppInfoConstant.PRIVACY_RISK_164_COUNT)
    public Integer privacyRisk164Count;
    
    @JsonProperty(EsAppInfoConstant.FIELD_PICTURE_FAKE_LOGO)
    @Field(EsAppInfoConstant.FIELD_PICTURE_FAKE_LOGO)
    private String pictureFakeLogo;
    
    @ApiModelProperty("境外传输风险")
    @Field("privacy_ip_address_list")
    @JsonProperty("privacy_ip_address_list")
    private List<PrivacyIpAddress> privacyIpAddressList;
    

    public List<String> getPrivacyRisk191Type() {
        return privacyRisk191Type;
    }

    public void setPrivacyRisk191Type(List<String> privacyRisk191Type) {
        this.privacyRisk191Type = privacyRisk191Type;
    }

    public List<String> getPrivacyRisk164Type() {
        return privacyRisk164Type;
    }

    public void setPrivacyRisk164Type(List<String> privacyRisk164Type) {
        this.privacyRisk164Type = privacyRisk164Type;
    }

    public Integer getIsBug() {
        return isBug;
    }

    public void setIsBug(Integer isBug) {
        this.isBug = isBug;
    }

    public Integer getIsHighBug() {
        return isHighBug;
    }

    public void setIsHighBug(Integer isHighBug) {
        this.isHighBug = isHighBug;
    }

    public Integer getHighRiskCount() {
        return highRiskCount;
    }

    public void setHighRiskCount(Integer highRiskCount) {
        this.highRiskCount = highRiskCount;
    }

    public Integer getMiddleRiskCount() {
        return middleRiskCount;
    }

    public void setMiddleRiskCount(Integer middleRiskCount) {
        this.middleRiskCount = middleRiskCount;
    }

    public Integer getLowRiskCount() {
        return lowRiskCount;
    }

    public void setLowRiskCount(Integer lowRiskCount) {
        this.lowRiskCount = lowRiskCount;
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

    public Integer getIsReinforce() {
        return isReinforce;
    }

    public void setIsReinforce(Integer isReinforce) {
        this.isReinforce = isReinforce;
    }

    public String getReinforceInfo() {
        return reinforceInfo;
    }

    public void setReinforceInfo(String reinforceInfo) {
        this.reinforceInfo = reinforceInfo;
    }

    public String getGenuineLogo() {
        return genuineLogo;
    }

    public void setGenuineLogo(String genuineLogo) {
        this.genuineLogo = genuineLogo;
    }

    public String getFakeLogo() {
        return fakeLogo;
    }

    public void setFakeLogo(String fakeLogo) {
        this.fakeLogo = fakeLogo;
    }

    public Integer getIsOutsideTransmission() {
        return isOutsideTransmission;
    }

    public void setIsOutsideTransmission(Integer isOutsideTransmission) {
        this.isOutsideTransmission = isOutsideTransmission;
    }

    public List<String> getIllegalLogoList() {
        return illegalLogoList;
    }

    public void setIllegalLogoList(List<String> illegalLogoList) {
        this.illegalLogoList = illegalLogoList;
    }

    public Integer getIsEvil() {
        return isEvil;
    }

    public void setIsEvil(Integer isEvil) {
        this.isEvil = isEvil;
    }

    public Integer getIsPrivacyRisk() {
        return isPrivacyRisk;
    }

    public void setIsPrivacyRisk(Integer isPrivacyRisk) {
        this.isPrivacyRisk = isPrivacyRisk;
    }

    public List<BugEntity> getBugList() {
        return bugList;
    }

    public void setBugList(List<BugEntity> bugList) {
        this.bugList = bugList;
    }

    public List<EvilEntity> getEvilList() {
        return evilList;
    }

    public void setEvilList(List<EvilEntity> evilList) {
        this.evilList = evilList;
    }

    public List<String> getPrivacyRiskType() {
        return privacyRiskType;
    }

    public void setPrivacyRiskType(List<String> privacyRiskType) {
        this.privacyRiskType = privacyRiskType;
    }

    public Integer getPrivacyRiskCount() {
        return privacyRiskCount;
    }

    public void setPrivacyRiskCount(Integer privacyRiskCount) {
        this.privacyRiskCount = privacyRiskCount;
    }

    public Integer getPrivacyRisk191Count() {
        return privacyRisk191Count;
    }

    public void setPrivacyRisk191Count(Integer privacyRisk191Count) {
        this.privacyRisk191Count = privacyRisk191Count;
    }

    public Integer getPrivacyRisk164Count() {
        return privacyRisk164Count;
    }

    public void setPrivacyRisk164Count(Integer privacyRisk164Count) {
        this.privacyRisk164Count = privacyRisk164Count;
    }

    public String getPictureFakeLogo() {
        return pictureFakeLogo;
    }

    public void setPictureFakeLogo(String pictureFakeLogo) {
        this.pictureFakeLogo = pictureFakeLogo;
    }

    public List<PrivacyIpAddress> getPrivacyIpAddressList() {
        return privacyIpAddressList;
    }

    public void setPrivacyIpAddressList(List<PrivacyIpAddress> privacyIpAddressList) {
        this.privacyIpAddressList = privacyIpAddressList;
    }
}
