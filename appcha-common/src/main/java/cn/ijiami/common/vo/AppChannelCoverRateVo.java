package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName AppChannelCoverRateVo
 * @Description 单个应用的渠道覆盖
 * @Author dds
 * @Date 2025/5/15 15:22
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AppChannelCoverRateVo", description = "应用渠道覆盖率")
public class AppChannelCoverRateVo {

    @ApiModelProperty("应用id")
    private String appId;

    // 数字资产名称
    @ApiModelProperty("数字资产名称")
    private String assetName;

    // 渠道覆盖率
    @ApiModelProperty("渠道覆盖率")
    private BigDecimal channelCoverRate;

    // 行业覆盖均值
    @ApiModelProperty("行业覆盖均值")
    private BigDecimal industryChannelCoverRate;

    // 行业排名率
    @ApiModelProperty("行业排名率")
    private BigDecimal industryChannelCoverRateRanking;

    // app类型
    @ApiModelProperty("app类型")
    private String appType;

    // 超过覆盖率
    @ApiModelProperty("排名情况")
    private String overChannelCoverRate;

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

    public BigDecimal getChannelCoverRate() {
        if (this.channelCoverRate == null) {
            return null;
        }
        return this.channelCoverRate.setScale(2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
    }

    public BigDecimal getIndustryChannelCoverRate() {
        if (this.industryChannelCoverRate == null) {
            return null;
        }
        return this.industryChannelCoverRate.setScale(2, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal(100));
    }

    public BigDecimal getIndustryChannelCoverRateRanking() {
        if (this.industryChannelCoverRateRanking == null) {
            return null;
        }
        return this.industryChannelCoverRateRanking.setScale(2, BigDecimal.ROUND_HALF_UP);
    }
}
