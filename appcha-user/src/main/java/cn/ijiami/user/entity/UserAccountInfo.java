package cn.ijiami.user.entity;

import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.common.enums.EmailActivationStatusEnum;
import cn.ijiami.common.enums.EmailCallStatusEnum;
import cn.ijiami.framework.common.enums.StatusEnum;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 账户信息实体类
 *
 * @author penghairong
 * @data 2023-03-17
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "user_account_info")
@ApiModel(value = "UserAccountInfo", description = "账户信息实体类")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class UserAccountInfo {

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
	 * 微信号
	 */
	@TableField(value = "wechat")
    @ApiModelProperty(value = "微信号")
	private String wechat;

	/**
	 * 真实姓名
	 */
	@TableField(value = "real_name")
    @ApiModelProperty(value = "真实姓名")
	private String realName;

	/**
	 * 身份证号码
	 */
	@TableField(value = "idcard")
    @ApiModelProperty(value = "身份证号码")
	private String idcard;

	/**
	 * 邮箱
	 */
	@TableField(value = "email")
    @ApiModelProperty(value = "邮箱")
	private String email;

    /**
     * 是否激活邮箱提醒（1：是，2：否）
     */
    @TableField(value = "is_email_activation")
    @ApiModelProperty(value = "是否激活邮箱提醒（1：是，2：否）")
    private EmailActivationStatusEnum isEmailActivation;

    /**
     * 是否开启邮箱提醒（1：关闭，2：开启）
     */
    @TableField(value = "is_email_call")
    @ApiModelProperty(value = "是否开启邮箱提醒（1：关闭，2：开启）")
    private EmailCallStatusEnum isEmailCall;

	/**
	 * qq号码
	 */
	@TableField(value = "qq")
    @ApiModelProperty(value = "qq号码")
	private Long qq;

	/**
	 * 区域编码
	 */
	@TableField(value = "area_code")
    @ApiModelProperty(value = "区域编码")
	private String areaCode;

	/**
	 * 区域名称
	 */
	@TableField(value = "area_name")
    @ApiModelProperty(value = "区域名称")
	private String areaName;

	/**
	 * 详细地址
	 */
	@TableField(value = "address")
    @ApiModelProperty(value = "详细地址")
	private String address;

	/**
	 * 备注
	 */
	@TableField(value = "remark")
    @ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 认证id
	 */
	@TableField(value = "certification_id")
    @ApiModelProperty(value = "认证id")
	private Long certificationId;

	/**
	 * 认证状态; 1=未认证; 2=个人认证; 3=企业认证
	 */
	@TableField(value = "certification_status")
    @ApiModelProperty(value = "认证状态; 1=未认证; 2=个人认证; 3=企业认证; 4=个人+企业认证")
	private CertificationStatusEnum certificationStatus;

	/**
	 * 最后登录时间
	 */
	@TableField(value = "lastest_login_time")
    @ApiModelProperty(value = "最后登录时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime lastestLoginTime;

    /**
     * 最后登录IP
     */
    @TableField(value = "lastest_login_ip")
    @ApiModelProperty(value = "最后登录IP")
    private String lastestLoginIp;

	/**
	 * 创建人
	 */
	@TableField(value = "created_by")
    @ApiModelProperty(value = "创建人")
	private String createdBy;

	/**
	 * 创建时间
	 */
	@TableField(value = "created_time")
    @ApiModelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

	/**
	 * 更新人
	 */
	@TableField(value = "updated_by")
    @ApiModelProperty(value = "更新人")
	private String updatedBy;

	/**
	 * 更新时间
	 */
	@TableField(value = "updated_time")
    @ApiModelProperty(value = "更新时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime updatedTime;

	/**
	 * 租户ID
	 */
	@TableField(value = "tenant_id")
    @ApiModelProperty(value = "租户ID")
	private Long tenantId;

	/**
	 * 手机
	 */
	@TableField(value = "mobile")
	@ApiModelProperty(value = "手机")
	private String mobile;

	/**
	 * 累积付费金额
	 */
	@TableField(value = "total_amount")
	@ApiModelProperty(value = "累积付费金额")
	private BigDecimal totalAmount;

	/**
	 * 状态
	 */
	@TableField(value = "status")
	@ApiModelProperty(value = "状态")
	private StatusEnum status;

	@TableField(value = "source")
	@ApiModelProperty(value = "来源")
	private String source;


	@Override
	public boolean equals(Object o) {
		if (this == o)
			return true;
		if (o == null || getClass() != o.getClass())
			return false;
		UserAccountInfo user = (UserAccountInfo) o;
		return Objects.equals(userId, user.userId);
	}

	@Override
	public int hashCode() {
		return Objects.hash(userId);
	}

}