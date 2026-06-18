package cn.ijiami.common.request;

import cn.ijiami.common.enums.LoginType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 登录请求参数实体类
 *
 * @author wutao
 * @date 2023/3/22 17:05
 */
@Data
public class LoginRequest {

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3|4|5|6|7|8|9]\\d{9}$", message = "手机号格式有误")
    @NotBlank(message = "手机号不能为空")
    @ApiModelProperty(value = "手机号")
    private String mobile;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    private String password;

    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码")
    private String captcha;

    /**
     * 随机码
     */
    @ApiModelProperty(value = "随机码")
    private String sn;

    /**
     * 短信验证码
     */
    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    /**
     * 登录方式
     */
    @NotNull(message = "登录方式不能为空")
    @ApiModelProperty(value = "登录方式：1-手机号登录 2-短信登录")
    private LoginType loginType;
}
