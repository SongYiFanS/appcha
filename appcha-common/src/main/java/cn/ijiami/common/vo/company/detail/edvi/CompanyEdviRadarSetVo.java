package cn.ijiami.common.vo.company.detail.edvi;

import cn.ijiami.common.vo.company.detail.common.CompanyDetailCommonVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author moxiaoning
 * @date 2025/2/24
 * @description$ 企业数字生命指数结果集
 */
@Data
@ApiModel(value = "CompanyEdviRadarSetVo", description = "企业数字生命指数")
public class CompanyEdviRadarSetVo extends CompanyDetailCommonVo {

    @ApiModelProperty("edvi雷达图")
    private CompanyEdviRadarChartVo companyEdviRadarChartVo;

    @ApiModelProperty("edvi表格(总)")
    private List<CompanyEdviTableVo> companyEdviTableVoList;
    @ApiModelProperty("ai解读")
    private String aiInterpretation;
}
