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
 * 应用搜索不存在反馈
 * </p>
 *
 * @author hj
 * @since 2026-03-11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName(value = "application_absence_user_input",autoResultMap = true)
public class ApplicationAbsenceUserInput implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用名称
     */
    @TableField("application_name")
    private String applicationName;

    /**
     * 渠道类型 1:android 2:ios
     */
    @TableField("channel_type")
    private Integer channelType;

    /**
     * 渠道ID
     */
    @TableField("channel_id")
    private String channelId;

    /**
     * 渠道名称
     */
    @TableField("channel_name")
    private String channelName;

    /**
     * 添加方式 0:应用名称 1:应用包名
     */
    @TableField("add_type")
    private Integer addType;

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
     * 删除时间 0代表初始化 大于0 代表无效
     */
    @TableField("deleted_time")
    private Long deletedTime;

    @TableField("user_id")
    private Long userId;
}
