package cn.ijiami.common.dto;

import cn.ijiami.common.enums.UserLoginStatusEnum;
import cn.ijiami.common.enums.UserLoginTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 账户登录日志Dto
 *
 * @author penghairong
 * @data 2023-05-25
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserAccountInfoDto", description = "账户登录日志Dto")
public class UserLoginLogDto {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 登录信息
	 */
	@ApiModelProperty(value = "登录信息")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime loginTime;

	/**
	 * 登录信息
	 */
	@ApiModelProperty(value = "登录信息")
	private String loginMsg;

	/**
	 * 登录状态
	 */
	@ApiModelProperty(value = "登录状态")
	private UserLoginStatusEnum loginStatus;

	/**
	 * 登录IP
	 */
	@ApiModelProperty(value = "登录IP")
	private String loginIp;

	/**
	 * 登录地址
	 */
	@ApiModelProperty(value = "登录地址")
	private String loginAddress;

	/**
	 * 登录类型
	 */
	@ApiModelProperty(value = "登录类型")
	private UserLoginTypeEnum loginType;

}