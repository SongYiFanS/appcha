package cn.ijiami.user.entity;

import cn.ijiami.common.enums.UserLoginStatusEnum;
import cn.ijiami.common.enums.UserLoginTypeEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 账户登录日志实体类
 *
 * @author penghairong
 * @data 2023-05-25
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "user_login_log")
@ApiModel(value = "UserLoginLog", description = "账户登录日志实体类")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class UserLoginLog {

	private static final long serialVersionUID = 1L;

	/**
	 * ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "ID")
	private Long id;

	/**
	 * 用户id
	 */
	@TableField(value = "user_id")
    @ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 登录时间
	 */
	@TableField(value = "login_time")
    @ApiModelProperty(value = "登录时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime loginTime;

	/**
	 * 登录信息
	 */
	@TableField(value = "login_msg")
    @ApiModelProperty(value = "登录信息")
	private String loginMsg;

	/**
	 * 登录状态
	 */
	@TableField(value = "login_status")
    @ApiModelProperty(value = "登录状态")
	private UserLoginStatusEnum loginStatus;

	/**
	 * 登录IP
	 */
	@TableField(value = "login_ip")
    @ApiModelProperty(value = "登录IP")
	private String loginIp;

	/**
	 * 登录地址
	 */
	@TableField(value = "login_address")
	@ApiModelProperty(value = "登录地址")
	private String loginAddress;

	/**
	 * 登录类型
	 */
	@TableField(value = "login_type")
	@ApiModelProperty(value = "登录类型")
	private UserLoginTypeEnum loginType;

}