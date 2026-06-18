package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName DownloadReportVo
 * @Description 下载报告的返回结果
 * @Author dds
 * @Date 2025/9/12 9:13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "DownloadReportVo", description = "下载报告url")
public class DownloadReportVo {

    @ApiModelProperty("报告url")
    private String reportUrl;

    /**
     * 报告内容
     */
    @ApiModelProperty("报告内容")
    private String reportContent;

    /**
     * 报告名称
     */
    @ApiModelProperty("报告名称")
    private String reportName;
}
