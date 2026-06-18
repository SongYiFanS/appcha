package cn.ijiami.appcha.rest.user;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.request.*;
import cn.ijiami.common.response.SaTokenInfoResponse;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserUniAppService;
import cn.ijiami.user.openfeign.UserApiFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 用户（用户端）服务接口
 *
 * @author wutao
 * @date 2023/4/28 11:40
 */
@Slf4j
@RestController
@RequestMapping("/user")
@Api(value = "/user",tags = {"用户（用户端）服务接口"})
public class UserController {

    @Autowired
    private UserApiFeign userApiFeign;
    @Autowired
    private IUserUniAppService iUserUniAppService;

    @ApiOperation(value = "注册", notes = "注册")
    @PostMapping("/register")
    public BaseResponse<SaTokenInfoResponse> register(@Valid @RequestBody RegisterRequest registerRequestVo,
                                                      HttpServletRequest request){
        String referer = request.getHeader("Referer");
        log.info("注册register接口，referer信息：{}",referer);
        if (referer != null && referer.contains("bd_vid")) {
            registerRequestVo.setReferer(referer);
        }
        return userApiFeign.register(registerRequestVo);
    }

    @ApiOperation(value = "登录", notes = "登录")
    @PostMapping("/login")
    public BaseResponse<SaTokenInfoResponse> login(@Valid @RequestBody LoginRequest loginRequestVo){
        return userApiFeign.login(loginRequestVo);
    }

    @ApiOperation(value = "手机端登录注册", notes = "手机端登录注册")
    @PostMapping("/app/login")
    public BaseResponse<SaTokenInfoResponse> appLogin(@Valid @RequestBody AppLoginRequest appLoginRequest,
                                                      HttpServletRequest request){
        String referer = request.getHeader("Referer");
        log.info("手机端登录注册接口，referer信息：{}",referer);
        if (referer != null && referer.contains("bd_vid")) {
            appLoginRequest.setReferer(referer);
        }
        return userApiFeign.appLogin(appLoginRequest);
    }

    @ApiOperation(value = "退出登录", notes = "退出登录")
    @PostMapping("/logout")
    public BaseResponse logout(){
        return userApiFeign.logout();
    }


    @ApiOperation(value = "注销登录", notes = "注销登录")
    @GetMapping("/logoff")
    public BaseResponse logoff(){
        Long userId = UserContextHolder.getUserId();
        if(userId == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        return userApiFeign.logoff(userId);
    }

    /**
     * 找回密码/修改密码
     * @param changePasswordRequest
     * @return
     */
    @ApiOperation(value = "找回密码/修改密码", notes = "找回密码/修改密码")
    @PostMapping(value = "/changePassword")
    public BaseResponse changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest){
        return userApiFeign.changePassword(changePasswordRequest);
    }

    /**
     * 找回密码/忘记密码
     * @param changePasswordRequest
     * @return
     */
    @ApiOperation(value = "找回密码/忘记密码", notes = "找回密码/忘记密码")
    @PostMapping(value = "/forgetPassword")
    public BaseResponse forgetPassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest){
        return userApiFeign.forgetPassword(changePasswordRequest);
    }

    /**
     * 找回密码/修改密码
     * @param changeMobileRequest
     * @return
     */
    @ApiOperation(value = "更改绑定手机", notes = "更改绑定手机")
    @PostMapping(value = "/changeMobile")
    public BaseResponse changeMobile(@Valid @RequestBody ChangeMobileRequest changeMobileRequest){
        return userApiFeign.changeMobile(changeMobileRequest);
    }

    /**
     * 手机号是否已注册
     * @param mobile
     * @return
     */
    @ApiOperation(value = "手机号是否可以注册", notes = "手机号是否可以注册")
    @GetMapping(value = "/checkMobile/{mobile}")
    public BaseResponse<Boolean> checkMobile(@PathVariable String mobile){
        return userApiFeign.checkMobile(mobile);
    }


}
