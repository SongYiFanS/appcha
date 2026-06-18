package cn.ijiami.common.vo;

import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.framework.common.enums.StatusEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户信息ListVo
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
@ApiModel(value = "UserAccountInfoListVo", description = "账户信息ListVo")
public class UserAccountInfoListVo {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long id;

	/**
	 * 用户名
	 */
	@ApiModelProperty(value = "用户名")
	private String userName;
	
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 手机
	 */
	@ApiModelProperty(value = "手机")
	private String mobile;

	/**
	 * 累积付费金额
	 */
	@ApiModelProperty(value = "累积付费金额")
	private BigDecimal totalAmount;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private StatusEnum status;

	/**
	 * 认证id
	 */
	@ApiModelProperty(value = "认证id")
	private Long certificationId;

	/**
	 * 认证状态; 1=未认证; 2=个人认证; 3=企业认证
	 */
	@ApiModelProperty(value = "认证状态")
	private CertificationStatusEnum certificationStatus;


	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

}