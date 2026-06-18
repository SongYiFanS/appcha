package cn.ijiami.common.dto.appdetails;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author syf
 * @date 2026-3-2 14:32
 */
@Data
@ApiModel(value = "AppChannelDetailDto", description = "查询应用渠道信息实体")
public class AppChannelDetailDto {

    @ApiModelProperty("应用id")
    @NotBlank(message = "应用信息不能为空")
    private String appId;
    @ApiModelProperty("渠道id")
    @NotBlank(message = "渠道信息不能为空")
    private String channelId;


}
