package cn.ijiami.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 小程序登录
 */
@Data
public class MiniLoginRequest {

    @ApiModelProperty(value = "wx.login code")
    private String loginCode;
    @ApiModelProperty(value = "getPhoneNumber code")
    private String phoneCode;
}
