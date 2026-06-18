package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName QueryAiReportVo
 * @Description 查询报告
 * @Author dds
 * @Date 2025/9/10 10:32
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportVo", description = "查询报告")
public class QueryAiReportVo {

    @ApiModelProperty("报告列表")
    private List<ReportInfo> reports;

    @ApiModelProperty("总条数")
    private Long total;
}
