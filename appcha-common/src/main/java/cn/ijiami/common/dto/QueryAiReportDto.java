package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName QueryAiReportDto
 * @Description 查询ap报告的app数据
 * @Author dds
 * @Date 2025/9/10 10:27
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportAppDto", description = "查询ap报告的app数据")
public class QueryAiReportDto {
    @ApiModelProperty("页数")
    private Integer page;

    @ApiModelProperty("每页数量")
    private Integer size;
}
