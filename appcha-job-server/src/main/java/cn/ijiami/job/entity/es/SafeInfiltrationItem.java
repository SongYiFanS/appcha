package cn.ijiami.job.entity.es;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author developer
 * @version 1.0
 */
@ApiModel(value = "SafeInfiltrationItem", description = "es中安全渗透测试结果实体类")
public class SafeInfiltrationItem {

	@ApiModelProperty("返回检测结果1:存在风险")
	private InfiltrationResultReturnEntity resultReturn;

	@ApiModelProperty("风险等级")
	private String riskLevel;

	/**
	 * repairSuggest 修复建议
	 */
	@ApiModelProperty("修复建议")
	private String repairSuggest;
	
	/**
	 * result 测试结果
	 */
	@ApiModelProperty("测试结果")
	private String result;
	
	/**
	 * description 测试说明
	 */
	@ApiModelProperty("测试说明")
	private String description;
	
	/**
	 * holeName 漏洞名称
	 */
	@ApiModelProperty("漏洞名称")
	private String holeName;
	
	/**
	 * category 漏洞类型
	 */
	@ApiModelProperty("漏洞类型")
	private String category;

	/**
	 * number 序号
	 */
	@ApiModelProperty("序号")
	private Integer id;

	@ApiModelProperty("违规类型Id")
	private String categoryId;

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

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getRepairSuggest() {
		return repairSuggest;
	}
	
	public void setRepairSuggest(String repairSuggest) {
		this.repairSuggest = repairSuggest;
	}
	
	public String getResult() {
		return result;
	}
	
	public void setResult(String result) {
		this.result = result;
	}
	
	public String getDescription() {
		return description;
	}
	
	public void setDescription(String description) {
		this.description = description;
	}
	
	public String getHoleName() {
		return holeName;
	}
	
	public void setHoleName(String holeName) {
		this.holeName = holeName;
	}
	
	public String getCategory() {
		return category;
	}
	
	public void setCategory(String category) {
		this.category = category;
	}
	
}
