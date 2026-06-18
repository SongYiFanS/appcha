package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName StartAiVo
 * @Description TODO
 * @Author dds
 * @Date 2025/11/13 10:59
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "StartAiVo", description = "生成报告的返回值")
public class StartAiVo {
    // 1 超出分数，2企业没有计算完成，3允许生成报告
    @ApiModelProperty(" 1 超出分数，2企业没有计算完成，3允许生成报告")
    private Integer status;
}
