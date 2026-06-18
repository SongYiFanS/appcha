package cn.ijiami.common.vo.influence;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/*** @ClassName InfluenceInfoVo
 * @Description 行业指数详情信息
 * @Author dds
 * @Date 2025/6/3 9:32
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "InfluenceVo", description = "企业指数指标信息")
public class InfluenceInfoVo {

    @ApiModelProperty("指数列表")
    private List<InfluenceVo> influenceVos;

    // 指数得分
    @ApiModelProperty("指数得分")
    private BigDecimal influenceIndexDivide;

    // 优于 行业
    @ApiModelProperty("优于行业比")
    private BigDecimal influenceIndexAverage;

    // 更新时间
    @ApiModelProperty("更新时间")
    private String modifyTime;

    @ApiModelProperty("ai解读")
    private String aiInterpretation;

    public BigDecimal getInfluenceIndexDivide() {
        return this.influenceIndexDivide == null
                ? null
                : this.influenceIndexDivide.setScale(2, BigDecimal.ROUND_UP);
    }

    public BigDecimal getInfluenceIndexAverage() {
        if(Objects.isNull(this.influenceIndexAverage)){
            return null;
        }
        return this.influenceIndexAverage.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
