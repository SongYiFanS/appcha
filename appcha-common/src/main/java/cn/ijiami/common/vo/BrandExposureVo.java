package cn.ijiami.common.vo;

import cn.ijiami.common.vo.influence.MonthAggregationData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName BrandExposureVo
 * @Description 品牌曝光列表数据
 * @Author dds
 * @Date 2025/6/4 11:40
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AppEveMonthIndexInfoVo", description = "应用基础指标")
public class BrandExposureVo {
    @ApiModelProperty("月度行业均值数据")
    private List<MonthAggregationData> monthAggregationDatas;
    // 行业app列表数据
    @ApiModelProperty("app列表数据")
    List<MonthlyAppDataVo> appEveMonthIndexInfo;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String modifyTime;
}
