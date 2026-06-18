package cn.ijiami.common.dto;

import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.common.verify.ProVerifyConstants;
import cn.ijiami.framework.common.pager.Pager;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 账户信息查询Dto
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
@ApiModel(value = "UserAccountInfoQueryDto", description = "账户信息查询Dto")
public class UserAccountInfoQueryDto extends Pager {

    private static final long serialVersionUID = 1L;

    /**
     * 用户查询关键字（用户id、绑定手机号）
     */
    @ApiModelProperty(value = "用户查询关键字（用户id、绑定手机号）")
    @Length(max = ProVerifyConstants.MAX_NAME_DEFAULT, message = "关键字" + ProVerifyConstants.MESSAGE_MAX_NAME_DEFAULT)
    private String userQuery;

	/**
	 * 认证状态; 1=未认证; 2=个人认证; 3=企业认证
	 */
	@ApiModelProperty(value = "认证状态")
	private CertificationStatusEnum certificationStatus;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

}