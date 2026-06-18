package cn.ijiami.common.search;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-11-6 11:05
 *
 * 通用排序查询基类
 */

@Data
public class OrderItem {

    @ApiModelProperty(value = "排序字段名称", example = "排序字段名称")
    private String column;

    @ApiModelProperty(value = "排序方式（asc 或 desc）", example = "排序方式（asc 或 desc）")
    private String type;

}
