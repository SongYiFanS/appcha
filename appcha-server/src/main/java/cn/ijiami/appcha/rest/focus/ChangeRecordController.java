package cn.ijiami.appcha.rest.focus;

import cn.ijiami.appcha.service.IUserAppFollowService;
import cn.ijiami.appcha.service.IUserCompanyFollowService;
import cn.ijiami.common.dto.UserAppFollowChangePageDTO;
import cn.ijiami.common.dto.UserCompanyFollowChangePageDTO;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * 异动记录控制器
 */
@Slf4j
@RestController
@RequestMapping("/change-record")
public class ChangeRecordController {

    @Resource
    IUserCompanyFollowService iUserCompanyFollowService;
    @Resource
    IUserAppFollowService iUserAppFollowService;

    @ApiOperation(value = "公司指数异动记录--分页", notes = "公司指数异动记录--分页")
    @PostMapping(value = "/company/index/change-record/page", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PageListResult<FocusChangeRecordVO> companyIndexChangeRecordPage(@RequestBody UserCompanyFollowChangePageDTO userCompanyFollowChangeDTO){
        return iUserCompanyFollowService.companyIndexChangeRecord(userCompanyFollowChangeDTO);
    }


    @ApiOperation(value = "test", notes = "test")
    @GetMapping(value = "/test")
    public BaseResponse test(@RequestParam(value = "userId",required = false)Long userId,@RequestParam(value = "push",required = false)Boolean push){
        iUserCompanyFollowService.companyTaskTest(userId,push);
        return BaseResponse.OK();
    }



    @ApiOperation(value = "应用指数异动记录--分页", notes = "应用指数异动记录--分页")
    @PostMapping(value = "/app/index/change-record/page", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public PageListResult<FocusChangeRecordVO> companyIndexChangeRecordPage(@RequestBody UserAppFollowChangePageDTO userAppFollowChangePageDTO){
        return iUserAppFollowService.appIndexChangeRecord(userAppFollowChangePageDTO);
    }

    @ApiOperation(value = "test", notes = "test")
    @GetMapping(value = "/app/test")
    public BaseResponse appTest(@RequestParam(value = "userId",required = false)Long userId,@RequestParam(value = "push",required = false)Boolean push){
        iUserAppFollowService.appTaskTest(userId,push);
        return BaseResponse.OK();
    }
}
