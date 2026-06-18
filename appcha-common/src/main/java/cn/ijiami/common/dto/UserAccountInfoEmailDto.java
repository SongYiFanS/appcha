package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 账户信息Dto
 *
 * @author penghairong
 * @data 2023-03-17
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserAccountInfoEmailDto", description = "账户信息邮箱Dto")
public class UserAccountInfoEmailDto {

//	/**
//	 * 手机号
//	 */
//	@ApiModelProperty(value = "手机号")
//	@Pattern(regexp = "^1\\d{10}$", message = "请填写正确的手机号！")
//	private String mobile;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	@Pattern(regexp = "/^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$/", message = "请填写正确的邮箱！")
	private String email;

	/**
	 * 短信验证码二次校验标识
	 */
	@NotBlank(message = "验证参数不能为空")
	@ApiModelProperty(value = "短信验证码二次校验标识")
	private String key;

}