package cn.ijiami.common.vo.company.detail;

import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.company.detail.common.CompanyDetailCommonVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 存活率饼状图输出Vo对象
 *
 * @author moxiaoning
 * @date 2025/2/25
 */
@Data
@ApiModel(value = "CompanySurvivalRatePieChartVo", description = "半年更新频率折线图 Vo对象")
public class CompanySurvivalRatePieChartVo extends CompanyDetailCommonVo {

    @ApiModelProperty("edvi存活率饼状图数据")
    //private Map<String, String> appData;
    List<CompanySurvivalRatePieChartAppDataVo> appData;

    @ApiModelProperty("在架比例")
    private Double onLineRate;

    @ApiModelProperty("下架比例")
    private Double offLineRate;

    @ApiModelProperty("实际排名数据")
    private Double rankValue;

    @ApiModelProperty("排名情况")
    private RankLevelEnum rankLevel;

    @ApiModelProperty("edvi半年更新频率结论")
    private String industryRank;
}
