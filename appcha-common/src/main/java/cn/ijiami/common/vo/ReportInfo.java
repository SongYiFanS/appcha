package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*** @ClassName Report
 * @Description ai报告详情
 * @Author dds
 * @Date 2025/9/10 10:29
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "ReportInfo", description = "报告详情")
public class ReportInfo {

    @ApiModelProperty("报告名称")
    private String reportName;

    @ApiModelProperty("报告创建时间")
    private LocalDateTime reportCreateTime;

    @ApiModelProperty("报告id")
    private Integer id;

    @ApiModelProperty("企业ID")
    private String enterpriseId;

    @ApiModelProperty("报告描述")
    private String reportDesc;

    @ApiModelProperty("报告url")
    private String reportUrl;

    /**
     * 状态：4是完成,其他都为生成中
     */
    @ApiModelProperty("报告url")
    private Integer status;

    /**
     * 报告内容
     */
    @ApiModelProperty("报告内容")
    private String reportContent;
}
