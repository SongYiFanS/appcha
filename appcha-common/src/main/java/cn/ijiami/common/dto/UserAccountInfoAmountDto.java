package cn.ijiami.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * 账户累积付费金额Dto
 *
 * @author penghairong
 * @data 2023-06-07
 *
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "UserAccountInfoAmountDto", description = "账户累积付费金额Dto")
public class UserAccountInfoAmountDto  {

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 付费金额
	 */
	@ApiModelProperty(value = "付费金额")
	private BigDecimal totalAmount;

}