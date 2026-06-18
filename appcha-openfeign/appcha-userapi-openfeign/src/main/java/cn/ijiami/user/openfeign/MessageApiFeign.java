package cn.ijiami.user.openfeign;

import cn.ijiami.common.dto.MessageDto;
import cn.ijiami.common.dto.MessageQueryDto;
import cn.ijiami.common.dto.MessageUpdateStatusDto;
import cn.ijiami.common.dto.SendShortMessageByUserIdDto;
import cn.ijiami.common.vo.MessageVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 消息Feign
 *
 * @author penghairong
 * @data 2023-04-17
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface MessageApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/message";
    /**
     * 查询消息信息
     * @param message
     * @return BaseResponse<MessageVo>
     */
    @ApiOperation(value = "查询消息信息")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/findMessageDetail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<MessageVo> findMessageDetail(@RequestBody MessageDto message);

    /**
     * 保存消息信息
     * @param messageDto
     * @return BaseResponse
     */
    @ApiOperation(value = "保存消息信息")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse save(@RequestBody MessageDto messageDto);

    /**
     * 更新消息状态（status 1=已读；4=删除）
     * @param messageDto
     * @return BaseResponse
     */
    @ApiOperation(value = "更新消息状态（status 1=已读；4=删除）")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/updateStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse updateStatus(@RequestBody MessageUpdateStatusDto messageDto);

    /**
     * 批量更新消息状态（status 1=已读；4=删除）
     * @param messageDtoList
     * @return BaseResponse
     */
    @ApiOperation(value = "批量更新消息状态（status 1=已读；4=删除）")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/updateBatchStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse updateBatchStatus(@RequestBody List<MessageUpdateStatusDto> messageDtoList);

    /**
     * 更新消息信息为全部已读状态
     * @return BaseResponse
     */
    @ApiOperation(value = "更新消息信息为全部已读状态")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/updateAllStatusRead")
    BaseResponse updateAllStatusRead();

    /**
     * 查询用户消息分页列表
     * @param messageDto
     * @return BaseResponse<CommonPageInfo<MessageVo>>
     */
    @ApiOperation(value = "查询用户消息分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<MessageVo>> queryListPage(@RequestBody MessageQueryDto messageDto);

    /**
     * 查询用户消息总条数
     * @return BaseResponse<Long>
     */
    @ApiOperation(value = "查询用户消息总条数")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +  "/selectCount")
    BaseResponse<Long> selectCount();

    @ApiOperation(value = "基于用户发短信", notes = "基于用户发短信")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/send_msg_by_userId")
    BaseResponse<Boolean> sendShortMessageByUserId(@RequestBody SendShortMessageByUserIdDto sendShortMessageByUserIdDto);

}
