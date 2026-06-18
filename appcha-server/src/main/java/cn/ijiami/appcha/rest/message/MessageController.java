package cn.ijiami.appcha.rest.message;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.MessageDto;
import cn.ijiami.common.dto.MessageQueryDto;
import cn.ijiami.common.dto.MessageUpdateStatusDto;
import cn.ijiami.common.vo.MessageVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.MessageApiFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
@RestController
@RequestMapping("/message")
@Api(value = "/message",tags = {"消息控制器"})
public class MessageController {

    @Autowired
    private MessageApiFeign messageApiFeign;

    @ApiOperation(value = "查询消息信息", notes = "查询消息信息")
    @PostMapping(value = "/findMessageDetail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<MessageVo> findMessageDetail(@RequestBody MessageDto messageDto){
        return messageApiFeign.findMessageDetail(messageDto);
    }

    @ApiOperation(value = "保存消息信息", notes = "保存消息信息")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse save(@RequestBody MessageDto messageDto){
        return messageApiFeign.save(messageDto);
    }

    @ApiOperation(value = "更新消息信息（status 1=已读；4=删除）", notes = "更新消息信息（status 1=已读；4=删除）")
    @PostMapping(value = "/updateStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse updateStatus(@RequestBody MessageUpdateStatusDto messageDto){
        return BaseResponse.SUCCESS(messageApiFeign.updateStatus(messageDto));
    }

    @ApiOperation(value = "批量更新消息信息（status 1=已读；4=删除）", notes = "批量更新消息信息（status 1=已读；4=删除）")
    @PostMapping(value = "/updateBatchStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse updateBatchStatus(@RequestBody List<MessageUpdateStatusDto> messageDtoList){
        return BaseResponse.SUCCESS(messageApiFeign.updateBatchStatus(messageDtoList));
    }

    @ApiOperation(value = "更新消息信息为全部已读状态", notes = "更新消息信息为全部已读状态")
    @GetMapping(value = "/updateAllStatusRead")
    public BaseResponse updateAllStatusRead(){
        messageApiFeign.updateAllStatusRead();
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "查询消息分页列表", notes = "查询消息分页列表")
    @PostMapping(value = "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<MessageVo>> queryListPage(@RequestBody MessageQueryDto messageDto){
        return messageApiFeign.queryListPage(messageDto);
    }

    @ApiOperation(value = "查询用户消息总条数", notes = "查询用户消息总条数")
    @GetMapping(value = "/selectCount")
    public BaseResponse<Long> selectCount(){
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        return messageApiFeign.selectCount();
    }

}
