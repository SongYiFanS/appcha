package cn.ijiami.appcha.rest.focus;

import cn.ijiami.appcha.service.IUserAppFollowService;
import cn.ijiami.appcha.service.IUserCompanyFollowService;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.UserAppFollowQueryPageVo;
import cn.ijiami.common.vo.UserAppFollowQueryStatusVo;
import cn.ijiami.common.vo.UserCompanyFollowQueryVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 关注控制器
 */
@Slf4j
@RestController
@RequestMapping("/focus")
public class FocusController {

    @Resource
    IUserCompanyFollowService iUserCompanyFollowService;
    @Resource
    IUserAppFollowService iUserAppFollowService;

    @ApiOperation(value = "关注公司列表", notes = "关注公司列表")
    @PostMapping(value = "/company/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PageListResult<UserCompanyFollowQueryVo> queryListPage(@RequestBody UserCompanyFollowQueryDTO userCompanyFollowQueryDTO) {
        return iUserCompanyFollowService.queryListPage(userCompanyFollowQueryDTO);
    }


    @ApiOperation(value = "关注公司", notes = "关注公司")
    @PostMapping(value = "/company", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse company(@RequestBody UserCompanyFollowAddDTO userCompanyFollowAddDTO) {
        return iUserCompanyFollowService.focusCompany(userCompanyFollowAddDTO);
    }

    @ApiOperation(value = "关注公司状态", notes = "关注公司状态")
    @PostMapping(value = "/company/status", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse companyStatus(@RequestBody UserCompanyFollowAddDTO userCompanyFollowAddDTO) {
        return iUserCompanyFollowService.focusCompanyStatus(userCompanyFollowAddDTO);
    }

    @ApiOperation(value = "取消关注公司", notes = "取消关注公司")
    @PostMapping(value = "/company/cancel", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse cancelCompany(@RequestBody UserCompanyFollowCancelDTO userCompanyFollowCancelDTO) {
        return iUserCompanyFollowService.cancelCompany(userCompanyFollowCancelDTO);
    }

    @ApiOperation(value = "关注应用", notes = "关注应用")
    @PostMapping(value = "/app", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse app(@RequestBody UserAppFollowAddDTO userCompanyFollowAddDTO) {
        return iUserAppFollowService.focusApp(userCompanyFollowAddDTO);
    }

    @ApiOperation(value = "取消关注应用", notes = "取消关注应用")
    @PostMapping(value = "/app/cancel", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse cancelApp(@RequestBody UserAppFollowCancelDTO userAppFollowCancelDTO) {
        return iUserAppFollowService.cancelApp(userAppFollowCancelDTO);
    }

    @ApiOperation(value = "关注应用状态", notes = "关注应用状态")
    @PostMapping(value = "/app/status", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<UserAppFollowQueryStatusVo> companyStatus(@RequestBody UserAppFollowAddDTO userAppFollowAddDTO) {
        return iUserAppFollowService.focusAppStatus(userAppFollowAddDTO);
    }

    @ApiOperation(value = "关注应用列表", notes = "关注应用列表")
    @PostMapping(value = "/app/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PageListResult<UserAppFollowQueryPageVo> queryListPage(@RequestBody UserAppFollowQueryDTO userAppFollowQueryDTO) {
        return iUserAppFollowService.queryListPage(userAppFollowQueryDTO);
    }
}
