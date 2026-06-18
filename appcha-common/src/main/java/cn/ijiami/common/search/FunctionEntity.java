package cn.ijiami.common.search;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author zhaibo
 */
@ApiModel(value = "FunctionEntity", description = "功能分类实体类")
public class FunctionEntity {

    @ApiModelProperty("一级分类")
    private String categoryFirstId;

    @ApiModelProperty("一级分类名称")
    private String categoryFirstName;

    @ApiModelProperty("二级分类")
    private String categorySecondId;

    @ApiModelProperty("二级分类名称")
    private String categorySecondName;

    @ApiModelProperty("三级分类")
    private String categoryThirdId;

    @ApiModelProperty("三级分类名称")
    private String categoryThirdName;

    @ApiModelProperty("主键id")
    private String id;

    @ApiModelProperty("名称集合")
    private String namePath;

    @ApiModelProperty("是否人工清洗(0-否,1-是)")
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
