package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-5-27 15:15
 */

@Data
public class CompanyCompetitivenessVo {

    @ApiModelProperty("企业指数类型  1：市场份额，2：数字资产生存力，3：用户增长速度，4：企业竞争力指数")
    private String indexType;

    @ApiModelProperty("企业指数")
    private Double index;

    @ApiModelProperty("行业均值")
    private Double avg;

    @ApiModelProperty("行业排名")
    private Double ranking;

}
