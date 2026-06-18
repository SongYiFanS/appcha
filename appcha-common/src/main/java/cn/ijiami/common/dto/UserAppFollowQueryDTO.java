package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserAppFollowQueryDTO extends Pager {
    @ApiModelProperty(name = "应用名称")
    private String appName;
}
