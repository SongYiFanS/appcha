package cn.ijiami.common.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessagePageMapperDTO {
    private Integer messageType;
    private LocalDateTime beginDate;
    private LocalDateTime endDate;
}
