package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserCompanyFollowChangeReadDTO {
    @ApiModelProperty("记录id")
    private List<Long> recordId;
}
