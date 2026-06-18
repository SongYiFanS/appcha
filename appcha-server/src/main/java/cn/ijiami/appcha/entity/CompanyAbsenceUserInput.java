package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 搜索企业不存在用户反馈
 * </p>
 *
 * @author hj
 * @since 2026-03-11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName(value = "company_absence_user_input",autoResultMap = true)
public class CompanyAbsenceUserInput implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 添加方式 0:企业名称 1:统一社会信用代码
     */
    @TableField("addition_method")
    private Integer additionMethod;

    /**
     * 企业信息(根据填写方式 可以是企业名称或者统一社会信用代码)
     */
    @TableField("company_information")
    private String companyInformation;

    /**
     * 邮箱地址
     */
    @TableField("email_address")
    private String emailAddress;

    /**
     * 联系电话
     */
    @TableField("contact_number")
    private String contactNumber;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 删除时间
     */
    @TableField("deleted_time")
    private Long deletedTime;
}
