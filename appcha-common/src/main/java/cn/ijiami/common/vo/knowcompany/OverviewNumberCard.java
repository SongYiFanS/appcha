package cn.ijiami.common.vo.knowcompany;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-1-29 17:47
 */

@Data
public class OverviewNumberCard {

    @ApiModelProperty("数值")
    private Long value;

    @ApiModelProperty("单位：w/次")
    private String unit;

}
