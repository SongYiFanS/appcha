package cn.ijiami.user.rest;

import cn.ijiami.common.dto.UserLoginLogQueryDto;
import cn.ijiami.common.vo.UserLoginLogVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.IUserLoginLogService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 客户登录日志管理接口controller
 *
 * @author penghairong
 * @data 2023-03-17
 */
@Slf4j
@RestController
@RequestMapping("/userLoginLog")
@Api(value = "/userLoginLog",tags = {"客户登录日志管理接口"})
public class UserLoginLogController {

    @Autowired
    private IUserLoginLogService userLoginLogService;

    @ApiOperation(value = "查询客户登录记录分页列表", notes = "查询客户登录记录分页列表")
    @PostMapping(value = "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<UserLoginLogVo>> queryListPage(@RequestBody UserLoginLogQueryDto userLoginLogQueryDto){
        return userLoginLogService.queryListPage(userLoginLogQueryDto);
    }

    @ApiOperation(value = "查询客户是否为当天第一次登录(true:是；false：否)", notes = "查询客户是否为当天第一次登录(true:是；false：否)")
    @GetMapping(value = "/queryUserLogFrist")
    public BaseResponse<Boolean> queryUserLogFrist(){
        return userLoginLogService.queryUserLogFrist();
    }

}
