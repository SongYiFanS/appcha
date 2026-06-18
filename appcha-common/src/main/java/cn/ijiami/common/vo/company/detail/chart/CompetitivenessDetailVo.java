package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-5-26 16:28
 */

@Data
public class CompetitivenessDetailVo {

    @ApiModelProperty("资产id")
    private String appId;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("值")
    private Double value;

    @ApiModelProperty("更新时间")
    private String modifyTime;

    @ApiModelProperty("二级行业")
    private String industrySecondId;

    @ApiModelProperty("二级行业名称")
    private String industrySecondName;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

}
