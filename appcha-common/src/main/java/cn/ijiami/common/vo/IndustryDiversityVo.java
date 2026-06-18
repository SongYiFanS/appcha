package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName IndustryDiversityVo
 * @Description 行业多样性的列表返回
 * @Author dds
 * @Date 2025/5/16 15:29
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "IndustryDiversityVo", description = "行业多样性返回数据")
public class IndustryDiversityVo {
    @ApiModelProperty("行业多样性信息")
    private List<IndustryDiversityModelVo> industryDiversityModelVos;

    @ApiModelProperty("行业多样性总数")
    private Long total;
}
