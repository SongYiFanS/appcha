package cn.ijiami.user.rest;

import cn.ijiami.common.request.CheckSmsCodeRequest;
import cn.ijiami.common.request.SendSmsRequest;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.ICommonService;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaCacheService;
import com.anji.captcha.service.CaptchaService;
import com.anji.captcha.service.impl.CaptchaServiceFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

/**
 * 通用接口，不走权限拦截
 * @author wutao
 * @date 2023/3/23 10:27
 */
@RestController
@RequestMapping("/common")
@Api(value = "/common",tags = {"通用接口"})
public class CommonController {

    @Autowired
    private ICommonService commonService;
    @Autowired
    private CaptchaService captchaService;

    /**
     * 生成验证码
     *
     * @return
     */
    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @GetMapping(value = "/generateKey")
    public String generateKey() {
        return commonService.generateKey();
    }

    @ApiOperation(value = "生成验证码图片", notes = "生成验证码图片")
    @GetMapping(value = "/generateImage")
    public String generateImage(@RequestParam("key") String key) {
        return commonService.generateImage(key);
    }

    /**
     * 生成验证码
     */
    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @GetMapping(value = "/generate")
    public void generate(@RequestParam("_t") String time, @RequestParam(value = "w", required = false) Integer w,
                         @RequestParam(value = "h", required = false) Integer h, HttpServletRequest request,
                         HttpServletResponse response) {
        commonService.generate(time,w, h, response);
    }

       /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return
     */
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping(value = "/sendSms")
    public BaseResponse sendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest){
        return commonService.sendSms(sendSmsRequest);
    }

    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return
     */
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping(value = "/app/sendSms")
    public BaseResponse appSendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest){
        return commonService.appSendSms(sendSmsRequest);
    }

    @ApiOperation(value = "阿里发送短信", notes = "阿里发送短信")
    @GetMapping(value = "/aliSendSms")
    public BaseResponse aliSendSms(@RequestParam("phone") String phone){
        return commonService.aliSendSms(phone);
    }


    /**
     * 发送短信验证码
     * @param checkSmsCodeRequest
     * @return
     */
    @ApiOperation(value = "短信验证码校验", notes = "短信验证码校验")
    @PostMapping(value = "/preCheckCode")
    public BaseResponse preCheckCode(@Valid @RequestBody CheckSmsCodeRequest checkSmsCodeRequest){
        return commonService.preCheckCode(checkSmsCodeRequest);
    }

    /**
     * 获取图形验证码
     * @param data
     * @return
     */
    @PostMapping(value = "/get")
    public ResponseModel get(@RequestBody CaptchaVO data){
        return captchaService.get(data);
    }

    /**
     * 校验图形验证码
     * @param data
     * @return
     */
    @PostMapping(value = "/check")
    public ResponseModel check(@RequestBody CaptchaVO data){
        return captchaService.check(data);
    }
}
