package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsSdkAggConstant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;

import java.io.Serializable;
import java.util.List;

/**
 * @author wk
 * ES SDK 聚合表
 */
@Data
@ApiModel(value = "ESSdkAgg", description = "es中聚合sdk实体类")
@Document(indexName = EsSdkAggConstant.INDEX_NAME)
public class EsSdkAgg implements Serializable {
    @ApiModelProperty("主键ID")
    @Field(EsSdkAggConstant.FIELD_ID)
    private Long id;

    @ApiModelProperty("SDK包名")
    @Field(EsSdkAggConstant.FIELD_PACKAGE_NAME)
    private String packageName;

    @ApiModelProperty("SDK名称")
    @Field(EsSdkAggConstant.FIELD_NAME)
    private String name;

    @ApiModelProperty("SDK类型，1安卓，2IOS")
    @Field(EsSdkAggConstant.FIELD_APP_TYPE)
    private String appType;

    @ApiModelProperty("1-统计类、2-第三方登录类、3-支付类、4-推送类、5-基础功能类（平台）、6-地图类、7-社交类、8-广告类、9-框架类、 " +
            "10-客服类、11-测试类、 12-安全风控类、13-crash监控类、14-人脸识别类、15-语音识别类、16-短信验证类，17-其它")
    @Field(EsSdkAggConstant.FIELD_FUNCTION_TYPE)
    private Integer functionType;

    @ApiModelProperty("运营企业集合")
    @Field(EsSdkAggConstant.FIELD_COMPANY_LIST)
    private List<CompanyEntity> companyList;



    @ApiModelProperty("最新版本")
    @Field(EsSdkAggConstant.FIELD_LAST_VERSION)
    private String lastVersion;

    @ApiModelProperty("最老旧版本")
    @Field(EsSdkAggConstant.FIELD_MIN_VERSION)
    private String minVersion;

    @ApiModelProperty("SDK描述")
    @Field(EsSdkAggConstant.FIELD_DESCRIPTION)
    private String description;

    @ApiModelProperty("是否收费，1是")
    @Field(EsSdkAggConstant.FIELD_PAY_FLAG)
    private int payFlag;

    @ApiModelProperty("创建日期")
    @Field(EsSdkAggConstant.FIELD_CREATE_TIME)
    private String createTime;

    @ApiModelProperty("修改日期")
    @Field(EsSdkAggConstant.FIELD_MODIFY_TIME)
    private String modifyTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAppType() {
        return appType;
    }

    public void setAppType(String appType) {
        this.appType = appType;
    }

    public Integer getFunctionType() {
        return functionType;
    }

    public void setFunctionType(Integer functionType) {
        this.functionType = functionType;
    }

    public List<CompanyEntity> getCompanyList() {
        return companyList;
    }

    public void setCompanyList(List<CompanyEntity> companyList) {
        this.companyList = companyList;
    }

    public String getLastVersion() {
        return lastVersion;
    }

    public void setLastVersion(String lastVersion) {
        this.lastVersion = lastVersion;
    }

    public String getMinVersion() {
        return minVersion;
    }

    public void setMinVersion(String minVersion) {
        this.minVersion = minVersion;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getPayFlag() {
        return payFlag;
    }

    public void setPayFlag(int payFlag) {
        this.payFlag = payFlag;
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
}
