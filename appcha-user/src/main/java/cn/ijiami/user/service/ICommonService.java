package cn.ijiami.user.service;

import cn.ijiami.common.enums.SendType;
import cn.ijiami.common.request.CheckSmsCodeRequest;
import cn.ijiami.common.request.SendSmsRequest;
import cn.ijiami.framework.common.response.BaseResponse;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface ICommonService {
    
    /**
     * 退出
     * @param request
     * @return BaseResponse
     */
    BaseResponse logout(HttpServletRequest request);

    /**
     * 生成验证码
     * @return String
     */
    String generateKey();

    /**
     * 生成验证码图片
     * @param key 验证码key
     * @return String
     */
    String generateImage(String key);

    /**
     * 生成验证码
     * @param time
     * @param w 验证码宽度
     * @param h 验证码高度
     * @param response
     */
    void generate(String time, Integer w, Integer h, HttpServletResponse response);

    /**
     * 发送短信验证码
     * @param sendSmsRequestVo
     * @return BaseResponse
     */
    BaseResponse sendSms(SendSmsRequest sendSmsRequestVo);

    /**
     * 发送短信验证码
     * @param sendSmsRequestVo
     * @return BaseResponse
     */
    BaseResponse appSendSms(SendSmsRequest sendSmsRequestVo);

    /**
     * 阿里发送短信
     * @param phone
     * @return
     */
    BaseResponse aliSendSms(String phone);

    /**
     * 短信验证码校验
     * @param mobile 手机号
     * @param smsCode 短信验证码
     * @param sendType 发送类型
     */
    void checkSmsCode(String mobile, String smsCode, SendType sendType);

    /**
     * 短信验证码预校验
     * @param checkSmsCodeRequest
     * @return BaseResponse
     */
    BaseResponse preCheckCode(CheckSmsCodeRequest checkSmsCodeRequest);

    /**
     * 短信验证码二次校验
     * @param mobile 手机号
     * @param key 短信验证码
     * @param sendType 发送类型
     */
    void secondCheckSmsCode(String mobile, String key, SendType sendType);

}
