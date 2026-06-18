package cn.ijiami.common.dto.influence;

import cn.ijiami.common.vo.influence.MonthAggregationData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName EnterpriseExposureDto
 * @Description 企业曝光的列表数据
 * @Author dds
 * @Date 2025/6/4 10:45
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "EnterpriseExposureDto", description = "企业曝光列表数据")
public class EnterpriseExposureDto {
    // 行业id
    @ApiModelProperty("行业id")
    private String industryId;

    // 企业id
    @ApiModelProperty("企业id")
    private String companyId;

    // 企业名称
    @ApiModelProperty("企业名称")
    private String companyName;
}
