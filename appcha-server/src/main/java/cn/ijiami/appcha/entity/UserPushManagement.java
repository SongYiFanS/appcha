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
 * 用户推送管理
 * </p>
 *
 * @author hj
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("user_push_management")
public class UserPushManagement implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 系统通知状态 0:关闭 1:开启
     */
    @TableField("system_notification_status")
    private Integer systemNotificationStatus;

    /**
     * 异动监控状态 0:关闭 1:开启
     */
    @TableField("abnormal_transaction_monitoring_status")
    private Integer abnormalTransactionMonitoringStatus;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("modify_time")
    private LocalDateTime modifyTime;
}
