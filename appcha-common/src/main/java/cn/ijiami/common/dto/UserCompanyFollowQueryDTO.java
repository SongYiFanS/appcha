package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserCompanyFollowQueryDTO extends Pager {
    @ApiModelProperty(name = "公司名称")
    private String companyName;
}
