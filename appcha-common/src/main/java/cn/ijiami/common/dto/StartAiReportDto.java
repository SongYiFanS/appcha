package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/*** @ClassName StartAiReportDto
 * @Description 发起ai创建的数据
 * @Author dds
 * @Date 2025/9/5 14:40
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "StartAiReportDto", description = "开始生成报告的企业信息")
public class StartAiReportDto {

    @ApiModelProperty("企业id")
    private String enterpriseId;

    @ApiModelProperty("应用id")
    private List<String> appIds;

    @ApiModelProperty("应用名称集合")
    private List<String> appNames;

    @ApiModelProperty("用户id")
    private String userId;
}
