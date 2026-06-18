package cn.ijiami.common.vo.influence;

import cn.ijiami.common.vo.enums.InfluenceType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName influenceVo
 * @Description 企业影响力指数查询出参类
 * @Author dds
 * @Date 2025/6/3 9:27
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "InfluenceVo", description = "企业指数指标信息")
public class InfluenceVo {
    /**
     * 指数类型
     */
    @ApiModelProperty("指数类型")
    private InfluenceType influenceType;

    // 企业指数
    @ApiModelProperty("企业指数")
    private Object influenceIndex;

    // 行业均值
    @ApiModelProperty("行业均值")
    private BigDecimal industryAverage;

    // 行业排名
    @ApiModelProperty("行业排名")
    private BigDecimal industryRanking;


    public BigDecimal getIndustryAverage() {
        if (this.industryAverage == null) {
            return null;
        }
        return this.industryAverage.setScale(4, BigDecimal.ROUND_HALF_UP);
    }

    public BigDecimal getIndustryRanking() {
        if (this.industryRanking != null) {
            return this.industryRanking.setScale(4, BigDecimal.ROUND_HALF_UP);
        }
        return null;
    }
}
