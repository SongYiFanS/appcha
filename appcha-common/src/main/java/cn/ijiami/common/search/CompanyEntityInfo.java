package cn.ijiami.common.search;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zhaibo
 */
@ApiModel(value = "CompanyEntity", description = "企业实体类")
@Data
public class CompanyEntityInfo {

    /**
     * 企业id
     */
    @ApiModelProperty("id")
    private String id;

    /**
     * 企业名称
     */
    @ApiModelProperty("name")
    private String name;
}
