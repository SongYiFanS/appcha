package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 企业创新力图标VO
 */
@Data
@ApiModel(value = "CompanyInnovateChartVO", description = "企业创新力图标VO")
public class CompanyInnovateChartVO {
	
    @ApiModelProperty("数量")
    private Long countNum;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("占比")
    private Double ratio;

	public CompanyInnovateChartVO(Long countNum, String name, Double ratio) {
		super();
		this.countNum = countNum;
		this.name = name;
		this.ratio = ratio;
	}

    
}
