package cn.ijiami.user.entity;

import cn.ijiami.common.enums.UserTypeEnum;
import cn.ijiami.framework.common.enums.StatusEnum;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Objects;

/**
 * 用户实体类
 *
 * @author penghairong
 * @data
 */
@Data
@TableName(value = "user_account")
@ApiModel(value = "UserAccount", description = "用户实体类")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class UserAccount {

	private static final long serialVersionUID = 1L;

	/**
	 * ID
	 */
	@TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "ID")
	private Long id;

	/**
	 * 用户ID
	 */
	@TableField(value = "user_id")
    @ApiModelProperty(value = "用户ID")
	private Long userId;

	/**
	 * 用户名
	 */
	@TableField(value = "user_name")
    @ApiModelProperty(value = "用户名")
	private String userName;

	/**
	 * 手机
	 */
	@TableField(value = "mobile")
    @ApiModelProperty(value = "手机")
	private String mobile;

	/**
	 * 密码
	 */
	@TableField(value = "password")
    @ApiModelProperty(value = "密码")
	private String password;

	/**
	 * 用户类型
	 */
	@TableField(value = "user_type")
    @ApiModelProperty(value = "用户类型")
	private UserTypeEnum userType;

	/**
	 * 状态
	 */
	@TableField(value = "status")
    @ApiModelProperty(value = "状态")
	private StatusEnum status;

	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		UserAccount user = (UserAccount) o;
		return Objects.equals(userId, user.userId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userId);
	}
}