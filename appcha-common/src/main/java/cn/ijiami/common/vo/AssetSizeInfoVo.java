package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Objects;

/*** @ClassName AssetSizeInfoVo
 * @Description 月份资产规模信息
 * @Version 1.0
 * @Author dds
 * @Date 2025/5/13 10:37
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AssetSizeInfoVo", description = "企业月份维度的资产信息")
public class AssetSizeInfoVo {

    // 月份
    @ApiModelProperty("月份")
    private Integer month;

    // 行业名称
    @ApiModelProperty("行业名称")
    private String industryName;

    @ApiModelProperty("应用类型 1-Android 2- iOS 3-公众号 4-小程序")
    private String appType;

    // 规模
    @ApiModelProperty("企业资产数")
    private Integer assetSize;

    // 规模均值
    @ApiModelProperty("行业资产均值")
    private BigDecimal avgAssetSize;

    public BigDecimal getAvgAssetSize() {
        if(Objects.isNull(this.avgAssetSize)){
            return null;
        }
        return this.avgAssetSize.setScale(2, BigDecimal.ROUND_UP);
    }
}
