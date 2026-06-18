package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/*** @ClassName QueryEnterpriseStatusVo
 * @Description 校验结果
 * @Author dds
 * @Date 2025/9/26 10:45
 */

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@ApiModel(value = "QueryAiReportVo", description = "查询报告")
public class QueryEnterpriseStatusVo {
    // 是否计算完成
    @ApiModelProperty("企业是否计算完成")
    private Boolean computed;

    @ApiModelProperty("通知的msg")
    private String msg;
}
