package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName ChannelCoverRateVo
 * @Description 企业整体的渠道覆盖
 * @Author dds
 * @Date 2025/5/15 15:20
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "ChannelCoverRateVo", description = "企业维度应用覆盖")
public class ChannelCoverRateVo {
    @ApiModelProperty("应用维度覆盖率")
    private List<AppChannelCoverRateVo> appChannelCoverRates;

    @ApiModelProperty("应用覆盖总数")
    private Long total;
}
