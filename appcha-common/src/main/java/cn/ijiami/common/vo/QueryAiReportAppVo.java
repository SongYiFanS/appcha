package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName QueryAiReportAppVo
 * @Description 查询ai报告app数据返回对象
 * @Author dds
 * @Date 2025/9/10 10:12
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportAppVo", description = "生成报告的app列表")
public class QueryAiReportAppVo {

    @ApiModelProperty("app列表")
    private List<AIReportAppInfo> apps;

    @ApiModelProperty("总条数")
    private Long total;
}
