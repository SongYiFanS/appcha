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
 * 用户关注应用版本表
 * </p>
 *
 * @author hj
 * @since 2026-04-27
 */
@Getter
@Setter
@TableName("user_app_follow_version")
public class UserAppFollowVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户关注应用表主键ID
     */
    @TableField("user_app_follow_id")
    private Long userAppFollowId;

    /**
     * 企业ID
     */
    @TableField("app_id")
    private String appId;

    /**
     * 关注用户userId
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 应用类型 1:android,2:ios 3:公众号 4:小程序
     */
    @TableField("app_type")
    private Long appType;

    /**
     * app版本 对比使用
     */
    @TableField("app_version")
    private String appVersion;

    /**
     * 创建时间
     */
    @TableField("created_time")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField("updated_time")
    private LocalDateTime updatedTime;

    /**
     * 删除时间 0 代表有效 
     */
    @TableField("delete_time")
    private Long deleteTime;
}
