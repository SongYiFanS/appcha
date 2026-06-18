package cn.ijiami.pay.service;

import cn.ijiami.common.dto.EventPushDTO;
import cn.ijiami.framework.common.response.BaseResponse;

/**
 * rocketmq接口
 * @author dzy
 */
public interface IRocketPushService {
    <T> BaseResponse eventPush(EventPushDTO<T> eventPushDTO);
}
