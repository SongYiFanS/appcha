package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-1-29 16:52
 */

@Data
@ApiModel(value = "AssetOverviewVo", description = "1分钟了解企业资产总览Vo")
public class AssetOverviewVo {

    @ApiModelProperty("数字资产首次发布")
    private OverviewTimeCard firstPublishData;

    @ApiModelProperty("最新发布数字资产")
    private OverviewTimeCard lastPublishData;

    @ApiModelProperty("企业数字资产总下载量")
    private OverviewNumberCard totalDownloadData;

    @ApiModelProperty("下载量最大数字资产")
    private OverviewNumberWithAppCard maxDownloadAssetData;

    @ApiModelProperty("上月下载量最大的数字资产")
    private OverviewNumberWithAppCard lastMonthMaxDownloadAssetData;

    @ApiModelProperty("上月下载量增幅最大数字资产")
    private OverviewDoubleWithAppCard lastMonthIncreaseDownloadAssetData;

    @ApiModelProperty("近期曝光率最高的资产")
    private OverviewNumberWithAppCard maxExposureAssetData;

    @ApiModelProperty("半年更新频率最高资产")
    private OverviewNumberWithAppCard maxUpdateFrequencyData;

}
