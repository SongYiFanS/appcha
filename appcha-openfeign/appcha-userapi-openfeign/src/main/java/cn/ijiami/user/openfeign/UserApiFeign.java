package cn.ijiami.user.openfeign;

import cn.ijiami.common.request.*;
import cn.ijiami.common.response.SaTokenInfoResponse;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 用户服务接口
 * @author wutao
 * @date 2023/4/18 10:57
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface UserApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/user";

    /**
     * 注册
     * @param registerRequestVo
     * @return BaseResponse<Integer>
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/register")
    BaseResponse<SaTokenInfoResponse> register(@Valid @RequestBody RegisterRequest registerRequestVo);

    /**
     * 登录
     * @param loginRequestVo
     * @return BaseResponse<SaTokenInfoResponse>
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/login")
    BaseResponse<SaTokenInfoResponse> login(@Valid @RequestBody LoginRequest loginRequestVo);


    /**
     * 登录
     * @param appLoginRequest
     * @return BaseResponse<SaTokenInfoResponse>
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/app/login")
    BaseResponse<SaTokenInfoResponse> appLogin(@Valid @RequestBody AppLoginRequest appLoginRequest);

    /**
     * 注销登录
     * @return BaseResponse
     */
    @ApiOperation(value = "注销登录", notes = "注销登录")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/logout")
    BaseResponse logout();


    /**
     * 注销登录
     * @return BaseResponse
     */
    @ApiOperation(value = "注销登录", notes = "注销登录")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/logoff/{userId}")
    BaseResponse logoff(@PathVariable Long userId);

    /**
     * 找回密码/修改密码
     * @param changePasswordRequest
     * @return BaseResponse
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/changePassword")
    BaseResponse changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest);

    /**
     * 找回密码/忘记密码
     * @param changePasswordRequest
     * @return BaseResponse
     */
    @ApiOperation(value = "找回密码/忘记密码", notes = "找回密码/忘记密码")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/forgetPassword")
    BaseResponse forgetPassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest);

    /**
     * 找回密码/修改密码
     * @param changeMobileRequest
     * @return BaseResponse
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/changeMobile")
    BaseResponse changeMobile(@Valid @RequestBody ChangeMobileRequest changeMobileRequest);

    /**
     * 手机号是否可以注册
     * @param mobile
     * @return BaseResponse<Boolean>
     */
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING + "/checkMobile/{mobile}")
    BaseResponse<Boolean> checkMobile(@PathVariable String mobile);

}
