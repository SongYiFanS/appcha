package cn.ijiami.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AppSearchCountVo {

    @ApiModelProperty("全部数")
    private Long allCount;

    @ApiModelProperty("正常数")
    private Long normalCount;

    @ApiModelProperty("异常数")
    private Long exceptionCount;
}
