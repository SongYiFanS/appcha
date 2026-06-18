package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserAppFollowChangePageDTO extends Pager {
    @ApiModelProperty("用户关注应用id")
    private Long userAppFollowId;
}
