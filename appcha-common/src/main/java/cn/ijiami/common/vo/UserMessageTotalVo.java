package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class UserMessageTotalVo {
    @ApiModelProperty("消息总数")
    private Long messageTotal;
    @ApiModelProperty("订阅总数")
    private Long focusTotal;
}
