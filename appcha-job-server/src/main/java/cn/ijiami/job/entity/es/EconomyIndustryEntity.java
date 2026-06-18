package cn.ijiami.job.entity.es;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModelProperty;
import cn.ijiami.job.constant.EsFieldConstant;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhangheng
 */
public class EconomyIndustryEntity {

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

    @ApiModelProperty("id")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("名称集合")
    @JsonProperty(EsFieldConstant.FIELD_NAME_PATH)
    @Field(EsFieldConstant.FIELD_NAME_PATH)
    private String namePath;
    
    @ApiModelProperty(value = "门类编号")
    @JsonProperty("category_code")
    @Field("category_code")
    private String categoryCode;
    
    @ApiModelProperty(value = "门类名称")
    @JsonProperty("category_name")
    @Field("category_name")
    private String categoryName;
    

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

	public String getCategoryCode() {
		return categoryCode;
	}

	public void setCategoryCode(String categoryCode) {
		this.categoryCode = categoryCode;
	}

	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}

    
}
