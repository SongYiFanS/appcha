package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName DownloadReportDto
 * @Description TODO
 * @Author dds
 * @Date 2025/9/12 9:11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "DownloadReportDto", description = "下载ai报告")
public class DownloadReportDto {
    @ApiModelProperty("报告id")
    private String id;

    @ApiModelProperty("企业id")
    private String enterpriseId;
}
