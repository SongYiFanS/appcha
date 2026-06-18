package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/*** @ClassName CheckAiReportVo
 * @Description 校验ai报告是否存在
 * @Author dds
 * @Date 2025/9/10 10:21
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "CheckAiReportVo", description = "校验ai报告是否存在")
public class CheckAiReportVo {

    @ApiModelProperty("报告是否存在")
    private Boolean reportExist;

    @ApiModelProperty("最新报告的创建时间")
    private LocalDateTime reportCreateTime;
}
