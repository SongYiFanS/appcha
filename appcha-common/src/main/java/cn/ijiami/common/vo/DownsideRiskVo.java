package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 企业下app负面风险
 */
@Data
@ApiModel(value = "DownsideRiskVo", description = "负面风险vo")
public class DownsideRiskVo implements Serializable {

    @ApiModelProperty("应用id")
    private String appId;

    @ApiModelProperty("数据来源")
    private String dataSource;

    @ApiModelProperty("应用名称")
    private String appName;

    @ApiModelProperty("负面内容")
    private String content;

    @ApiModelProperty("发布时间")
    private String publishTime;
}
