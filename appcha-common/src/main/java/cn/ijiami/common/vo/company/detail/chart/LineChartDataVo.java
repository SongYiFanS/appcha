package cn.ijiami.common.vo.company.detail.chart;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import cn.ijiami.common.vo.company.detail.CompanyDataVo;
import cn.ijiami.common.vo.company.detail.IndustryAverageDataVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liwei
 * @since 2025/02/28
 * @version 1.0
 *
 * <p>
 *     折线图Vo
 * </p>
 */
@Data
public class LineChartDataVo {

    @ApiModelProperty("企业数据-负面评价数据")
    @JsonProperty("company_data")
    private List<CompanyDataVo> companyData;

    @ApiModelProperty("行业均值数据-负面评价折线图")
    @JsonProperty("industry_average_data")
    private IndustryAverageDataVO industryAverageData;

    @ApiModelProperty("行业最优数据-负面评价折线图")
    @JsonProperty("industry_best_data")
    private IndustryAverageDataVO industryBestData;

    @ApiModelProperty("行业排名-负面评价折线图")
    private Double industryRanking;

    @ApiModelProperty("企业数据-安全风险数据")
    private List<VersionSafeRiskVo> companySafeRiskData;

    @ApiModelProperty("行业均值数据-安全风险评价折线图")
    private List<VersionSafeRiskVo> safeRiskAverageData;

    @ApiModelProperty("行业最优数据-安全风险评价折线图")
    private List<VersionSafeRiskVo> safeRiskBestData;

    @ApiModelProperty("行业排名-安全风险折线图")
    private Double safeRiskRanking;


    @ApiModelProperty("数据更新时间")
    private String updateTime;
}