package cn.ijiami.common.vo.company.detail.chart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liwei
 * @since 2025/02/27
 * @version 1.0
 * <p>
 *
 * </p>
 */
@Data
public class IndustryCategoryVo {
    /**
     * 一级行业分类ID
     */
    @ApiModelProperty("一级分类id")
    private String id;
    /**
     * 一级行业分类名称
     */
    @ApiModelProperty("一级行业分类名称")
    private String name;
}
