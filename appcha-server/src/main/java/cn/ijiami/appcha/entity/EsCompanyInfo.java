package cn.ijiami.appcha.entity;

import cn.zyn.framework.es.domain.EsBusinessObject;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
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
@Data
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

    @ApiModelProperty("安卓应用数量")
    @JsonProperty("android_num")
    @Field("android_num")
    private long androidNum;

    @ApiModelProperty("ios安装应用数量")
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
    @JsonProperty("all_app_download_count")
    @Field("all_app_download_count")
    private Long allAppDownloadCount;
    @JsonProperty("app_name_list")
    @Field("app_name_list")
    private List<EsCompanyAppName> appNameList;

    @ApiModelProperty("专利信息")
    @JsonProperty("patent_info")
    private List<EsPatentInfo> patentInfos;
    
}
