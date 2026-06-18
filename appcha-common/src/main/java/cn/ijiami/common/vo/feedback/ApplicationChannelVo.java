package cn.ijiami.common.vo.feedback;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ApplicationChannelVo {
    @ApiModelProperty(value = "渠道id")
    private String channelId;
    @ApiModelProperty(value = "渠道名称")
    private String channelName;
    @ApiModelProperty("1-Android 2-iOS")
    private Integer channelType;
}
