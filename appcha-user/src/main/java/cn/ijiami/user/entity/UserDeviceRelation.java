package cn.ijiami.user.entity;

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
 * 用户设备关联表
 * </p>
 *
 * @author hj
 * @since 2026-05-13
 */
@Getter
@Setter
@TableName("user_device_relation")
public class UserDeviceRelation implements Serializable {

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
     * 手机品牌
     */
    @TableField("phone_brand")
    private String phoneBrand;

    /**
     * 手机型号
     */
    @TableField("phone_model")
    private String phoneModel;

    /**
     * 设备ID
     */
    @TableField("device_id")
    private String deviceId;

    @TableField("cid")
    private String cid;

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

    /**
     * 系统通知状态 0:关闭 1:开启
     */
    @TableField("system_notification_status")
    private Integer systemNotificationStatus;

    /**
     * 异动监控状态 0:关闭 1:开启
     */
    @TableField("abnormal_transactionMonitoring_status")
    private Integer abnormalTransactionmonitoringStatus;
}
