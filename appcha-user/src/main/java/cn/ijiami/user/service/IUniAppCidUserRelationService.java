package cn.ijiami.user.service;

import cn.ijiami.common.dto.push.UniAppCidDTO;
import cn.ijiami.common.dto.push.UniAppUserCidDTO;
import cn.ijiami.framework.common.response.BaseResponse;

import java.util.List;

public interface IUniAppCidUserRelationService {
    BaseResponse sava(UniAppCidDTO uniAppCidDTO);

    void bindUser(UniAppUserCidDTO uniAppUserCidDTO);

    void unbindUser(UniAppUserCidDTO uniAppUserCidDTO);

    BaseResponse<List<String>> queryUidByUser(Long userId,Integer messageType);
}
