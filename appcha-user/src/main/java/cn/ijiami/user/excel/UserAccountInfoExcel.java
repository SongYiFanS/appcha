package cn.ijiami.user.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import lombok.*;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 导出账户信息
 *
 * @author penghairong
 * @data 2023-03-17
 *
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "UserAccountInfoExcel", description = "导出账户信息")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class UserAccountInfoExcel {

	private static final long serialVersionUID = 1L;

	/**
	 * 用户ID
	 */
	@ExcelProperty(value = "用户ID")
	private Long id;

//	/**
//	 * 用户名
//	 */
//	@ExcelProperty(value = "用户名")
//	private String userName;

	/**
	 * 用户id
	 */
	@ExcelProperty(value = "用户id")
	private Long userId;

	/**
	 * 手机
	 */
	@ExcelProperty(value = "手机")
	private String mobile;

	/**
	 * 累积付费金额
	 */
	@ExcelProperty(value = "累积付费金额")
	private BigDecimal totalAmount;

	/**
	 * 状态
	 */
	@ExcelProperty(value = "状态")
	private String status;

//	/**
//	 * 认证id
//	 */
//	@ExcelProperty(value = "认证id")
//	private Long certificationId;

	/**
	 * 认证状态; 1=未认证; 2=个人认证; 3=企业认证
	 */
	@ExcelProperty(value = "认证状态")
	private String certificationStatus;

	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间")
	@JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createdTime;

}