package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CheckAiRportCreateDto
 * @Description 校验企业是否允许生产ai报告
 * @Author dds
 * @Date 2025/9/29 15:38
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "CheckAiReportCreateDto", description = "校验企业id是否允许生成")
public class CheckAiReportCreateDto {

    @ApiModelProperty("企业id")
    private String enterpriseId;
}
