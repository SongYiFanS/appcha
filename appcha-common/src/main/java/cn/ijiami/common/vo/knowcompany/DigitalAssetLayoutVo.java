package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-2-4 11:04
 */

@Data
@ApiModel(value = "DigitalAssetLayoutVo", description = "数字资产布局Vo")
public class DigitalAssetLayoutVo {

    @ApiModelProperty("行业id")
    private String industryId;

    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("资产数量")
    private Long assetsNumber;

    @ApiModelProperty("代表应用id")
    private String appId;

    @ApiModelProperty("代表应用名称")
    private String appName;

    @ApiModelProperty("代表应用类型")
    private String appType;

    @ApiModelProperty("首次发布时间")
    private String firstPublishTime;

}
