package cn.ijiami.appcha.entity.armp;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author syf
 * @date 2026-3-13 15:20
 */

@Data
@TableName(value = "zy_masp_mcp")
@ApiModel(value = "MCPInfo", description = "mcp市场实体")
public class MCPInfo {

    @TableId(value = "id")
    @ApiModelProperty(value = "主键ID", example = "1")
    private String id;

    @TableField(value = "mcp_id")
    @ApiModelProperty(value = "MCP编号", example = "MCP001")
    private String mcpId;

    @TableField(value = "logo_url")
    @ApiModelProperty(value = "logo地址", example = "https://example.com/logo.png")
    private String logoUrl;

    @TableField(value = "mcp_name")
    @ApiModelProperty(value = "MCP名称", example = "智能推荐MCP")
    private String mcpName;

    @TableField(value = "mcp_developer")
    @ApiModelProperty(value = "开发者", example = "某某科技有限公司")
    private String mcpDeveloper;

    @TableField(value = "mcp_publish_date")
    @ApiModelProperty(value = "发布时间", example = "2025-03-13 10:00:00")
    private Date mcpPublishDate;

    @TableField(value = "mcp_collect_num")
    @ApiModelProperty(value = "收藏数量", example = "100")
    private Integer mcpCollectNum;

    @TableField(value = "mcp_used_num")
    @ApiModelProperty(value = "调用次数", example = "100")
    private Integer mcpUsedNum;

    @TableField(value = "mcp_label")
    @ApiModelProperty(value = "标签", example = "AI,推荐")
    private String mcpLabel;

    @TableField(value = "mcp_description")
    @ApiModelProperty(value = "描述", example = "MCP描述内容")
    private String mcpDescription;

    @TableField(value = "mcp_content")
    @ApiModelProperty(value = "详细内容", example = "详细介绍内容")
    private String mcpContent;

    @TableField(value = "mcp_url")
    @ApiModelProperty(value = "链接地址", example = "https://example.com")
    private String mcpUrl;

}
