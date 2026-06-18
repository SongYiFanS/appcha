package cn.ijiami.appcha.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("app_version")
public class AppVersion implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用类型
     */
    @TableField("app_type")
    private String appType;

    /**
     * 应用版本
     */
    @TableField("app_version")
    private String appVersion;

    /**
     * 更新内容
     */
    @TableField("update_content")
    private String updateContent;

    /**
     * 下载url
     */
    @TableField("download_url")
    private String downloadUrl;

    /**
     * 用户创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @TableField("create_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    @TableField("update_time")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 用于比较大小
     */
    @TableField("build_code")
    private Long buildCode;

    /**
     * 用于强制更新
     */
    @TableField("force_update")
    private Integer forceUpdate;

    /**
     * 用于判断是否审批中，审批中禁止强制
     */
    @TableField("is_approving")
    private Integer isApproving;
}
