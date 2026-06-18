package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*** @ClassName QueryReportDescVo
 * @Description 查询ai报告描述的返回累
 * @Author dds
 * @Date 2025/9/10 14:33
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportVo", description = "查询报告")
public class QueryReportDescVo {

    @ApiModelProperty("报告描述")
    private String reportDesc;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;
}
