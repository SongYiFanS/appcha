package cn.ijiami.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 修改绑定手机请求参数实体类
 * @author wutao
 * @date 2023/3/31 17:07
 */
@Data
public class ChangeMobileRequest {

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3|4|5|6|7|8|9]\\d{9}$", message = "新手机号格式有误")
    @NotBlank(message = "新手机号不能为空")
    @ApiModelProperty(value = "新手机号")
    private String newMobile;

    /**
     * 短信验证码二次校验标识
     */
    @NotBlank(message = "验证参数不能为空")
    @ApiModelProperty(value = "短信验证码二次校验标识")
    private String key;

    @NotBlank(message = "手机验证码不能为空")
    @ApiModelProperty(value = "手机验证码")
    private String smsCode;

}
