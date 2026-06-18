package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author dzy
 */
@Data
@ApiModel(value = "EsAggSearchVo", description = "es聚合查询vo")
public class EsAggSearchVo {

    @ApiModelProperty("id")
    private String id;

    @ApiModelProperty("name")
    private String name;

    @ApiModelProperty("count")
    private Long count;

}
