package cn.ijiami.common.vo.appdetails;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author syf
 * @date 2026-3-3 10:49
 */

@Data
public class AppChannelVo {

    @ApiModelProperty("渠道id")
    private String channelId;

    @ApiModelProperty("渠道名称")
    private String channelName;

    @ApiModelProperty("下载数")
    private Long downCount;

    @ApiModelProperty("口碑评分")
    private String reputationScore;

    @ApiModelProperty("近一年更新次数")
    private Long updateNumber;

    @ApiModelProperty("应用包大小")
    private String packageSize;

    @ApiModelProperty("包名")
    private String packageName;

    @ApiModelProperty("渠道url状态")
    private String channelUrlStatus;

    @ApiModelProperty("渠道创建时间")
    private String channelCreateTime;

    @ApiModelProperty("渠道应用最新版本")
    private String latestVersion;

    @ApiModelProperty("发布时间")
    private String firstPublishTime;

    @ApiModelProperty("更新日期")
    private String latestPublishTime;

    @ApiModelProperty("价格")
    private String price;

    @ApiModelProperty("开发者")
    private String developer;

    @ApiModelProperty("运营者")
    private String operator;
}
