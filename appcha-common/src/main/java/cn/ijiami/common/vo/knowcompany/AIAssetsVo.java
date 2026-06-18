package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-3-13 14:13
 */

@Data
@ApiModel(value = "AIAssetsVo", description = "AI资产专区Vo")
public class AIAssetsVo {

    @ApiModelProperty("深度合成算法数量")
    private Long algorithmNumber;

    @ApiModelProperty("生成式人工智能服务备案/登记数量")
    private Long aiServerNumber;

    @ApiModelProperty("MCP资产数量")
    private Long mcpNumber;

}
