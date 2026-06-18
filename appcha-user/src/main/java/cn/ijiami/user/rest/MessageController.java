package cn.ijiami.user.rest;

import cn.ijiami.common.dto.MessageDto;
import cn.ijiami.common.dto.MessageQueryDto;
import cn.ijiami.common.dto.MessageUpdateStatusDto;
import cn.ijiami.common.dto.SendShortMessageByUserIdDto;
import cn.ijiami.common.vo.MessageVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.IMessageService;
import cn.ijiami.user.service.IUserAccountService;
import cn.ijiami.user.util.sms.FeigeYunSmsUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息controller
 *
 * @author penghairong
 * @data 2023-03-23
 */
@Slf4j
@RestController
@RequestMapping("/message")
@Api(value = "/message", tags = {"消息接口"})
public class MessageController {

    @Autowired
    private IMessageService messageService;

    @Autowired
    private IUserAccountService userAccountService;

    @Autowired
    private FeigeYunSmsUtil feigeYunSmsUtil;

    @ApiOperation(value = "查询消息信息", notes = "查询消息信息")
    @PostMapping(value = "/findMessageDetail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<MessageVo> findMessageDetail(@RequestBody MessageDto messageDto) {
        return messageService.findMessageDetail(messageDto);
    }

    @ApiOperation(value = "保存消息信息", notes = "保存消息信息")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse save(@RequestBody MessageDto messageDto) {
        return messageService.save(messageDto);
    }

    @ApiOperation(value = "更新消息信息（status 1=已读；4=删除）", notes = "更新消息信息（status 1=已读；4=删除）")
    @PostMapping(value = "/updateStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse updateStatus(@RequestBody MessageUpdateStatusDto messageDto) {
        return messageService.updateStatus(messageDto);
    }

    @ApiOperation(value = "批量更新消息信息（status 1=已读；4=删除）", notes = "批量更新消息信息（status 1=已读；4=删除）")
    @PostMapping(value = "/updateBatchStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse updateBatchStatus(@RequestBody List<MessageUpdateStatusDto> messageDtoList) {
        return messageService.updateBatchStatus(messageDtoList);
    }

    @ApiOperation(value = "更新消息信息为全部已读状态", notes = "更新消息信息为全部已读状态")
    @GetMapping(value = "/updateAllStatusRead")
    public BaseResponse<Boolean> updateAllStatusRead() {
        return messageService.updateAllStatusRead();
    }

    @ApiOperation(value = "查询消息分页列表", notes = "查询消息分页列表")
    @PostMapping(value = "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<MessageVo>> queryListPage(@RequestBody MessageQueryDto messageDto) {
        return messageService.queryListPage(messageDto);
    }

    @ApiOperation(value = "查询用户消息总条数", notes = "查询用户消息总条数")
    @GetMapping(value = "/selectCount")
    public BaseResponse<Long> selectCount() {
        return messageService.selectCount();
    }

    @ApiOperation(value = "基于用户发短信", notes = "基于用户发短信")
    @PostMapping(value = "/send_msg_by_userId")
    public BaseResponse<Boolean> sendShortMessageByUserId(@RequestBody SendShortMessageByUserIdDto sendShortMessageByUserIdDto) {
        String mobile = userAccountService.getMobileByUserId(sendShortMessageByUserIdDto.getUserId());
        feigeYunSmsUtil.sendAiReportMsg(mobile, sendShortMessageByUserIdDto.getMsg(), sendShortMessageByUserIdDto.getTemplateId());
        return BaseResponse.SUCCESS(Boolean.TRUE);
    }

    @ApiOperation(value = "飞鸽短信回调", notes = "飞鸽的短信回调")
    @PostMapping(value = "/notify_fg_msg")
    public BaseResponse<Void> fgShortMessageNotify(@RequestBody JSONObject data) {
        return null;
    }



}
