package cn.ijiami.appcha.data.ai;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CompetitveBaseData
 * @Description TODO
 * @Author dds
 * @Date 2025/8/14 18:31
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompetitiveBaseData {

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("新行业")
    private String classifyName;

    //下载量
    @ApiModelProperty("用户规模")
    private String userScale;

    @ApiModelProperty("市场竞争力")
    private String competitiveness;

    @ApiModelProperty("数字资产影响力")
    private String popularity;

    @ApiModelProperty("用户口碑")
    private String appKouwei;

    // 用户增长速度
    @ApiModelProperty("用户增长速度")
    private String userGrowthSpeed;

    @ApiModelProperty("市场份额")
    private String marketShare;
}
