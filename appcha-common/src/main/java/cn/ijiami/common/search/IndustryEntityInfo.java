package cn.ijiami.common.search;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author zhaibo
 */
@ApiModel(value = "IndustryEntity", description = "es中行业实体类")
public class IndustryEntityInfo {

    @ApiModelProperty("一级行业")
    private String industryFirstId;

    @ApiModelProperty("一级行业名称")
    private String industryFirstName;

    @ApiModelProperty("二级行业")
    private String industrySecondId;

    @ApiModelProperty("二级行业名称")
    private String industrySecondName;

    @ApiModelProperty("三级行业")
    private String industryThirdId;

    @ApiModelProperty("三级行业名称")
    private String industryThirdName;

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("名称集合")
    private String namePath;

    public String getIndustryFirstId() {
        return industryFirstId;
    }

    public void setIndustryFirstId(String industryFirstId) {
        this.industryFirstId = industryFirstId;
    }

    public String getIndustryFirstName() {
        return industryFirstName;
    }

    public void setIndustryFirstName(String industryFirstName) {
        this.industryFirstName = industryFirstName;
    }

    public String getIndustrySecondId() {
        return industrySecondId;
    }

    public void setIndustrySecondId(String industrySecondId) {
        this.industrySecondId = industrySecondId;
    }

    public String getIndustrySecondName() {
        return industrySecondName;
    }

    public void setIndustrySecondName(String industrySecondName) {
        this.industrySecondName = industrySecondName;
    }

    public String getIndustryThirdId() {
        return industryThirdId;
    }

    public void setIndustryThirdId(String industryThirdId) {
        this.industryThirdId = industryThirdId;
    }

    public String getIndustryThirdName() {
        return industryThirdName;
    }

    public void setIndustryThirdName(String industryThirdName) {
        this.industryThirdName = industryThirdName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNamePath() {
        return namePath;
    }

    public void setNamePath(String namePath) {
        this.namePath = namePath;
    }
}
