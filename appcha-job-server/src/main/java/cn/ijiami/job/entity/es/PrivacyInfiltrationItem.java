package cn.ijiami.job.entity.es;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @description:
 * @Author: psx
 * @Date: 2021/2/2
 */
@ApiModel(value = "PrivacyInfiltrationItem", description = "es中个人隐私渗透风险列表实体类")
public class PrivacyInfiltrationItem {

    @ApiModelProperty("违规类型Id")
    private String categoryId;

    @ApiModelProperty("违规类型Id")
    private String subCategoryId;

    /**
     * subCategory 评估子类
     */

    @ApiModelProperty("违规类型名称")
    private String subCategory;

    /**
     * category 不达标类别
     */
    @ApiModelProperty("不达标类别")
    private String category;


    @ApiModelProperty("是否违规")
    private String result;

    @ApiModelProperty("返回检测结果")
    private InfiltrationResultReturnEntity resultReturn;

    @ApiModelProperty("风险等级")
    private String riskLevel;

    @ApiModelProperty("序号")
    private Integer id;

    @ApiModelProperty("评估项")
    private String evaluateItem;

    @ApiModelProperty("评估标准")
    private String evaluateStandard;

    @ApiModelProperty("测试要点")
    private String testPoint;

    @ApiModelProperty("测试方法")
    private String testMethod;

    @ApiModelProperty("建议")
    private String suggest;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getEvaluateItem() {
        return evaluateItem;
    }

    public void setEvaluateItem(String evaluateItem) {
        this.evaluateItem = evaluateItem;
    }

    public String getEvaluateStandard() {
        return evaluateStandard;
    }

    public void setEvaluateStandard(String evaluateStandard) {
        this.evaluateStandard = evaluateStandard;
    }

    public String getTestPoint() {
        return testPoint;
    }

    public void setTestPoint(String testPoint) {
        this.testPoint = testPoint;
    }

    public String getTestMethod() {
        return testMethod;
    }

    public void setTestMethod(String testMethod) {
        this.testMethod = testMethod;
    }

    public String getSuggest() {
        return suggest;
    }

    public void setSuggest(String suggest) {
        this.suggest = suggest;
    }

    public InfiltrationResultReturnEntity getResultReturn() {
        return resultReturn;
    }

    public void setResultReturn(InfiltrationResultReturnEntity resultReturn) {
        this.resultReturn = resultReturn;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getSubCategoryId() {
        return subCategoryId;
    }

    public void setSubCategoryId(String subCategoryId) {
        this.subCategoryId = subCategoryId;
    }

    public String getSubCategory() {
        return subCategory;
    }

    public void setSubCategory(String subCategory) {
        this.subCategory = subCategory;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getResult() {
        return result;
    }

    public void setResult(String result) {
        this.result = result;
    }
}
