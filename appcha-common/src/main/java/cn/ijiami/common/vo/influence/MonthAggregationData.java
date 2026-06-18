package cn.ijiami.common.vo.influence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName MonthAggregationData
 * @Description 月份维度的聚合数据
 * @Author dds
 * @Date 2025/6/4 10:07
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "MonthAggregationData", description = "月度维度的数据")
public class MonthAggregationData {
    @ApiModelProperty("月份")
    private Integer month;

    // 最大值
    @ApiModelProperty("最大值")
    private BigDecimal max;

    // 平均值
    @ApiModelProperty("平均值")
    private BigDecimal avg;

    @ApiModelProperty("企业基础值")
    private BigDecimal baseValue;

    public BigDecimal getMax() {
        if (this.max == null) {
            return null;
        }
        return this.max.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public BigDecimal getAvg() {
        if (this.avg == null) {
            return null;
        }
        return this.avg.setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    public BigDecimal getBaseValue() {
        if (this.baseValue == null) {
            return null;
        }
        return this.baseValue.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
