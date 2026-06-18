package cn.ijiami.common.vo;

import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.common.enums.EmailActivationStatusEnum;
import cn.ijiami.common.enums.EmailCallStatusEnum;
import cn.ijiami.framework.common.enums.StatusEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户信息详情Vo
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
public class UserAccountInfoVo {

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
	 * 用户昵称(前端显示(IJMYH+userId)
	 */
	@ApiModelProperty(value = "用户昵称(前端显示(IJMYH+userId)")
	private String nickName;

	/**
	 * 微信
	 */
	@ApiModelProperty(value = "微信")
	private String wechat;

	/**
	 * 真实姓名
	 */
	@ApiModelProperty(value = "真实姓名")
	private String realName;

	/**
	 * 身份证号码
	 */
	@ApiModelProperty(value = "身份证号码")
	private String idcard;

	/**
	 * 手机号
	 */
	@ApiModelProperty(value = "手机号")
	private String mobile;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;

	/**
	 * 是否激活邮箱提醒（1：是，2：否）
	 */
	@ApiModelProperty(value = "是否激活邮箱提醒（1：是，2：否）")
	private EmailActivationStatusEnum isEmailActivation;

	/**
	 * 是否开启邮箱提醒
	 */
	@ApiModelProperty(value = "是否开启邮箱提醒（1：关闭，2：开启）")
	private EmailCallStatusEnum isEmailCall;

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
	@ApiModelProperty(value = "认证状态(1=未认证; 2=个人认证; 3=企业认证; 4=个人+企业认证)")
	private CertificationStatusEnum certificationStatus;

	/**
	 * 最后登录时间
	 */
	@ApiModelProperty(value = "最后登录时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastestLoginTime;

	/**
	 * 最后登录IP
	 */
	@ApiModelProperty(value = "最后登录IP")
	private String lastestLoginIp;

	/**
	 * 累积付费金额
	 */
	@ApiModelProperty(value = "累积付费金额")
	private BigDecimal totalAmount;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

	/**
	 * 是否有提交认证记录
	 */
	@ApiModelProperty(value = "是否有提交认证记录（true:有；false:无）")
	private Boolean certificationRecords;
}