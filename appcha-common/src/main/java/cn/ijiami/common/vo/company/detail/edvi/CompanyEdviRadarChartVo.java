package cn.ijiami.common.vo.company.detail.edvi;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * @author moxiaoning
 * @date 2025/2/24
 * @description$ 企业数字生命指数雷达图
 */
@Data
@ApiModel(value = "CompanyEdviRadarChartVo", description = "企业数字生命指数雷达图")
public class CompanyEdviRadarChartVo {

    @ApiModelProperty("结果集合(名称+分数)")
    private Map<String, Integer> resultMap;

    @ApiModelProperty("雷达图总分")
    private Integer radarScore;

    @ApiModelProperty("雷达图结论")
    private String conclusion;
}
