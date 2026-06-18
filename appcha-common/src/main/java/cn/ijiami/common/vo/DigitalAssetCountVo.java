package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 数字资产统计VO
 *
 * @author hj
 * @since 2026-05-19
 */
@Data
@ApiModel(value = "DigitalAssetCountVo", description = "数字资产统计VO")
public class DigitalAssetCountVo {

    @ApiModelProperty("算法数量")
    private Long algorithmCount = 0L;

    @ApiModelProperty("大模型数量")
    private Long largeModelCount = 0L;

    @ApiModelProperty("MCP数量")
    private Long mcpCount = 0L;

    @ApiModelProperty("SDK数量")
    private Long sdkCount = 0L;

}
