package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/*** @ClassName TensionIndexsVo
 * @Description 返回张力数据的列表
 * @Author dds
 * @Date 2025/5/16 9:58
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "TensionIndexsVo", description = "企业数字扩张能力指数信息")
public class TensionIndexsVo {
    @ApiModelProperty("指数列表")
    private List<TensionIndexVo> tensionIndexVos;

    /**
     * 企业指数得分
     */
    @ApiModelProperty("企业指数得分")
    private BigDecimal tensionIndexDivide;

    // 张力的品均值
    @ApiModelProperty("扩张力均值")
    private BigDecimal tensionIndexAverage;

    // rank优于多少的
    @ApiModelProperty("rank扩张力排名")
    private BigDecimal companyRankAverage;

    @ApiModelProperty("修改时间")
    private String modifyTime;
    @ApiModelProperty("ai解读")
    private String aiInterpretation;
    public BigDecimal getTensionIndexDivide() {
        return this.tensionIndexDivide == null
                ? null
                : this.tensionIndexDivide.setScale(2, BigDecimal.ROUND_UP);
    }

    public BigDecimal getTensionIndexAverage() {
        if(Objects.isNull(this.tensionIndexAverage)){
            return null;
        }
        return this.tensionIndexAverage.setScale(2, BigDecimal.ROUND_UP);
    }

    public BigDecimal getCompanyRankAverage() {
        if(Objects.isNull(this.companyRankAverage)){
            return null;
        }
        return this.companyRankAverage.setScale(2, BigDecimal.ROUND_UP);
    }
}
