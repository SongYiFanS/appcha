package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.UniAppPushDTO;
import cn.ijiami.framework.common.response.BaseResponse;

public interface IUniAppPushService {


    BaseResponse<Boolean> pushMessage(UniAppPushDTO uniAppPushDTO);
}
