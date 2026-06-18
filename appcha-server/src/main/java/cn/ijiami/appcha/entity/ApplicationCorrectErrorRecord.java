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
 * 
 * </p>
 *
 * @author hj
 * @since 2026-03-11
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName(value = "application_correct_error_record",autoResultMap = true)
public class ApplicationCorrectErrorRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键i的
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
     * 创建用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 纠正内容
     */
    @TableField("content")
    private String content;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
