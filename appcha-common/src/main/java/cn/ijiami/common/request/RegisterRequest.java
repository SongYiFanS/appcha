package cn.ijiami.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 注册请求参数实体类
 *
 * @author wutao
 * @date 2023/3/27 09:55
 */
@Data
public class RegisterRequest {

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
    @NotBlank(message = "密码不能为空")
    @ApiModelProperty(value = "密码")
    private String password;

    /**
     * 短信验证码
     */
    @NotBlank(message = "短信验证码不能为空")
    @ApiModelProperty(value = "短信验证码")
    private String smsCode;

    /**
     * 来源
     */
    @ApiModelProperty(value = "来源")
    private String source;

    /**
     * 老用户id
     */
    @ApiModelProperty(value = "老用户id")
    private String oldUserId;

    /**
     * 百度请求参数
     */
    @ApiModelProperty(value = "百度请求参数")
    private String referer;

}
