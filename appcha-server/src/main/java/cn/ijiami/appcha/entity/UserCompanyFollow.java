package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户关注公司表
 * </p>
 *
 * @author hj
 * @since 2026-04-22
 */
@Getter
@Setter
@TableName("user_company_follow")
public class UserCompanyFollow implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业ID
     */
    @TableField("company_id")
    private String companyId;

    /**
     * 企业名称
     */
    @TableField("company_name")
    private String companyName;

    /**
     * 关注用户userId
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 关注时间
     */
    @TableField("focus_time")
    private LocalDateTime focusTime;

    /**
     * 异动次数
     */
    @TableField("change_number")
    private Integer changeNumber;

    /**
     * 未读异动记录
     */
    @TableField("unread_change_number")
    private Integer unreadChangeNumber;

    /**
     * 删除时间 默认0 代表有效
     */
    @TableField("delete_time")
    private Long deleteTime;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;
}
