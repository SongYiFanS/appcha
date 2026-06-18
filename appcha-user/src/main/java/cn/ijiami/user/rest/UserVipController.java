package cn.ijiami.user.rest;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserReceiveVipDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OldNewUserVo;
import cn.ijiami.common.vo.UserVipVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.OldNewUser;
import cn.ijiami.user.service.IUserVipService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户vip前端控制器
 */
@Api(tags = {"用户vip前端控制器"})
@RestController
@RequestMapping("/userVip")
@Slf4j
public class UserVipController {

    @Autowired
    private IUserVipService userVipService;

    @ApiOperation(value = "添加用户vip", notes = "添加用户vip")
    @PostMapping(value = "/saveUserVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> saveUserVip(@RequestBody @Valid UserVipDTO userVipDTO) {
        userVipService.saveUserVip(userVipDTO);
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "修改用户为非vip", notes = "修改用户为非vip")
    @GetMapping(value = "/updateUserVip/{userId}")
    public BaseResponse<Boolean> updateUserVip(@RequestBody @Valid Long userId) {
        userVipService.updateUserVip(userId);
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "添加ios用户vip", notes = "添加ios用户vip")
    @PostMapping(value = "/saveIosUserVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> saveIosUserVip(@RequestBody @Valid UserVipDTO userVipDTO) {
        userVipService.saveIosUserVip(userVipDTO);
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "用户免费领取vip", notes = "用户免费领取vip")
    @PostMapping(value = "/userReceiveVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> userReceiveVip(@RequestBody @Valid UserReceiveVipDTO userReceiveVipDTO){
        Boolean flag = userVipService.userReceiveVip(userReceiveVipDTO);
        return BaseResponse.SUCCESS(flag);
    }

    @ApiOperation(value = "老用户领取会员列表", notes = "老用户领取会员列表")
    @GetMapping(value = "/oldUserReceiveVipList/{userId}")
    public BaseResponse<List<OldNewUserVo>> oldUserReceiveVipList(@PathVariable Long userId){
        List<OldNewUserVo> oldNewUserList = userVipService.oldUserReceiveVipList(userId);
        return BaseResponse.SUCCESS(oldNewUserList);
    }

    @ApiOperation(value = "检查是否是vip", notes = "检查是否是vip")
    @GetMapping(value = "/checkUserVip/{userId}")
    public BaseResponse<Boolean> checkUserVip(@PathVariable Long userId){
        return userVipService.checkUserVip(userId);
    }

    @ApiOperation(value = "获取用户vip详情", notes = "获取用户vip详情")
    @GetMapping(value = "/getUserUserVipDetail/{userId}")
    public BaseResponse<UserVipVo> getUserUserVipDetail(@PathVariable Long userId){
        return userVipService.getUserUserVipDetail(userId);
    }
}
