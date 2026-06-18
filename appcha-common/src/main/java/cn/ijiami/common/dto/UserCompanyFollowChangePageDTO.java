package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserCompanyFollowChangePageDTO extends Pager {
    @ApiModelProperty("用户关注公司id")
    private Long userCompanyFollowId;
}
