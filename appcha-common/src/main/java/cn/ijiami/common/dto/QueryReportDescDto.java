package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName QueryReportDescDto
 * @Description 查询ai报告描述
 * @Author dds
 * @Date 2025/9/10 14:32
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryReportDescDto", description = "查询ai报告描述")
public class QueryReportDescDto {

    @ApiModelProperty("企业id")
    private String enterpriseId;
}
