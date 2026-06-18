package cn.ijiami.user.service;


import cn.dev33.satoken.stp.SaTokenInfo;
import cn.ijiami.common.request.*;
import cn.ijiami.framework.common.response.BaseResponse;

/**
 * 用户service
 */
public interface IUserAccountService {

    /**
     * 注册
     * @param registerRequest
     * @return BaseResponse<String>
     */
    BaseResponse<SaTokenInfo> register(RegisterRequest registerRequest);

    /**
     * 登录
     * @param loginRequest
     * @return BaseResponse<SaTokenInfo>
     */
    BaseResponse<SaTokenInfo> login(LoginRequest loginRequest);


    /**
     * 登录
     * @param appLoginRequest
     * @return BaseResponse<SaTokenInfo>
     */
    BaseResponse<SaTokenInfo> appLogin(AppLoginRequest appLoginRequest);


    /**
     * 退出
     * @param userId
     * @return BaseResponse
     */
    BaseResponse logoff(Long userId);

    /**
     * 退出
     * @return BaseResponse
     */
    BaseResponse logout();

    /**
     * 手机号是否已注册
     * @param mobile
     * @return 存在返回true 不存在返回false
     */
    boolean checkMobileAccount(String mobile);

    /**
     * 手机号是否已注册
     * @param mobile
     * @return BaseResponse
     */
    BaseResponse checkMobile(String mobile);

    /**
     * 创建租户、用户，并返回手机号
     * @param registerRequest
     * @return String
     */
    String addRegisterUser(RegisterRequest registerRequest);

    /**
     * 找回密码/修改密码
     * @param changePasswordRequest
     * @return BaseResponse
     */
    BaseResponse changePassword(ChangePasswordRequest changePasswordRequest);

    /**
     * 更改绑定手机
     * @param changeMobileRequest
     * @return BaseResponse
     */
    BaseResponse changeMobile(ChangeMobileRequest changeMobileRequest);

    /**
     * 根据userId 获取手机号码
     */
    String getMobileByUserId(Long userId);
}