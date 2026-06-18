package cn.ijiami.appcha.data.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName CompetitiveLandscapeInfo
 * @Description TODO
 * @Author dds
 * @Date 2025/9/23 15:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CompetitiveLandscapeInfo {

    @ApiModelProperty("分类名称")
    private String classifyName;

    @ApiModelProperty("行业维度的app指标")
    private List<CompetitiveLandscape> analysisApps;

    @ApiModelProperty("行业维度竞品")
    private List<CompetitiveBaseData> competitorsTopThree;

    @ApiModelProperty("行业维度规模信息")
    private List<MarketSizeData> marketSizeDatas;
}
