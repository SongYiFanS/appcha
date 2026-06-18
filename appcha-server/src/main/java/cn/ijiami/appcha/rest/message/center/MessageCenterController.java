package cn.ijiami.appcha.rest.message.center;

import cn.ijiami.appcha.service.IMessageRecordService;
import cn.ijiami.appcha.service.IUniAppPushService;
import cn.ijiami.common.dto.MessagePageDTO;
import cn.ijiami.common.dto.MessageReadDTO;
import cn.ijiami.common.dto.UniAppPushDTO;
import cn.ijiami.common.vo.MessagePageVo;
import cn.ijiami.common.vo.UserMessageTotalVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import com.alibaba.fastjson.JSONArray;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/message-center")
@Api(value = "/message-center", tags = {"消息中心服务接口"})
public class MessageCenterController {

    @Resource
    IMessageRecordService iMessageRecordService;

    @Resource
    IUniAppPushService iUniAppPushService;

    @ApiOperation(value = "用户未读消息统计", notes = "用户未读消息统计")
    @GetMapping(value = "/unread/total")
    BaseResponse<UserMessageTotalVo> unreadTotal() {
        return iMessageRecordService.unreadTotal();
    }


    @ApiOperation(value = "消息中心 条件列表", notes = "消息中心 条件列表")
    @GetMapping(value = "/condition/list")
    BaseResponse<JSONArray> conditionList() {
        return iMessageRecordService.conditionList();
    }

    @ApiOperation(value = "消息列表", notes = "消息列表")
    @PostMapping(value = "/page/list")
    PageListResult<MessagePageVo> pageList(@RequestBody MessagePageDTO messagePageDTO) {
        return iMessageRecordService.pageList(messagePageDTO);
    }

    //阅读消息
    @ApiOperation(value = "阅读消息", notes = "阅读消息")
    @PostMapping(value = "/read")
    BaseResponse<Long> read(@RequestBody MessageReadDTO messageReadDTO) {
        return iMessageRecordService.read(messageReadDTO);
    }

    @ApiOperation(value = "消息推送", notes = "消息推送")
    @PostMapping(value = "/push/message")
    BaseResponse<Boolean> pushMessage(@RequestBody UniAppPushDTO uniAppPushDTO) {
        return iUniAppPushService.pushMessage(uniAppPushDTO);
    }

}
