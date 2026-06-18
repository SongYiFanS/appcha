package cn.ijiami.common.search;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 企业详情类
 * @author dzy
 */
@Data
@ApiModel(value = "CompanyDetail", description = "企业详情类")
public class CompanyDetail {

    private String id;

    @ApiModelProperty("企业名称")
    private String name;

    @ApiModelProperty("企业应用数")
    private Long appCount;

    @ApiModelProperty("相关风险数")
    private Long riskCount;

    @ApiModelProperty("企业类型(1-国有企业,2-集体所有制,3-私营企业,4-股份制企业,5-有限合伙企业,6-联营企业,7-外商投资企业,8-个人独资企业,9-港澳台,10-股份合作企业,11-机关,12-部门,13-事业单位,14-其他)")
    private String companyType;

    @ApiModelProperty("注册资本")
    private String registrationCapital;

    @ApiModelProperty("注册日期")
    private String registrationDate;

    @ApiModelProperty("统一信用代码")
    private String creditCode;

    @ApiModelProperty("工商注册号")
    private String registrationNumber;

    @ApiModelProperty("企业邮箱")
    private String mailbox;

    @ApiModelProperty("企业网址")
    private String companyUrl;

    @ApiModelProperty("企业地址")
    private String companyAddress;

    @ApiModelProperty("存续状态(1-存续,2-在业,3-吊销,4-注销,5-迁入,6-迁出,7-停业,8-清算,9-其他)")
    private String existStatus;

    @ApiModelProperty("是否有android")
    private Boolean android = false;

    @ApiModelProperty("android数量")
    private Long androidCount = 0L;

    @ApiModelProperty("是否有ios")
    private Boolean ios = false;

    @ApiModelProperty("ios数量")
    private Long iosCount = 0L;

    @ApiModelProperty("是否有小程序")
    private Boolean mini = false;

    @ApiModelProperty("mini数量")
    private Long miniCount = 0L;

    @ApiModelProperty("是否有公众号")
    private Boolean pub = false;

    @ApiModelProperty("pub数量")
    private Long pubCount = 0L;

    @ApiModelProperty("企业法人")
    private String legalPerson;

    @ApiModelProperty("企业行业")
    private IndustryEntityInfo industryEntity;

    // 超过同行排名
    @ApiModelProperty("品牌曝光-同类超过多少企业 占比")
    private BigDecimal brandExposureRank;

    @ApiModelProperty("全部类型的名称")
    private Map<String,List<String>> allTypeName;

    @ApiModelProperty("企业曾用名")
    private String companyUsedName;

    @ApiModelProperty("是否在应用查存在，true：存在 false：不存在")
    private boolean existAppcha;

    @ApiModelProperty("算法数量")
    private Long algorithmCount = 0L;

    @ApiModelProperty("大模型数量")
    private Long largeModelCount = 0L;

    @ApiModelProperty("MCP数量")
    private Long mcpCount = 0L;

    @ApiModelProperty("SDK数量")
    private Long sdkCount = 0L;

}
