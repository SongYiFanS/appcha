package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-3-13 17:59
 */
@Data
@ApiModel(value = "AssetRiskVo", description = "资产风险Vo")
public class AssetRiskVo {

    @ApiModelProperty("被仿冒风险数量")
    private Long digitalAssetCounterfeitRiskNumber;

    @ApiModelProperty("被盗版风险数量")
    private Long digitalAssetPiracyRiskNumber;

    @ApiModelProperty("被通报数量")
    private Long digitalAssetReportedNumber;

    @ApiModelProperty("合规风险数量")
    private Long personalInfoComplianceRiskNumber;

}
