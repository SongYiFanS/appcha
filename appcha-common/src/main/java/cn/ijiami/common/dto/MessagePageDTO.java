package cn.ijiami.common.dto;

import cn.ijiami.framework.common.pager.Pager;
import lombok.Data;

@Data
public class MessagePageDTO extends Pager {
    //消息类型 1:系统消息 2:订阅消息 3:报告消息
    private int messageType;
    private int dateScope=-1;
}
