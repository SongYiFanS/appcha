package cn.ijiami.common.dto;

import cn.ijiami.common.enums.AppsSortType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName QueryAiRportAppDto
 * @Description 查询ai报告应用dto
 * @Author dds
 * @Date 2025/9/10 9:41
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportAppDto", description = "查询ap报告的app数据")
public class QueryAiReportAppDto {

    @ApiModelProperty("企业id")
    private String companyId;

    @ApiModelProperty("排序方式")
    private AppsSortType sortType;

    @ApiModelProperty("行业名称")
    private String industryId;

    @ApiModelProperty("app名称")
    private String appName;

    @ApiModelProperty("app类型")
    private String appType;

    @ApiModelProperty("页数")
    private Integer page;

    @ApiModelProperty("每页数量")
    private Integer size;
}
