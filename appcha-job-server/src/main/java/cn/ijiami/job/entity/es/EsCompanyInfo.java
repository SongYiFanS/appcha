package cn.ijiami.job.entity.es;

import cn.ijiami.job.constant.EsAppInfoConstant;
import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.util.List;
import java.util.Set;

/**
 * @ClassName EsCompany
 * @Deacription es 企业
 * @Author GoldenStar
 * @Date 2020/12/8 15:14
 * @Version 1.0
 **/
@ApiModel(value = "EsCompanyInfo", description = "es company")
@Document(indexName = "zy_masp_company_index")
public class EsCompanyInfo extends EsBusinessObject {

    @ApiModelProperty("企业名称")
    @JsonProperty("name")
    @Field("name")
    private String name;

    @ApiModelProperty("曾用名")
    @JsonProperty("used_name")
    @Field("used_name")
    private List<EsCompanyAlias> usedName;
    
    @ApiModelProperty("企业搜索关键字")
    @JsonProperty("keyword_list")
    @Field("keyword_list")
    private List<String> keywordList;

    @ApiModelProperty("企业英文名称")
    @JsonProperty("company_english_name")
    @Field("company_english_name")
    private String companyEnglishName;

    @ApiModelProperty("企业地址")
    @JsonProperty("company_address")
    @Field("company_address")
    private String companyAddress;

    @ApiModelProperty("简介")
    @JsonProperty("company_synopsis")
    @Field("company_synopsis")
    private String companySynopsis;

    @ApiModelProperty("企业法人")
    @JsonProperty("legal_person")
    @Field("legal_person")
    private String legalPerson;

    @ApiModelProperty("企业类型(1-国有企业,2-集体所有制,3-私营企业,4-股份制企业,5-有限合伙企业,6-联营企业,7-外商投资企业,8-个人独资企业,9-港澳台,10-股份合作企业,11-机关,12-部门,13-事业单位,14-其他)")
    @JsonProperty("company_type")
    @Field("company_type")
    private String companyType;

    @ApiModelProperty("企业邮箱")
    @JsonProperty("mailbox")
    @Field("mailbox")
    private String mailbox;

    @ApiModelProperty("企业电话")
    @JsonProperty("telephone")
    @Field("telephone")
    private String telephone;

    @ApiModelProperty("企业网址")
    @JsonProperty("company_url")
    @Field("company_url")
    private String companyUrl;

    @ApiModelProperty("登记机关")
    @JsonProperty("registration_organ")
    @Field("registration_organ")
    private String registrationOrgan;

    @ApiModelProperty("注册资本")
    @JsonProperty("registration_capital")
    @Field("registration_capital")
    private String registrationCapital;

    @ApiModelProperty("实缴资本")
    @JsonProperty("contributed_capital")
    @Field("contributed_capital")
    private String contributedCapital;

    @ApiModelProperty("注册日期")
    @JsonProperty("registration_date")
    @Field("registration_date")
    private String registrationDate;

    @ApiModelProperty("核准日期")
    @JsonProperty("approval_date")
    @Field("approval_date")
    private String approvalDate;

    @ApiModelProperty("统一信用代码")
    @JsonProperty("credit_code")
    @Field("credit_code")
    private String creditCode;

    @ApiModelProperty("工商注册号")
    @JsonProperty("registration_number")
    @Field("registration_number")
    private String registrationNumber;

    @ApiModelProperty("组织机构代码")
    @JsonProperty("organization_code")
    @Field("organization_code")
    private String organizationCode;

    @ApiModelProperty("纳税人识别号")
    @JsonProperty("taxpayer_identifier")
    @Field("taxpayer_identifier")
    private String taxpayerIdentifier;

    @ApiModelProperty("纳税人资质")
    @JsonProperty("taxpayer_certification")
    @Field("taxpayer_certification")
    private String taxpayerCertification;

    @ApiModelProperty("营业期限")
    @JsonProperty("business_term")
    @Field("business_term")
    private String businessTerm;

    @ApiModelProperty("经营范围")
    @JsonProperty("business_scope")
    @Field("business_scope")
    private String businessScope;

    @ApiModelProperty("经营状态")
    @JsonProperty("business_status")
    @Field("business_status")
    private String businessStatus;

    @ApiModelProperty("存续状态(1-存续,2-在业,3-吊销,4-注销,5-迁入,6-迁出,7-停业,8-清算,9-其他)")
    @JsonProperty("exist_status")
    @Field("exist_status")
    private String existStatus;

    @ApiModelProperty("来源(1-寻程,2-天眼查,3-官网,4-工商局,5-卫计委,6-百度企业信用)")
    @JsonProperty("source_type")
    @Field("source_type")
    private String sourceType;

    @ApiModelProperty("区域信息")
    @JsonProperty("area_list_info")
    @Field("area_list_info")
    private List<AreaEntity> areaListInfo;
    
