package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liwei
 * @since 2025/02/28
 * @version 1.0
 * <p>
 *     安全风险版本分布VO
 * </p>
 */
@Data
public class VersionSafeRiskVo {
    @ApiModelProperty("安全风险个数")
    private Integer safeRiskCount;

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("版本 1:历史版本Ⅲ 2:历史版本Ⅱ 3:历史版本Ⅰ  4: 较新版本 5：次新版本 6:最新版本")
    private Integer version;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;
}
