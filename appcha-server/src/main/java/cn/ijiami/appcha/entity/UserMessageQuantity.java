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
 * 用户消息数量统计
 * </p>
 *
 * @author hj
 * @since 2026-05-08
 */
@Getter
@Setter
@TableName("user_message_quantity")
public class UserMessageQuantity implements Serializable {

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
     * 总数
     */
    @TableField("total")
    private Integer total;

    /**
     * 未读总数
     */
    @TableField("unread_total")
    private Integer unreadTotal;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
