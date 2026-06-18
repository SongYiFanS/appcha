package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserAppFollowAddDTO {
    @ApiModelProperty("应用ID")
    private String appId;
}
