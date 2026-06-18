package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-1-29 17:47
 */

@Data
public class OverviewDoubleWithAppCard {

    @ApiModelProperty("数值")
    private Double value;

    @ApiModelProperty("单位：%")
    private String unit;

    @ApiModelProperty("应用信息")
    private RepresentativeAppVo appInfo;

}