    @ApiModelProperty("新行业")
    @JsonProperty("economy_industry_info")
    @Field("economy_industry_info")
    private EconomyIndustryEntity economyIndustryInfo;

    @ApiModelProperty("分类标签1")
    @JsonProperty("classify_tag1")
    @Field("classify_tag1")
    private String classifyTag1;

    @ApiModelProperty("分类标签2")
    @JsonProperty("classify_tag2")
    @Field("classify_tag2")
    private String classifyTag2;

    @ApiModelProperty("创建时间")
    @JsonProperty("create_time")
    @Field("create_time")
    private String createTime;

    @ApiModelProperty("最后修改时间")
    @JsonProperty("modify_time")
    @Field("modify_time")
    private String modifyTime;

    @ApiModelProperty("创建人主键ID")
    @JsonProperty("create_user_id")
    @Field("create_user_id")
    private String createUserId;

    @ApiModelProperty("创建人登录帐号名称")
    @JsonProperty("create_user_loginname")
    @Field("create_user_loginname")
    private String createUserLoginname;

    @ApiModelProperty("最后修改人主键ID")
    @JsonProperty("modify_user_id")
    @Field("modify_user_id")
    private String modifyUserId;

    @ApiModelProperty("最后修改人登录帐号名称")
    @JsonProperty("modify_user_loginname")
    @Field("modify_user_loginname")
    private String modifyUserLoginname;

    @ApiModelProperty("租户Id")
    @JsonProperty("tenant_id")
    @Field("tenant_id")
    private String tenantId;

    @ApiModelProperty("租户名称")
    @JsonProperty("tenant_name")
    @Field("tenant_name")
    private String tenantName;

    @ApiModelProperty("逻辑删除(0-正常 1-逻辑删除)")
    @JsonProperty("logic_delete")
    @Field("logic_delete")
    private String logicDelete;

    @ApiModelProperty("备注")
    @JsonProperty("description")
    @Field("description")
    private String description;

    @ApiModelProperty("办公区域信息")
    @JsonProperty("business_area_info")
    @Field("business_area_info")
    private List<AreaEntity> businessAreaInfos;

    @ApiModelProperty("办公地址")
    @JsonProperty("business_address")
    @Field("business_address")
    private String businessAddress;
    
    @ApiModelProperty("企业隐私政策联系方式")
    @JsonProperty("privacy_contact_list")
    @Field("privacy_contact_list")
    private List<EsCompanyPrivacyContact> privacyContactList;

    @JsonProperty("android_num")
    @Field("android_num")
    private long androidNum;
    @JsonProperty("ios_num")
    @Field("ios_num")
    private long iosNum;
    @JsonProperty("sign_num")
    @Field("sign_num")
    private long signNum;
    @JsonProperty("wechat_num")
    @Field("wechat_num")
    private long wechatNum;
    @JsonProperty("applet_num")
    @Field("applet_num")
    private long appletNum;
    @JsonProperty("sdk_num")
    @Field("sdk_num")
    private long sdkNum;
    @JsonProperty("sign_info")
    @Field("sign_info")
    private Set signInfo;
    @JsonProperty("privacy_phone_num")
    @Field("privacy_phone_num")
    private String privacyPhoneNum;
    @JsonProperty("privacy_mailbox")
    @Field("privacy_mailbox")
    private String privacyMailbox;

    public List<AreaEntity> getBusinessAreaInfos() {
        return businessAreaInfos;
    }

    public void setBusinessAreaInfos(List<AreaEntity> businessAreaInfos) {
        this.businessAreaInfos = businessAreaInfos;
    }

    public String getBusinessAddress() {
        return businessAddress;
    }

    public void setBusinessAddress(String businessAddress) {
        this.businessAddress = businessAddress;
    }

    public long getAndroidNum() {
        return androidNum;
    }

    public void setAndroidNum(long androidNum) {
        this.androidNum = androidNum;
    }

    public long getIosNum() {
        return iosNum;
    }

    public void setIosNum(long iosNum) {
        this.iosNum = iosNum;
    }

    public long getWechatNum() {
        return wechatNum;
    }

    public void setWechatNum(long wechatNum) {
        this.wechatNum = wechatNum;
    }

    public long getAppletNum() {
        return appletNum;
    }

    public void setAppletNum(long appletNum) {
        this.appletNum = appletNum;
    }

    public long getSdkNum() {
        return sdkNum;
    }

