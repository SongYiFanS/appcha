package cn.ijiami.common.dto.appdetails;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author syf
 * @date 2026-3-2 14:32
 */
@Data
@ApiModel(value = "AppChannelDto", description = "查询应用渠道信息实体")
public class AppChannelDto {

    @ApiModelProperty("应用id")
    private String appId;

    private int page;
    private int rows;

}
