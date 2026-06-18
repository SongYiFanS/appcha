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
 * 消息记录
 * </p>
 *
 * @author hj
 * @since 2026-05-08
 */
@Getter
@Setter
@TableName("message_record")
public class MessageRecord implements Serializable {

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
     * 消息类型 1:系统消息 2:订阅消息 3:报告消息
     */
    @TableField("message_type")
    private Integer messageType;

    /**
     * 消息内容
     */
    @TableField("message_note")
    private String messageNote;

    @TableField("message_title")
    private String messageTitle;

    /**
     * 消息跳转参数 (json 定义该消息跳转自定义参数)
     */
    @TableField("message_variable")
    private String messageVariable;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("push_time")
    private Long pushTime;

    /**
     * 关联id 比如异动记录ID 等待
     */
    @TableField("relation_id")
    private String relationId;
    @TableField("push_result")
    private String pushResult;

    /**
     * 是否阅读 0:未读 1:已读
     */
    @TableField("read_status")
    private Integer readStatus;

    /**
     * 阅读时间
     */
    @TableField("read_time")
    private Long readTime;
}
