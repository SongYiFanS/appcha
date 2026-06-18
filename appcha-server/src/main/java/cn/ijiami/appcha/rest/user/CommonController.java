package cn.ijiami.appcha.rest.user;

import cn.hutool.core.util.RandomUtil;
import cn.ijiami.appcha.dingding.DingTalkMessageSender;
import cn.ijiami.appcha.rest.pay.PayNotifyController;
import cn.ijiami.common.enums.SendType;
import cn.ijiami.common.request.CheckSmsCodeRequest;
import cn.ijiami.common.request.SendSmsRequest;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.CaptchaApiFeign;
import cn.ijiami.user.openfeign.CommonApiFeign;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static java.util.concurrent.TimeUnit.SECONDS;

/**
 * 通用接口，不走权限拦截
 * @author wutao
 * @date 2023/3/23 10:27
 */
@RestController
@RequestMapping("/common")
@Api(value = "/common",tags = {"通用接口"})
public class CommonController {
    private static final Logger logger = LoggerFactory.getLogger(CommonController.class);

    @Autowired
    private CommonApiFeign commonApiFeign;
    @Autowired
    private CaptchaApiFeign captchaApiFeign;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    DingTalkMessageSender dingTalkMessageSender;

    /**
     * 生成验证码
     *
     * @return
     */
    @ApiOperation(value = "生成验证码", notes = "生成验证码")
    @GetMapping(value = "/generateKey")
    public String generateKey() {
        return commonApiFeign.generateKey();
    }

    @ApiOperation(value = "生成验证码图片", notes = "生成验证码图片")
    @GetMapping(value = "/generateImage")
    public String generateImage(@RequestParam("key") String key) {
        return commonApiFeign.generateImage(key);
    }

    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return
     */
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping(value = "/sendSms")
    public BaseResponse sendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest){
        return commonApiFeign.sendSms(sendSmsRequest);
    }


    @ApiOperation(value = "短信回调", notes = "短信回调")
    @PostMapping(value = "/sms/notify",produces = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Boolean> smsNotify(@RequestBody JSONObject jsonObject){
        logger.info("----开始短信回调----------");
        try {
            JSONArray jsonArray = jsonObject.getJSONArray("data");
            String success = "DELIVRD";
            //发送失敗手机号
            List<String> mobileList = new ArrayList<>();
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject json = jsonArray.getJSONObject(i);
                if (!success.equals(json.getString("status"))) {
                    String phone = json.getString("mobile");
                    if(redisTemplate.opsForValue().get(phone + ":sms") != null) {
                        dingTalkMessageSender.sendSmsCardMessage("飞鸽失败短信提醒", "手机号为" + phone + "飞鸽短信切换签名后再次发送失败，切换为阿里发送");
                        mobileList.add(phone);
                    }else {
                        redisTemplate.opsForValue().set(phone + ":sms", String.valueOf(1),100, SECONDS);
                        dingTalkMessageSender.sendSmsCardMessage("飞鸽失败短信提醒","手机号为"+phone + "飞鸽短信发送失败，切换签名再次发送" );
                        SendSmsRequest sendSmsRequest = new SendSmsRequest();
                        sendSmsRequest.setSendType(SendType.LOGIN);
                        sendSmsRequest.setMobile(phone);
                        sendSmsRequest.setSignType("1");
                        commonApiFeign.appSendSms(sendSmsRequest);
                    }
                }
            }
            if (!CollectionUtils.isEmpty(mobileList)) {
                for (String phone : mobileList) {
                    commonApiFeign.aliSendSms(phone);
                }
            }
        }catch (Exception e){
            BaseResponse.FAIL(false);
        }
        logger.info("----结束短信回调----------");
        return BaseResponse.SUCCESS(true);
    }




    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return
     */
    @ApiOperation(value = "发送短信验证码", notes = "发送短信验证码")
    @PostMapping(value = "/app/sendSms")
    public BaseResponse appSendSms(@Valid @RequestBody SendSmsRequest sendSmsRequest){
        return commonApiFeign.appSendSms(sendSmsRequest);
    }

    /**
     * 发送短信验证码
     * @param checkSmsCodeRequest
     * @return
     */
    @ApiOperation(value = "短信验证码校验", notes = "短信验证码校验")
    @PostMapping(value = "/preCheckCode")
    public BaseResponse preCheckCode(@Valid @RequestBody CheckSmsCodeRequest checkSmsCodeRequest){
        return commonApiFeign.preCheckCode(checkSmsCodeRequest);
    }

    /**
     * 获取拼图验证码
     * @param data
     * @return
     */
    @ApiOperation(value = "获取拼图验证码", notes = "获取拼图验证码")
    @PostMapping({"/get"})
    public ResponseModel get(@RequestBody CaptchaVO data){
        return captchaApiFeign.get(data);
    }

    /**
     * 校验拼图验证码
     * @param data
     * @return
     */
    @ApiOperation(value = "校验拼图验证码", notes = "校验拼图验证码")
    @PostMapping({"/check"})
    public ResponseModel check(@RequestBody CaptchaVO data){
        return captchaApiFeign.check(data);
    }


    @ApiOperation(value = "修改支付方式", notes = "修改支付方式")
    @GetMapping(value = "/payWay")
    public BaseResponse payWay(@RequestParam("isOfficial") Integer isOfficial,@RequestParam("platformType") Integer platformType){
        redisTemplate.opsForValue().set("payway:" + platformType,String.valueOf(isOfficial));
        return BaseResponse.SUCCESS(true);
    }

    @ApiOperation(value = "查询支付方式", notes = "查询支付方式")
    @GetMapping(value = "/getLogType")
    public BaseResponse<Integer> getPayWay(@RequestParam("platformType") Integer platformType){
        if(redisTemplate.opsForValue().get("payway:" + platformType) != null){
            Object isOfficial = redisTemplate.opsForValue().get("payway:" + platformType);
            return BaseResponse.SUCCESS(Integer.parseInt(String.valueOf(isOfficial)));
        }else {
            return BaseResponse.SUCCESS(1);
        }
    }
}
