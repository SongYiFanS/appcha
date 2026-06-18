package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "用户vip DTO", description = "用户vip DTO")
public class UserVipDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "vip规则id")
    private Integer vipRulesId;

    @ApiModelProperty("支付渠道/方式,1-支付宝,2-微信")
    @NotNull(message = "支付渠道为空")
    private Integer payType;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty(value = "ios vip规则id")
    private String iosVipRulesId;
}
