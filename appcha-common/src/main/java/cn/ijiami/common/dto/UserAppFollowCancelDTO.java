package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserAppFollowCancelDTO {
    @ApiModelProperty("应用ID")
    private List<String> appIds;
}
