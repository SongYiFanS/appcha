package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * @author liwei
 * @version 1.0
 * @since 2025/02/24
 * <p>
 *     企业数据风险指数Vo
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ApiModel(value = "EntDigRiskRadarChartVo", description = "企业数据风险指数Vo")
public class EntDigRiskRadarChartVo {
    /**
     * 安全风险分值
     */
    @ApiModelProperty(value = "安全风险分值")
    private Integer safetyRiskScore;

    /**
     * 合规风险分值
     */
    @ApiModelProperty(value = "合规风险分值")
    private Integer complianceRiskScore;

    /**
     * 负面评价占比分值
     */
    @ApiModelProperty(value = "负面评价占比分值")
    private Integer negativeReviewScore;

    /**
     * 数字可信度分值
     */
    @ApiModelProperty(value = "数字可信度分值")
    private Integer trustworthinessScore;

    /**
     * 总分
     */
    @ApiModelProperty(value = "总分")
    private Integer totalScore;


    /**
     * 文案描述
     */
    private String description;

}