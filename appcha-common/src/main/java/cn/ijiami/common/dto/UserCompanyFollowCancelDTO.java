package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserCompanyFollowCancelDTO {
    @ApiModelProperty("公司ID-集合")
    private List<String> companyIds;
}
