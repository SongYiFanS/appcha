package cn.ijiami.common.dto;

import cn.ijiami.common.search.OrderItem;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName IndustryDiversityDto
 * @Description 行业多样性查询
 * @Author dds
 * @Date 2025/5/16 15:19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "IndustryDiversityDto", description = "行业多样性")
public class IndustryDiversityDto {
    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("系统类型-安卓 ios")
    private String appType;

    @ApiModelProperty("页数")
    private Integer page;

    @ApiModelProperty("大小")
    private Integer size;

    @ApiModelProperty("排序字段集合")
    private List<OrderItem> orderItemList;
}
