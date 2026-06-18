package cn.ijiami.common.dto;

import lombok.Data;

@Data
public class NoticeManagementUpdateDTO {
    /**
     * 系统通知状态 0:关闭 1:开启
     */
    private Integer systemNotificationStatus;
    /**
     * 异动监控状态 0:关闭 1:开启
     */
    private Integer abnormalTransactionMonitoringStatus;
    /**
     * 手机品牌
     */
    private String phoneBrand;
}
