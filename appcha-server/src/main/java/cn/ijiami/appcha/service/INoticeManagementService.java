package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.NoticeManagementDTO;
import cn.ijiami.common.dto.NoticeManagementUpdateDTO;
import cn.ijiami.common.vo.NoticeManagementVo;
import cn.ijiami.framework.common.response.BaseResponse;

public interface INoticeManagementService {

    BaseResponse<NoticeManagementVo> getNoticeManagement(NoticeManagementDTO noticeManagementDTO);

    BaseResponse<Boolean> updateSettings(NoticeManagementUpdateDTO noticeManagementUpdateDTO);
}
