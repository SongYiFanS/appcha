package cn.ijiami.user.rest;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.ijiami.common.request.*;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.ICommonService;
import cn.ijiami.user.service.IUserAccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 用户服务接口
 * @author wutao
 * @date 2023/3/24 10:27
 */
@RestController
@RequestMapping("/user")
@Api(value = "/user",tags = {"用户服务接口"})
public class UserController {

    @Autowired
    private IUserAccountService userService;
    @Autowired
    private ICommonService commonService;

    @ApiOperation(value = "注册", notes = "注册")
    @PostMapping("/register")
    public BaseResponse<SaTokenInfo> register(@Valid @RequestBody RegisterRequest registerRequestVo){
        return userService.register(registerRequestVo);
    }

    @ApiOperation(value = "登录", notes = "登录")
    @PostMapping("/login")
    public BaseResponse<SaTokenInfo> login(@Valid @RequestBody LoginRequest loginRequestVo){
        return userService.login(loginRequestVo);
    }

    @ApiOperation(value = "登录", notes = "登录")
    @PostMapping("/app/login")
    public BaseResponse<SaTokenInfo> appLogin(@Valid @RequestBody AppLoginRequest appLoginRequest){
        return userService.appLogin(appLoginRequest);
    }

    @ApiOperation(value = "注销登录", notes = "注销登录")
    @PostMapping("/logout")
    public BaseResponse logout(HttpServletRequest request){
        return commonService.logout(request);
    }



    @ApiOperation(value = "注销登录", notes = "注销登录")
    @PostMapping("/logoff/{userId}")
    public BaseResponse logoff(@PathVariable Long userId){
        return userService.logoff(userId);
    }

    /**
     * 找回密码/修改密码
     * @param changePasswordRequest
     * @return
     */
    @ApiOperation(value = "找回密码/修改密码", notes = "找回密码/修改密码")
    @PostMapping(value = "/changePassword")
    public BaseResponse changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest){
        return userService.changePassword(changePasswordRequest);
    }

    /**
     * 找回密码/忘记密码
     * @param changePasswordRequest
     * @return
     */
    @ApiOperation(value = "找回密码/忘记密码", notes = "找回密码/忘记密码")
    @PostMapping(value = "/forgetPassword")
    public BaseResponse forgetPassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest){
        return userService.changePassword(changePasswordRequest);
    }

    /**
     * 找回密码/修改密码
     * @param changeMobileRequest
     * @return
     */
    @ApiOperation(value = "更改绑定手机", notes = "更改绑定手机")
    @PostMapping(value = "/changeMobile")
    public BaseResponse changeMobile(@Valid @RequestBody ChangeMobileRequest changeMobileRequest){
        return userService.changeMobile(changeMobileRequest);
    }

    /**
     * 手机号是否已注册
     * @param mobile
     * @return
     */
    @ApiOperation(value = "手机号是否可以注册", notes = "手机号是否可以注册")
    @GetMapping(value = "/checkMobile/{mobile}")
    public BaseResponse<Boolean> checkMobile(@PathVariable String mobile){
        return BaseResponse.SUCCESS(userService.checkMobileAccount(mobile));
    }

}
