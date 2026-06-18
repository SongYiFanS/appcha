package cn.ijiami.common.vo;

import cn.ijiami.common.enums.ChangeTypeEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FocusChangeRecordVO {
    @ApiModelProperty("通知时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime noticeTime;
    @ApiModelProperty("通知内容")
    private String notice;
    @ApiModelProperty("阅读状态 0:未读 1:已读")
    private Integer readStatus;
    @ApiModelProperty("记录ID")
    private Long recordId;
    @ApiModelProperty("异动类型")
    private ChangeTypeEnum changeType=ChangeTypeEnum.INDEX;
}
