package cn.ijiami.common.vo;

import cn.ijiami.common.vo.influence.MonthAggregationData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/*** @ClassName EnterpriseExposureDto
 * @Description 企业曝光的列表数据
 * @Author dds
 * @Date 2025/6/4 10:45
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "EnterpriseExposureVo", description = "企业曝光列的请求参数")
public class EnterpriseExposureVo {
    @ApiModelProperty("月度企业曝光数据")
    private List<MonthAggregationData> monthAggregationDatas;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String modifyTime;
}
