package cn.ijiami.pay.service;


import cn.ijiami.pay.entity.PayOrder;

/**
 * @author cyl
 * @title: NoticeThirdPartyBizLocalService
 * @projectName
 * @description: 支付完成通知第三方业务
 * @date 2023年3月31日 17:07:30
 */
public interface NoticeThirdPartyBizLocalService {

    /**
    　* @description: 更新通知业务
    　* @param ${tags} 
    　* @author cyl
    　* @date 2023年3月31日 17:07:34
    */
    void updateNoticeThirdParty(PayOrder payOrder);
}
