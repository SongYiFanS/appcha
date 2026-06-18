package cn.ijiami.common.search;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2025-9-22 14:31
 */

@ApiModel(value = "CategoryEntity", description = "es中功能分类")
@Data
public class CategoryEntityInfo {

    @ApiModelProperty("功能类型ID")
    @JsonProperty("id")
    private String id;

    @ApiModelProperty("功能类型名称")
    @JsonProperty("name")
    private String name;

    public CategoryEntityInfo(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
