package cn.ijiami.appcha.service;

import cn.ijiami.appcha.entity.MessageRecord;
import cn.ijiami.common.dto.MessageAddDTO;
import cn.ijiami.common.dto.MessagePageDTO;
import cn.ijiami.common.dto.MessageReadDTO;
import cn.ijiami.common.vo.MessagePageVo;
import cn.ijiami.common.vo.UserMessageTotalVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import com.alibaba.fastjson.JSONArray;

public interface IMessageRecordService {

    BaseResponse<UserMessageTotalVo> unreadTotal();

    BaseResponse<Long> read(MessageReadDTO messageReadDTO);

    BaseResponse<JSONArray> conditionList();

    PageListResult<MessagePageVo> pageList(MessagePageDTO messagePageDTO);

    BaseResponse<MessageRecord> addMessage(MessageAddDTO messageAddDTO);


}
