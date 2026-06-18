package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-1-29 17:52
 */

@Data
@ApiModel(value = "RepresentativeAppVo", description = "代表性应用实体")
public class RepresentativeAppVo {

    @ApiModelProperty("应用id")
    private String id;

    @ApiModelProperty("应用名称")
    private String name;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("应用图标")
    private String logoPath;

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("下载量")
    private Long downloadCount;

    @ApiModelProperty("是否疑系标签，true为疑系")
    private Boolean suspectedToBe;

    @ApiModelProperty(value = "数字资产排名")
    private Long numberAssetRanking;

    @ApiModelProperty(value = "数字资产趋势 0 上升 1 下降 2持平")
    private Integer numberAssetTrend;

}
