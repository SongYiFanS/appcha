package cn.ijiami.appcha.entity;

import cn.ijiami.appcha.entity.enums.ReportStatus;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Convert;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * AI报告表
 * </p>
 *
 * @author dds
 * @since 2025-09-09
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@TableName(value = "ai_report", autoResultMap = true)
public class AiReport implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 企业ID
     */
    private String enterpriseId;

    /**
     * 企业名称
     */
    private String enterpriseName;

    /**
     * 应用ID列表，多个ID用逗号分隔
     */
    @TableField(value = "app_ids", typeHandler = FastjsonTypeHandler.class)
    private List<String> appIds;

    /**
     * 报告的描述
     */
    private String reportDesc;

    /**
     * 报告内容
     */
    private String reportContent;


    /**
     * pdf路径
     */
    private String url;

    /**
     * 状态：run-运行中，suss-成功
     */
    private ReportStatus status;

    /**
     * 报告名称
     */
    private String reportName;

    /**
     * 法律信息
     */
    private String legalRiskResult;

    /**
     * 核心团队成员
     */
    private String teamResult;

}
