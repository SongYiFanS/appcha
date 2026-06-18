package cn.ijiami.appcha.rest.user;

import cn.ijiami.auth.user.UserContext;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserReceiveVipDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OldNewUserVo;
import cn.ijiami.common.vo.UserVipVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserVipService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@Api(tags = {"用户VIP前端控制器"})
@RestController
@RequestMapping("/userVip")
public class UserVipController {

    @Autowired
    private IUserVipService userVipService;

    @ApiOperation(value = "添加用户vip", notes = "添加用户vip")
    @PostMapping(value = "/saveUserVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> saveUserVip(@RequestBody @Valid UserVipDTO userVipDTO) {
        userVipService.saveUserVip(userVipDTO);
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "用户免费领取vip", notes = "用户免费领取vip")
    @PostMapping(value = "/userReceiveVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> userReceiveVip(@RequestBody @Valid UserReceiveVipDTO userReceiveVipDTO){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        userReceiveVipDTO.setUserId(userId);
        BaseResponse<Boolean> response = userVipService.userReceiveVip(userReceiveVipDTO);
        return response;
    }

    @ApiOperation(value = "老用户领取会员列表", notes = "老用户领取会员列表")
    @GetMapping(value = "/oldUserReceiveVipList")
    public BaseResponse<List<OldNewUserVo>> oldUserReceiveVipList(){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        BaseResponse<List<OldNewUserVo>> response = userVipService.oldUserReceiveVipList(userId);
        return response;
    }


    @ApiOperation(value = "检查是否是vip", notes = "检查是否是vip")
    @GetMapping(value = "/checkUserVip/{userId}")
    public BaseResponse<Boolean> checkUserVip(@PathVariable Long userId){
        return userVipService.checkUserVip(userId);
    }

    @ApiOperation(value = "获取用户vip详情", notes = "获取用户vip详情")
    @GetMapping(value = "/getUserUserVipDetail")
    public BaseResponse<UserVipVo> getUserUserVipDetail(){
        UserContext userContext = UserContextHolder.getUserContext();
        return userVipService.getUserUserVipDetail(userContext.getUserId());
    }
}
