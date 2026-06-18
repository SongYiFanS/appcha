package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author dzy
 */
@ApiModel(value = "CompanyVariousIndicatorsVo", description = "企业各项指标优于同行Vo对象")
@Data
public class CompanyVariousIndicatorsVo {

    @ApiModelProperty("企业数字生命力雷达图总结")
    private String companyLifeConclusion;

    @ApiModelProperty("企业数字风险雷达图总结")
    private String companyRiskConclusion;

    @ApiModelProperty("企业数字扩张力雷达图总结")
    private String companyDigitalTensionConclusion;

    @ApiModelProperty("企业影响力雷达图总结")
    private String companyInfluenceConclusion;

    @ApiModelProperty("企业竞争力雷达图总结")
    private String companyCompetitivenessConclusion;

}
