package cn.ijiami.pay.listener.event;

import cn.ijiami.pay.entity.PayOrder;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

/**
 * @author cyl
 * @title: NoticeThirdPartyBizEvent
 * @projectName 
 * @description: 通知第三方业务事件
 * @date 2023年3月31日 17:07:52
 */
@Getter
public class NoticeThirdPartyBizEvent extends ApplicationEvent {

    private PayOrder payOrder;

    public NoticeThirdPartyBizEvent(Object source, PayOrder payOrder) {
        super(source);
        this.payOrder = payOrder;
    }
}
