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
 * 企业指数关联表
 * </p>
 *
 * @author hj
 * @since 2026-04-23
 */
@Getter
@Setter
@TableName("company_index_relation")
public class CompanyIndexRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 企业ID
     */
    @TableField("company_id")
    private String companyId;

    /**
     * 数字运营分
     */
    @TableField("digital_operations_division_score")
    private BigDecimal digitalOperationsDivisionScore;

    /**
     * 等级
     */
    @TableField("digital_operations_division_level")
    private String digitalOperationsDivisionLevel;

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
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}
