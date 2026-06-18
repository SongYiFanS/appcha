package cn.ijiami.common.request;

import cn.ijiami.common.enums.SendType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发送短信请求参数实体类
 * @author wutao
 * @date 2023/3/29 12:13
 */
@Data
public class SendSmsRequest {

    //@Pattern(regexp = "^1[3|4|5|6|7|8|9]\\d{9}$", message = "手机号格式有误")
    //@NotBlank(message = "手机号不能为空")
    @ApiModelProperty(value = "手机号")
    private String mobile;

    @NotNull(message = "发送类型不能为空")
    @ApiModelProperty(value = "发送类型：1-注册 2-登录 3-找回密码 4-校验原手机 5-修改手机 6-修改密码 7-绑定邮箱")
    private SendType sendType;

    @ApiModelProperty(value = "图形验证码二次验证参数")
    private String captcha;

    @ApiModelProperty(value = "短信验证码二次校验标识")
    private String key;

    @ApiModelProperty(value = "签名类型")
    private String signType;
}
