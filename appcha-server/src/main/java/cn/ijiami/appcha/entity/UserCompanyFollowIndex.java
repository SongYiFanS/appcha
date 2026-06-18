package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户关注公司指数表
 * </p>
 *
 * @author hj
 * @since 2026-04-23
 */
@Getter
@Setter
@TableName("user_company_follow_index")
public class UserCompanyFollowIndex implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户关注公司表主键ID
     */
    @TableField("user_company_follow_id")
    private Long userCompanyFollowId;

    /**
     * 企业ID
     */
    @TableField("company_id")
    private String companyId;

    /**
     * 用户id
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 生命力指数
     */
    @TableField("vitality_index")
    private BigDecimal vitalityIndex;

    /**
     * 扩张力指数
     */
    @TableField("expansion_force_index")
    private BigDecimal expansionForceIndex;

    /**
     * 风险指数
     */
    @TableField("risk_index")
    private BigDecimal riskIndex;

    /**
     * 影响力指数
     */
    @TableField("influence_index")
    private BigDecimal influenceIndex;

    /**
     * 竞争力指数
     */
    @TableField("competitiveness_index")
    private BigDecimal competitivenessIndex;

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
