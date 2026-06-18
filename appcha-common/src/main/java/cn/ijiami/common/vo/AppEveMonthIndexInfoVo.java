package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName AppEveMonthIndexInfoVo
 * @Description 指标数据
 * @Author dds
 * @Date 2025/6/4 11:45
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AppEveMonthIndexInfoVo", description = "应用基础指标")
public class AppEveMonthIndexInfoVo {
    /**
     * 指标数据
     */
    @ApiModelProperty("指标数据")
    private BigDecimal indexData;

    /**
     * 月份
     */
    @ApiModelProperty("月份")
    private Integer month;
}
