package cn.ijiami.appcha.rest.message.center;

import cn.ijiami.appcha.service.INoticeManagementService;
import cn.ijiami.common.dto.NoticeManagementDTO;
import cn.ijiami.common.dto.NoticeManagementUpdateDTO;
import cn.ijiami.common.vo.NoticeManagementVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Slf4j
@RestController
@RequestMapping("/notice-management")
@Api(value = "/notice-management", tags = {"通知管理"})
public class NoticeManagementController {

    @Resource
    INoticeManagementService iNoticeManagementService;

    @ApiOperation(value = "用户通知管理", notes = "用户通知管理")
    @PostMapping(value = "/settings/get")
    BaseResponse<NoticeManagementVo> settingsGet(@RequestBody NoticeManagementDTO noticeManagementDTO) {
        return iNoticeManagementService.getNoticeManagement(noticeManagementDTO);
    }

    @ApiOperation(value = "用户通知管理--修改", notes = "用户通知管理--修改")
    @PostMapping(value = "/settings/update")
    BaseResponse<Boolean> updateSettings(@RequestBody NoticeManagementUpdateDTO noticeManagementUpdateDTO) {
        return iNoticeManagementService.updateSettings(noticeManagementUpdateDTO);
    }

}
