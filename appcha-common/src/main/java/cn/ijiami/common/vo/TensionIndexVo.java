package cn.ijiami.common.vo;

import cn.ijiami.common.vo.enums.IndexType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

/*** @ClassName TensionIndexVo
 * @Description 企业张力返回值信息
 * @Author dds
 * @Date 2025/5/16 9:27
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "TensionIndexVo", description = "数字扩张能力指数")
public class TensionIndexVo {

    // 指数类型
    @ApiModelProperty("指数类型")
    private IndexType indexType;

    @ApiModelProperty("企业指数")
    private BigDecimal enterpriseIndex;

    @ApiModelProperty("行业均值")
    private BigDecimal industryAverage;

    // 行业排名
    @ApiModelProperty("行业排名")
    private BigDecimal industryRank;

    /**
     * 排名情况
     */
    @ApiModelProperty("排名情况")
    private String rankSituation;

    public BigDecimal getEnterpriseIndex() {
        if(Objects.isNull(this.enterpriseIndex)){
            return null;
        }
        return enterpriseIndex.setScale(2, BigDecimal.ROUND_UP);

    }

    public BigDecimal getIndustryAverage() {
        if(Objects.isNull(this.industryAverage)){
            return null;
        }
        return this.industryAverage.setScale(2, BigDecimal.ROUND_UP);
    }

    public BigDecimal getIndustryRank() {
        if(Objects.isNull(this.industryRank)){
            return null;
        }
        return this.industryRank.setScale(2, BigDecimal.ROUND_UP);
    }
}
