package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-5-18 11:15
 *
 * app市场份额图表
 */
@Data
public class MarketShareChartVo {

    @ApiModelProperty("月份")
    private Integer month;

    @ApiModelProperty("app市场份额")
    private Double eveMonthMarketShare;

    @ApiModelProperty("行业最优")
    private Double industryMax;

    @ApiModelProperty("行业均值")
    private Double industryAvg;

    @ApiModelProperty("最大app用户增长速度名称")
    private String maxAppName;

}
