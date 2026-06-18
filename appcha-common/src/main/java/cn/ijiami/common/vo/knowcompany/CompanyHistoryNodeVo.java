package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-2-3 14:44
 */

@Data
@ApiModel(value = "CompanyHistoryNodeVo", description = "企业数字领域历史沿革Vo")
public class CompanyHistoryNodeVo {

    @ApiModelProperty("时间")
    private String time;

    @ApiModelProperty("内容")
    private String content;

}
