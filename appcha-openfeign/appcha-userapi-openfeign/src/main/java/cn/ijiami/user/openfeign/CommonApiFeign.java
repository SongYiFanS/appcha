package cn.ijiami.user.openfeign;

import cn.ijiami.common.request.CheckSmsCodeRequest;
import cn.ijiami.common.request.SendSmsRequest;
import cn.ijiami.framework.common.response.BaseResponse;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;

/**
 * 通用接口，不走权限拦截
 * @author wutao
 * @date 2023/4/18 10:27
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface CommonApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/common";

    /**
     * 生成验证码
     * @return String
     */
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/generateKey")
    String generateKey();

    /**
     * 生成图片
     * @param key
     * @return String
     */
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/generateImage")
    String generateImage(@RequestParam("key") String key);

    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return BaseResponse
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/sendSms")
    BaseResponse sendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest);

    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return BaseResponse
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/app/sendSms")
    BaseResponse appSendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest);

    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/aliSendSms")
    BaseResponse aliSendSms(@RequestParam("phone") String phone);

    /**
     * 发送短信验证码
     * @param checkSmsCodeRequest
     * @return BaseResponse
     */
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/preCheckCode")
    BaseResponse preCheckCode(@Valid @RequestBody CheckSmsCodeRequest checkSmsCodeRequest);

}
