package cn.ijiami.common.search;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CompanyEntity {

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

    public CompanyEntity(String id, String name) {
        this.id = id;
        this.name = name;
    }
}
