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
 * 用户意见反馈
 * </p>
 *
 * @author hj
 * @since 2026-03-11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName(value = "user_feedback",autoResultMap = true)
public class UserFeedback implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 反馈用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 反馈内容
     */
    @TableField("feedback_content")
    private String feedbackContent;

    /**
     * 联系方式
     */
    @TableField("contact_number")
    private String contactNumber;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
