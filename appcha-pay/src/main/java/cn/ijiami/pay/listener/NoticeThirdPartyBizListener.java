package cn.ijiami.pay.listener;

import cn.ijiami.pay.listener.event.NoticeThirdPartyBizEvent;
import cn.ijiami.pay.service.NoticeThirdPartyBizLocalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * @author cyl
 * @title: NoticeThirdPartyBizListener
 * @projectName
 * @description: TODO
 * @date 2023年3月31日 17:07:44
 */
@Slf4j
@Component
public class NoticeThirdPartyBizListener {

    @Autowired
    private NoticeThirdPartyBizLocalService noticeThirdPartyBizLocalService;

    @Async("noticeThirdPartyBizExecutor")
    @TransactionalEventListener()
    public void notice(NoticeThirdPartyBizEvent noticeThirdPartyBizEvent){
        noticeThirdPartyBizLocalService.updateNoticeThirdParty(noticeThirdPartyBizEvent.getPayOrder());
    }
}
