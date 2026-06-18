package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName AssetSizeListDto
 * @Description 查询企业数字资产的列表
 * @Author dds
 * @Date 2025/5/13 10:33
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "AssetSizeListDto", description = "资产规模")
public class AssetSizeListDto {
    // 公司id
    @ApiModelProperty("企业id")
    private String companyId;

    // 公司id
    @ApiModelProperty("企业名称")
    private String companyName;

    // 行业
    @ApiModelProperty("行业id")
    private String industryId;

    // 应用类型
    @ApiModelProperty("应用类型")
    private String appType;


}
