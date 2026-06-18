package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "IndustryEntity", description = "es中行业实体类")
public class IndustryEntity {

    @ApiModelProperty("一级行业")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_FIRST_ID)
    @Field(EsFieldConstant.FIELD_INDUSTRY_FIRST_ID)
    private String industryFirstId;

    @ApiModelProperty("一级行业名称")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_FIRST_NAME)
    @Field(EsFieldConstant.FIELD_INDUSTRY_FIRST_NAME)
    private String industryFirstName;

    @ApiModelProperty("二级行业")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_SECOND_ID)
    @Field(EsFieldConstant.FIELD_INDUSTRY_SECOND_ID)
    private String industrySecondId;

    @ApiModelProperty("二级行业名称")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_SECOND_NAME)
    @Field(EsFieldConstant.FIELD_INDUSTRY_SECOND_NAME)
    private String industrySecondName;

    @ApiModelProperty("三级行业")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_THIRD_ID)
    @Field(EsFieldConstant.FIELD_INDUSTRY_THIRD_ID)
    private String industryThirdId;

    @ApiModelProperty("三级行业名称")
    @JsonProperty(EsFieldConstant.FIELD_INDUSTRY_THIRD_NAME)
    @Field(EsFieldConstant.FIELD_INDUSTRY_THIRD_NAME)
    private String industryThirdName;

    @ApiModelProperty("主键id")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("名称集合")
    @JsonProperty(EsFieldConstant.FIELD_NAME_PATH)
    @Field(EsFieldConstant.FIELD_NAME_PATH)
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
