package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName AssetSizeListVo
 * @Description 规模资产数据的列表
 * @Version 1.0
 * @Author dds
 * @Date 2025/5/13 10:36
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AssetSizeInfoVo", description = "企业月份维度的资产信息")
public class AssetSizeListVo {
    @ApiModelProperty("资产列表")
    private List<AssetSizeInfoVo> assetSizeInfoVos;
}
