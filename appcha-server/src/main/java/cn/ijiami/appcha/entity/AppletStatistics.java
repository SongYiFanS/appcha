package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author syf
 * @date 2025-6-3 10:00
 */
@Data
@TableName(value = "applet_statistics")
@ApiModel(value = "applet_statistics", description = "小程序榜单实体")
@JsonInclude(value = JsonInclude.Include.NON_NULL)
public class AppletStatistics {

    private static final long serialVersionUID = 1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty(value = "ID")
    private Long id;

    @TableField(value = "industry_type")
    @ApiModelProperty(value = "行业分类")
    private Integer industryType;

    @TableField(value = "company_name")
    @ApiModelProperty(value = "公司名称")
    private String companyName;

    @TableField(value = "app_id")
    @ApiModelProperty(value = "应用ID")
    private String appId;

    @TableField(value = "app_name")
    @ApiModelProperty(value = "应用名称")
    private String appName;

    @TableField(value = "year")
    @ApiModelProperty(value = "年")
    private Integer year;

    @TableField(value = "month")
    @ApiModelProperty(value = "月")
    private Integer month;

    @TableField(value = "download_count")
    @ApiModelProperty(value = "下载量")
    private Long downloadCount;

    @TableField(value = "description")
    @ApiModelProperty(value = "描述")
    private String description;

    @TableField(value = "rank_type")
    @ApiModelProperty(value = "榜单类型（1：新星榜，2：下载榜）")
    private String rankType;

    private String releaseDate;

    @TableField(value = "app_icon")
    @ApiModelProperty(value = "应用图标")
    private String appIcon;
    @TableField(value = "comment_info")
    @ApiModelProperty(value = "应用图标")
    private Long commentInfo;
    @TableField(value = "comment_score")
    @ApiModelProperty(value = "应用图标")
    private Double commentScore;

}
