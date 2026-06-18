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
 * 用户关注企业异动记录
 * </p>
 *
 * @author hj
 * @since 2026-04-23
 */
@Getter
@Setter
@TableName("user_company_follow_index_change_record")
public class UserCompanyFollowIndexChangeRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户关注公司指数表id
     */
    @TableField("user_company_follow_index_id")
    private Long userCompanyFollowIndexId;

    /**
     * 用户关注公司表主键ID
     */
    @TableField("user_company_follow_id")
    private Long userCompanyFollowId;

    /**
     * 任务前指数快照
     */
    @TableField("index_before_snapshot")
    private String indexBeforeSnapshot;

    /**
     * 任务后指数快照
     */
    @TableField("index_after_snapshot")
    private String indexAfterSnapshot;

    /**
     * 通知详情
     */
    @TableField("notice")
    private String notice;

    /**
     * 阅读状态 0:未读 1:已读
     */
    @TableField("read_status")
    private Integer readStatus;

    /**
     * 阅读时间
     */
    @TableField("read_time")
    private LocalDateTime readTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
    @TableField("push_time")
    private Long pushTime;
}
