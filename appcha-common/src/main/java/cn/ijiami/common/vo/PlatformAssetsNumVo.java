package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName PlatformAssetsNumVo
 * @Description 企业在每个平台的资产数量
 * @Author dds
 * @Date 2025/5/12 14:32
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "PlatformAssetsNumVo", description = "平台资产数")
public class PlatformAssetsNumVo {

    // 行业名称
    @ApiModelProperty("行业名称")
    private String industryName;

    // 安卓平台资产数
    @ApiModelProperty("安卓资产数")
    private Integer androidAssetsNum;

    // 苹果平台资产数
    @ApiModelProperty("ios资产数")
    private Integer iosAssetsNum;

    // 小程序资产数
    @ApiModelProperty("小程序资产数")
    private Integer miniAssetsNum;

    // 公众号资产数
    @ApiModelProperty("公众号资产数")
    private Integer pubAssetsNum;

    // 微博
    @ApiModelProperty("微博资产数")
    private Integer weiboAssetsNum;

    // 抖音号
    @ApiModelProperty("抖音资产数")
    private Integer douyinAssetsNum;
}
