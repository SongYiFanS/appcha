package cn.ijiami.common.vo;

import com.alibaba.excel.annotation.ExcelProperty;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 企业创新力分页列表VO
 */
@Data
@ApiModel(value = "CompanyInnovateListVO", description = "企业创新力分页列表VO")
public class CompanyInnovateListVO {
	
	@ApiModelProperty("时间")
    @ExcelProperty(value = "时间")
    private String dateTime;

    @ApiModelProperty("应用名称")
    @ExcelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty("所在行业")
    @ExcelProperty(value = "所在行业")
    private String industryAnalysisResult;

    @ApiModelProperty("应用功能")
    @ExcelProperty(value = "应用功能")
    private String functionAnalysisResult;
    
    @ApiModelProperty("引用技术名称")
    @ExcelProperty(value = "引用技术名称")
    private String technologyAnalysisResult;
}
