package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 账户登录日志查询Dto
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
@ApiModel(value = "UserLoginLogQueryDto", description = "账户登录日志查询Dto")
public class UserLoginLogQueryDto extends Pager {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

}