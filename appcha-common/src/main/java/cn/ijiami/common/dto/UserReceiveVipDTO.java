package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "用户领取vip DTO", description = "用户领取vip DTO")
public class UserReceiveVipDTO {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("领取类型")
    private Integer type;
}
