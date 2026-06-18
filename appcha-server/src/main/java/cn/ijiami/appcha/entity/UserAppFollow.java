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
 * 用户关注应用表
 * </p>
 *
 * @author hj
 * @since 2026-04-27
 */
@Getter
@Setter
@TableName("user_app_follow")
public class UserAppFollow implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用ID
     */
    @TableField("app_id")
    private String appId;

    /**
     * 应用名称
     */
    @TableField("app_name")
    private String appName;

    /**
     * 应用类型 1:android,2:ios 3:公众号 4:小程序
     */
    @TableField("app_type")
    private Long appType;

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
