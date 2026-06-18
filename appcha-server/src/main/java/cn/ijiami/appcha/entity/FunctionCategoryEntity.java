package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.constant.EsFieldConstant;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springframework.data.elasticsearch.annotations.Field;

/**
 * @author zhaibo
 */
@ApiModel(value = "FunctionCategoryEntity", description = "es中功能分类实体类")
public class FunctionCategoryEntity {

    @ApiModelProperty("一级分类")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_FIRST_ID)
    @Field(EsFieldConstant.FIELD_CATEGORY_FIRST_ID)
    private String categoryFirstId;

    @ApiModelProperty("一级分类名称")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_FIRST_NAME)
    @Field(EsFieldConstant.FIELD_CATEGORY_FIRST_NAME)
    private String categoryFirstName;

    @ApiModelProperty("二级分类")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_SECOND_ID)
    @Field(EsFieldConstant.FIELD_CATEGORY_SECOND_ID)
    private String categorySecondId;

    @ApiModelProperty("二级分类名称")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_SECOND_NAME)
    @Field(EsFieldConstant.FIELD_CATEGORY_SECOND_NAME)
    private String categorySecondName;

    @ApiModelProperty("三级分类")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_THIRD_ID)
    @Field(EsFieldConstant.FIELD_CATEGORY_THIRD_ID)
    private String categoryThirdId;

    @ApiModelProperty("三级分类名称")
    @JsonProperty(EsFieldConstant.FIELD_CATEGORY_THIRD_NAME)
    @Field(EsFieldConstant.FIELD_CATEGORY_THIRD_NAME)
    private String categoryThirdName;

    @ApiModelProperty("主键id")
    @JsonProperty(EsFieldConstant.FIELD_ID)
    @Field(EsFieldConstant.FIELD_ID)
    private String id;

    @ApiModelProperty("名称集合")
    @JsonProperty(EsFieldConstant.FIELD_NAME_PATH)
    @Field(EsFieldConstant.FIELD_NAME_PATH)
    private String namePath;

    @ApiModelProperty("是否人工清洗(0-否,1-是)")
    @JsonProperty(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    @Field(EsFieldConstant.FIELD_CHANNEL_CLEAN_TYPE)
    private String cleanType;


    public String getCleanType() {
        return cleanType;
    }

    public void setCleanType(String cleanType) {
        this.cleanType = cleanType;
    }

    public String getCategoryFirstId() {
        return categoryFirstId;
    }

    public void setCategoryFirstId(String categoryFirstId) {
        this.categoryFirstId = categoryFirstId;
    }

    public String getCategoryFirstName() {
        return categoryFirstName;
    }

    public void setCategoryFirstName(String categoryFirstName) {
        this.categoryFirstName = categoryFirstName;
    }

    public String getCategorySecondId() {
        return categorySecondId;
    }

    public void setCategorySecondId(String categorySecondId) {
        this.categorySecondId = categorySecondId;
    }

    public String getCategorySecondName() {
        return categorySecondName;
    }

    public void setCategorySecondName(String categorySecondName) {
        this.categorySecondName = categorySecondName;
    }

    public String getCategoryThirdId() {
        return categoryThirdId;
    }

    public void setCategoryThirdId(String categoryThirdId) {
        this.categoryThirdId = categoryThirdId;
    }

    public String getCategoryThirdName() {
        return categoryThirdName;
    }

    public void setCategoryThirdName(String categoryThirdName) {
        this.categoryThirdName = categoryThirdName;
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
