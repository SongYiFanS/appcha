package cn.ijiami.common.vo.company.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-9-18 16:20
 */

@Data
public class CompanySurvivalRatePieChartAppDataVo {

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("是否在架")
    private String isOffShelf;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

}
