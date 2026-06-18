package cn.ijiami.job.task.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 爬虫企业数据采集优先级表
 * </p>
 *
 * @author dds
 * @since 2025-07-25
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "zy_sds_company_priority", autoResultMap = true)
public class ZySdsCompanyPriority implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键企业id
     */
    private String id;

    /**
     * 企业名称
     */
    private String companyName;

    /**
     * 优先级1企业有数字资产目数字资产近两年有更新2:.企业有数字资产且数字资产近两年没有更新3:企业没有数字资产
     */
    private Integer priority;

    /**
     * 企业下应用下载量
     */
    private Long downloadCount;

    /**
     * 注册日期
     */
    private LocalDateTime registrationDate;

    /**
     * 注册资本
     */
    private Integer registrationCapital;

    /**
     * 拉勾网采集任务状态
     */
    @TableField("task_1")
    private Integer task1;

    /**
     * 天眼查企业行业采集状态
     */
    @TableField("task_2")
    private Integer task2;

    /**
     * 启信宝行业采集状态
     */
    @TableField("task_3")
    private Integer task3;

    /**
     * 企业百度搜索指数任务状态
     */
    @TableField("task_4")
    private Integer task4;

    /**
     * 企业360搜索指数任务状态
     */
    @TableField("task_5")
    private Integer task5;

    /**
     * 企业行业清洗任务状态1：待清洗2：清洗中3：清洗完成
     */
    @TableField("task_6")
    private Integer task6;
}
