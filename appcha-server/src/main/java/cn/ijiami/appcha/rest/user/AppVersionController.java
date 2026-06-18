package cn.ijiami.appcha.rest.user;

import cn.ijiami.appcha.service.AppVersionService;
import cn.ijiami.common.vo.AppVersionVO;
import io.swagger.annotations.ApiOperation;
import cn.ijiami.framework.common.response.BaseResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * @author dzy
 * 应用版本号管理
 */
@RestController
@RequestMapping("/api/version")
public class AppVersionController {

    @Autowired
    private AppVersionService appVersionService;

    @ApiOperation(value = "查询应用最新版本", notes = "查询应用最新版本")
    @GetMapping(value = "/getAppVersion")
    public BaseResponse<AppVersionVO> getAppVersion(String appType){
        try{
            AppVersionVO appVersionVO = appVersionService.getAppVersion(appType);
            return BaseResponse.SUCCESS(appVersionVO);
        }catch (Exception e){
            return BaseResponse.FAIL("查询应用最新版本失败！");
        }
    }

}
