package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author syf
 * @date 2025-5-16 17:11
 *
 */
@Data
public class CompetitivenessVo {

    @ApiModelProperty("月份")
    private Integer month;

    @ApiModelProperty("资产详情集合")
    private List<CompetitivenessDetailVo> detailVoList;

    @ApiModelProperty("行业最优")
    private Double industryMax;

    @ApiModelProperty("行业均值")
    private Double industryAvg;

}
