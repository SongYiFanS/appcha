package cn.ijiami.common.dto;

import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.framework.common.enums.StatusEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Pattern;
import java.time.LocalDateTime;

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
@ApiModel(value = "UserAccountInfoDto", description = "账户信息Dto")
public class UserAccountInfoDto {

	/**
	 * ID
	 */
	@ApiModelProperty(value = "ID")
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
	 * 微信
	 */
	@ApiModelProperty(value = "微信")
	private String wechat;

	/**
	 * 真实姓名
	 */
	@ApiModelProperty(value = "真实姓名")
	@Pattern(regexp = "^[\\\\u4e00-\\\\u9fa5](.[\\\\u4e00-\\\\u9fa5]){0,18}[\\\\u4e00-\\\\u9fa5]$", message = "请填写您的真实姓名！")
	private String realName;

	/**
	 * 身份证号码
	 */
	@ApiModelProperty(value = "身份证号码")
	@Pattern(regexp = "^[1-9]\\d{5}(19\\d{2}|20[01]\\d)(0[1-9]|1[012])(0[1-9]|[12]\\d|3[01])\\d{3}[\\d|x|X]$", message = "请填写正确的身份证号码！")
	private String idcard;

	/**
	 * 手机号
	 */
	@ApiModelProperty(value = "手机号")
	@Pattern(regexp = "^1\\d{10}$", message = "请填写正确的手机号！")
	private String mobile;

	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	@Pattern(regexp = "/^\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*$/", message = "请填写正确的邮箱！")
	private String email;

	/**
	 * qq号码
	 */
	@ApiModelProperty(value = "qq号码")
	private Long qq;

	/**
	 * 区域id
	 */
	@ApiModelProperty(value = "区域id")
	private String areaCode;

	/**
	 * 区域名称
	 */
	@ApiModelProperty(value = "区域名称")
	private String areaName;

	/**
	 * 详细地址
	 */
	@ApiModelProperty(value = "详细地址")
	private String address;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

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
	 * 认证状态; 1=未认证; 2=个人认证; 3=企业认证; 4=个人+企业认证
	 */
	@ApiModelProperty(value = "认证状态（1=未认证; 2=个人认证; 3=企业认证; 4=个人+企业认证；）")
	private CertificationStatusEnum certificationStatus;

	/**
	 * 创建人
	 */
	@ApiModelProperty(value = "创建人")
	private String createdBy;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

	/**
	 * 更新人
	 */
	@ApiModelProperty(value = "更新人")
	private String updatedBy;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updatedTime;

	/**
	 * 短信验证码
	 */
	@ApiModelProperty(value = "短信验证码")
	private String smsCode;

    /**
     * 开始时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

}