    public void setSdkNum(long sdkNum) {
        this.sdkNum = sdkNum;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<EsCompanyAlias> getUsedName() {
        return usedName;
    }

    public void setUsedName(List<EsCompanyAlias> usedName) {
        this.usedName = usedName;
    }

    public List<String> getKeywordList() {
		return keywordList;
	}

	public void setKeywordList(List<String> keywordList) {
		this.keywordList = keywordList;
	}

	public String getCompanyEnglishName() {
        return companyEnglishName;
    }

    public void setCompanyEnglishName(String companyEnglishName) {
        this.companyEnglishName = companyEnglishName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyAddress(String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public String getCompanySynopsis() {
        return companySynopsis;
    }

    public void setCompanySynopsis(String companySynopsis) {
        this.companySynopsis = companySynopsis;
    }

    public String getLegalPerson() {
        return legalPerson;
    }

    public void setLegalPerson(String legalPerson) {
        this.legalPerson = legalPerson;
    }

    public String getCompanyType() {
        return companyType;
    }

    public void setCompanyType(String companyType) {
        this.companyType = companyType;
    }

    public String getMailbox() {
        return mailbox;
    }

    public void setMailbox(String mailbox) {
        this.mailbox = mailbox;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getCompanyUrl() {
        return companyUrl;
    }

    public void setCompanyUrl(String companyUrl) {
        this.companyUrl = companyUrl;
    }

    public String getRegistrationOrgan() {
        return registrationOrgan;
    }

    public void setRegistrationOrgan(String registrationOrgan) {
        this.registrationOrgan = registrationOrgan;
    }

    public String getRegistrationCapital() {
        return registrationCapital;
    }

    public void setRegistrationCapital(String registrationCapital) {
        this.registrationCapital = registrationCapital;
    }

    public String getContributedCapital() {
        return contributedCapital;
    }

    public void setContributedCapital(String contributedCapital) {
        this.contributedCapital = contributedCapital;
    }

    public String getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(String registrationDate) {
        this.registrationDate = registrationDate;
    }

    public String getApprovalDate() {
        return approvalDate;
    }

    public void setApprovalDate(String approvalDate) {
        this.approvalDate = approvalDate;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public void setOrganizationCode(String organizationCode) {
        this.organizationCode = organizationCode;
    }

    public String getTaxpayerIdentifier() {
        return taxpayerIdentifier;
    }

    public void setTaxpayerIdentifier(String taxpayerIdentifier) {
        this.taxpayerIdentifier = taxpayerIdentifier;
    }

    public String getTaxpayerCertification() {
        return taxpayerCertification;
    }

    public void setTaxpayerCertification(String taxpayerCertification) {
        this.taxpayerCertification = taxpayerCertification;
    }

    public String getBusinessTerm() {
        return businessTerm;
    }

    public void setBusinessTerm(String businessTerm) {
        this.businessTerm = businessTerm;
    }

    public String getBusinessScope() {
        return businessScope;
    }

    public void setBusinessScope(String businessScope) {
        this.businessScope = businessScope;
    }

    public String getBusinessStatus() {
        return businessStatus;
    }

    public void setBusinessStatus(String businessStatus) {
        this.businessStatus = businessStatus;
    }

    public String getExistStatus() {
        return existStatus;
    }

    public void setExistStatus(String existStatus) {
        this.existStatus = existStatus;
    }

    public String getSourceType() {
        return sourceType;
    }

    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    public List<AreaEntity> getAreaListInfo() {
        return areaListInfo;
    }

    public void setAreaListInfo(List<AreaEntity> areaListInfo) {
        this.areaListInfo = areaListInfo;
    }

    public EconomyIndustryEntity getEconomyIndustryInfo() {
		return economyIndustryInfo;
	}

	public void setEconomyIndustryInfo(EconomyIndustryEntity economyIndustryInfo) {
		this.economyIndustryInfo = economyIndustryInfo;
	}

	public String getClassifyTag1() {
        return classifyTag1;
    }

    public void setClassifyTag1(String classifyTag1) {
        this.classifyTag1 = classifyTag1;
    }

    public String getClassifyTag2() {
        return classifyTag2;
    }

    public void setClassifyTag2(String classifyTag2) {
        this.classifyTag2 = classifyTag2;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getModifyTime() {
        return modifyTime;
    }

    public void setModifyTime(String modifyTime) {
        this.modifyTime = modifyTime;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getSignNum() {
        return signNum;
    }

    public void setSignNum(long signNum) {
        this.signNum = signNum;
    }

    public Set getSignInfo() {
        return signInfo;
    }

    public void setSignInfo(Set signInfo) {
        this.signInfo = signInfo;
    }

	public List<EsCompanyPrivacyContact> getPrivacyContactList() {
		return privacyContactList;
	}

	public void setPrivacyContactList(List<EsCompanyPrivacyContact> privacyContactList) {
		this.privacyContactList = privacyContactList;
	}

	public String getPrivacyPhoneNum() {
		return privacyPhoneNum;
	}

	public void setPrivacyPhoneNum(String privacyPhoneNum) {
		this.privacyPhoneNum = privacyPhoneNum;
	}

	public String getPrivacyMailbox() {
		return privacyMailbox;
	}

	public void setPrivacyMailbox(String privacyMailbox) {
		this.privacyMailbox = privacyMailbox;
	}
    
}
