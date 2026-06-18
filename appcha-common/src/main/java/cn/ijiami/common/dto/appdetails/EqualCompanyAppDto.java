package cn.ijiami.common.dto.appdetails;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-3-2 14:32
 */
@Data
@ApiModel(value = "EqualCompanyAppDto", description = "查询相同企业应用实体")
public class EqualCompanyAppDto {

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("类型 1：同开发者，2：同运营者")
    private String type;

    private int page;
    private int rows;

}
