package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName CheckAiReportCreateVo
 * @Description TODO
 * @Author dds
 * @Date 2025/9/29 15:42
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "CheckAiReportCreateVo", description = "校验是否允许生产ia报告")
public class CheckAiReportCreateVo {
    @ApiModelProperty(value = "是否允许生成ia报告")
    private Boolean canCreateReport;
}
