package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserCompanyFollowAddDTO {
    @ApiModelProperty("公司ID")
    private String companyId;
}
