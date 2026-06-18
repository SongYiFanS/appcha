package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CheckAiReportDto
 * @Description TODO
 * @Author dds
 * @Date 2025/9/10 10:17
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "CheckAiReportDto", description = "校验ai报告的数据")
public class CheckAiReportDto {

    @ApiModelProperty("企业id")
    private String enterpriseId;
}
