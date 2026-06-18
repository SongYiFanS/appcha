package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;

/**
 * 用户激活邮箱返回Vo
 *
 * @author penghairong
 * @data 2023-05-31
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserEmailAvtiveVo", description = "用户激活邮箱返回Vo")
public class UserEmailAvtiveVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 手机号
	 */
	@ApiModelProperty(value = "手机号")
	private String mobile;

	/**
	 * 激活结果
	 */
	@ApiModelProperty(value = "激活结果")
	private String result;

	/**
	 * 发送时间
	 */
	@ApiModelProperty(value = "发送时间")
	private String sendDate;

}