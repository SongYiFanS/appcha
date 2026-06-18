package cn.ijiami.appcha.data.ai;

import cn.ijiami.common.enums.AiIndex;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/*** @ClassName CompetitiveLandscapeIndexDto
 * @Description ai指数数据
 * @Author dds
 * @Date 2025/8/12 18:02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "CompetitiveLandscapeIndexDto", description = "应用维度的ai基础数据")
public class CompetitiveLandscapeIndex {

    @ApiModelProperty("指标名称")
    private String indexName;

    @ApiModelProperty("指数数量")
    private String indexNum;

    @ApiModelProperty("指数均值")
    private String industryAvg;

    @ApiModelProperty("指数排名")
    private String industryRank;
}
