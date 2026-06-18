package cn.ijiami.common.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessagePageVo {
    private Integer messageType;
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private String messageNote;
    private String messageTitle;
    /**
     * 消息跳转参数 (json 定义该消息跳转自定义参数)
     */
    private String messageVariable;
    //消息ID
    private Long messageId;
    //是否阅读
    private Integer readStatus;
}
