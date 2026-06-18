package cn.ijiami.user.service;

import cn.ijiami.common.dto.MessageDto;
import cn.ijiami.common.dto.MessageQueryDto;
import cn.ijiami.common.dto.MessageUpdateStatusDto;
import cn.ijiami.common.vo.MessageVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import com.alibaba.fastjson.JSONObject;
import java.util.List;

/**
 * 消息service
 *
 * @author penghairong
 * @data 2023-03-23
 */
public interface IMessageService {

    /**
     * 查询消息详情
     * @param message
     * @return BaseResponse<MessageVo>
     */
    BaseResponse<MessageVo> findMessageDetail(MessageDto message);

    /**
     * 保存
     * @param messageDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> save(MessageDto messageDto);

    /**
     * 更新消息状态
     * @param messageDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> updateStatus(MessageUpdateStatusDto messageDto);

    /**
     * 批量更新消息状态
     * @param messageDtoList
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> updateBatchStatus(List<MessageUpdateStatusDto> messageDtoList);

    /**
     * 更新消息信息为全部已读状态
     * @return seResponse<Boolean>
     */
    BaseResponse<Boolean> updateAllStatusRead();

    /**
     * 查询列表
     * @param messageDto
     * @return BaseResponse<CommonPageInfo<MessageVo>>
     */
    BaseResponse<CommonPageInfo<MessageVo>> queryListPage(MessageQueryDto messageDto);

    /**
     * 查询消息总条数
     * @return BaseResponse<Long>
     */
    BaseResponse<Long> selectCount();

    void fgShortMessageNotify(JSONObject data);

}