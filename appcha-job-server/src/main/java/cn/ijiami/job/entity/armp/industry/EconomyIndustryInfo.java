package cn.ijiami.job.entity.armp.industry;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


/**
 * 实体类 IndustryInfo
 *
 * @author developer
 * @version 1.0
 */
@ApiModel(value = "EconomyIndustryInfo", description = "国民经济行业分类实体类")
@TableName(value = "zy_bmp_economy_industry")
public class EconomyIndustryInfo {
	/**
	 * 对象唯一标识，一般对应数据库主键字段
	 */
	@TableId(value = "id")
	private String id;
	/**
     * industryName 行业名称
     */
    @ApiModelProperty(value = "行业名称")
    private String name;
    /**
     * parentEconomyIndustryId 父行业ID
     */
    @ApiModelProperty(value = "父行业ID")
    private String parentEconomyIndustryId;
    /**
     * economyIndustryCodePath 编码路径
     */
    @ApiModelProperty(value = "编码路径")
    private String economyIndustryCodePath;
    /**
     * namePath 名称路径
     */
    @ApiModelProperty(value = "名称路径")
    private String namePath;
    /**
     * level 级别
     */
    @ApiModelProperty(value = "级别")
    private String level;
    
    @ApiModelProperty(value = "门类编号")
    private String categoryCode;
    
    @ApiModelProperty(value = "门类名称")
    private String categoryName;
    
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

    @ApiModelProperty(value = "行业说明")
    private String description;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getParentEconomyIndustryId() {
		return parentEconomyIndustryId;
	}

	public void setParentEconomyIndustryId(String parentEconomyIndustryId) {
		this.parentEconomyIndustryId = parentEconomyIndustryId;
	}

	public String getEconomyIndustryCodePath() {
		return economyIndustryCodePath;
	}

	public void setEconomyIndustryCodePath(String economyIndustryCodePath) {
		this.economyIndustryCodePath = economyIndustryCodePath;
	}

	public String getNamePath() {
		return namePath;
	}

	public void setNamePath(String namePath) {
		this.namePath = namePath;
	}

	public String getLevel() {
		return level;
	}

	public void setLevel(String level) {
		this.level = level;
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

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}


}
