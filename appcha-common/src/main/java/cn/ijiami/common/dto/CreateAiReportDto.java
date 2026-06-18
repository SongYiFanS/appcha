package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName CreateAiReportDto
 * @Description 创建ai报告的入参
 * @Author dds
 * @Date 2025/9/10 10:24
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "CreateAiReportDto", description = "创建ai报告")
public class CreateAiReportDto {
    @ApiModelProperty("企业id")
    private String enterpriseId;

    @ApiModelProperty("app名称")
    private List<String> appNames;
}
