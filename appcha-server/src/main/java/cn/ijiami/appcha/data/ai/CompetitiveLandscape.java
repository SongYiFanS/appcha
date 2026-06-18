package cn.ijiami.appcha.data.ai;

import cn.ijiami.appcha.entity.statistics.EsAppLifeAiIndex;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/*** @ClassName CompetitiveLandscapeDto
 * @Description 竞争格局的操作数据
 * @Author dds
 * @Date 2025/8/12 17:56
 */
@Data
@ApiModel(value = "CompetitiveLandscapeIndexDto", description = "行业维度的数据")
public class CompetitiveLandscape {

    @ApiModelProperty("app指数")
    private List<CompetitiveLandscapeIndex> analysisApp;

    @ApiModelProperty("app名称")
    private String appName;

    @ApiModelProperty("应用类型")
    private String appType;

    @ApiModelProperty("行业名称")
    private String classifyName;
}
