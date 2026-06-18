package cn.ijiami.common.vo;

import lombok.Data;

@Data
public class NoticeManagementVo {
    /**
     * 系统通知状态 0:关闭 1:开启
     */
    private Integer systemNotificationStatus;
    /**
     * 异动监控状态 0:关闭 1:开启
     */
    private Integer abnormalTransactionMonitoringStatus;
}
