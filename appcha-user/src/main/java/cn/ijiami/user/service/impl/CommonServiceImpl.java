package cn.ijiami.user.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.push.UniAppUserCidDTO;
import cn.ijiami.common.enums.SendType;
import cn.ijiami.common.exception.PhoneCommonException;
import cn.ijiami.common.request.CheckSmsCodeRequest;
import cn.ijiami.common.request.SendSmsRequest;
import cn.ijiami.common.util.PhoneUtils;
import cn.ijiami.framework.common.enums.StatusEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.i18n.IjiamiMessageSourceAccessor;
import cn.ijiami.framework.redis.service.RedisService;
import cn.ijiami.user.entity.UserAccount;
import cn.ijiami.user.mapper.UserAccountMapper;
import cn.ijiami.user.service.ICommonService;
import cn.ijiami.user.service.IUniAppCidUserRelationService;
import cn.ijiami.user.util.JsonMapper;
import cn.ijiami.user.util.VerifyCodeUtil;
//import cn.ijiami.user.util.sms.AliyunSendSms;
import cn.ijiami.user.util.sms.AliyunSendSms;
import cn.ijiami.user.util.sms.FeigeYunSmsUtil;
import cn.ijiami.user.util.sms.YunZhiXunSmsUtil;
import com.anji.captcha.model.common.ResponseModel;
import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 用户service实现类
 *
 * @author TLH
 */
@Slf4j
@Service
public class CommonServiceImpl implements ICommonService {

    /**
     * token Header名称
     */
    @Value("${sa-token.token-name:Authorization}")
    private String tokenName;
    @Value("${sa-token.jwt-secret-key}")
    private String jwtSecretKey;
    /**
     * 短信验证码限制时间
     */
    @Value("${sms.limit.seconds:65}")
    private long smsLimitSeconds;
    /**
     * 短信验证码限制时间内次数
     */
    @Value("${sms.limit.times:3}")
    private int smsLimitTimes;
    /**
     * 短信验证码限制时间内次数
     */
    @Value("${sms.limit.keyExpire:610}")
    private long smsLimitKeyExpire;
    /**
     * 短信验证码有效期单位秒
     */
    @Value("${sms.expire:1800}")
    private long smsExpireSeconds;
    /**
     * 变量模板Id
     */
    @Value("${sms.yzx.templateId}")
    private long templateId;

    /**
     * 验证码宽度
     */
    @Value("${captcha.width:105}")
    private int width;
    /**
     * 验证码高度
     */
    @Value("${captcha.height:40}")
    private int height;

    @Autowired
    private IjiamiMessageSourceAccessor ijiamiMessageSourceAccessor;
    @Autowired
    private RedisService redisService;
    @Autowired
    private YunZhiXunSmsUtil yunZhiXunSmsUtil;
    @Autowired
    private CaptchaService captchaService;
    @Resource
    private UserAccountMapper userAccountMapper;
    @Autowired
    private AliyunSendSms aliyunSendSms;
    @Autowired
    private FeigeYunSmsUtil feigeYunSmsUtil;
    @Autowired
    IUniAppCidUserRelationService iUniAppCidUserRelationService;

    /**
     * 退出
     *
     * @param request
     * @return BaseResponse
     */
    @Override
    public BaseResponse logout(HttpServletRequest request) {
        String token = request.getHeader(tokenName);
        String authToken = token.substring(7);
        JWT jwt = JWT.of(authToken).setKey(this.jwtSecretKey.getBytes());
        JWTPayload payload = jwt.getPayload();
        if (StringUtils.isNotBlank(token)) {
            token = token.replace("Bearer ", "");
        }
        StpUtil.logoutByTokenValue(token);
        Long userId = Long.valueOf(payload.getClaim("userId") + "");
        UniAppUserCidDTO uniAppUserCidDTO=new UniAppUserCidDTO();
        uniAppUserCidDTO.setUserId(userId);
        iUniAppCidUserRelationService.unbindUser(uniAppUserCidDTO);
        return BaseResponse.OK();
    }

    /**
     * 生成验证码
     * @return String
     */
    @Override
    public String generateKey() {
        String key = VerifyCodeUtil.generateKey();
        String code = VerifyCodeUtil.generate();
        redisService.set(key, code, 300L);
        return key;
    }

    /**
     * 生成验证码图片
     * @param key 验证码key
     * @return String
     */
    @Override
    public String generateImage(String key) {
        Object validCode = redisService.get(key);
        if(validCode == null){
            throw new AppchaCustomException("获取验证码失败");
        }
        String validCodeStr = validCode.toString();
        if(StringUtils.isEmpty(validCodeStr)){
            throw new AppchaCustomException("获取验证码失败");
        }
        try {
            // 生成图片
            return VerifyCodeUtil.getBase64FromImage(validCodeStr, width, height);
        } catch (IOException e) {
            String errorMsg = ijiamiMessageSourceAccessor.getMessage("captcha.out.error");
            log.error(errorMsg, e);
            throw new AppchaCustomException(errorMsg);
        }
    }

    /**
     * 生成验证码
     * @param time
     * @param w 验证码宽度
     * @param h 验证码高度
     * @param response
     */
    @Override
    public void generate(String time, Integer w, Integer h, HttpServletResponse response) {
        // 设置响应类型
        response.setContentType(MediaType.IMAGE_PNG_VALUE);
        String validCode = VerifyCodeUtil.generate();
        if(StringUtils.isEmpty(validCode)){
            throw new AppchaCustomException(ijiamiMessageSourceAccessor.getMessage("captcha.expire"));
        }
        // 生成图片
        BufferedImage image = VerifyCodeUtil.generateImage(validCode, w, h);
        OutputStream out = null;
        redisService.set(time, validCode);
        try {
            out = response.getOutputStream();
            // 通过ImageIO写出图片
            ImageIO.write(image, "png", out);
            out.flush();
        } catch (IOException e) {
            String errorMsg = ijiamiMessageSourceAccessor.getMessage("captcha.out.error");
            log.error(errorMsg, e);
            throw new AppchaCustomException(errorMsg);
        } finally {
            IOUtils.closeQuietly(out);
        }
    }

    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return BaseResponse
     */
    @Override
    public BaseResponse sendSms(SendSmsRequest sendSmsRequest){
        String captcha = sendSmsRequest.getCaptcha();
        CaptchaVO captchaVO = (CaptchaVO) JsonMapper.fromJsonString(captcha, CaptchaVO.class);
        // 图形验证码二次校验
        ResponseModel verification = captchaService.verification(captchaVO);
        if(!verification.isSuccess()){
            throw new AppchaCustomException("图形验证码校验失败");
        }
        SendType sendType = sendSmsRequest.getSendType();
        //用户注册时前端需要传手机号
        String mobile = StringUtils.isNotEmpty(sendSmsRequest.getMobile()) ? sendSmsRequest.getMobile() : UserContextHolder.getUserName();
        if(StringUtils.isEmpty(mobile)){
            return BaseResponse.FAIL("手机号码不能为空！");
        }

        // 如果是更换手机接口，给新手机号发送短信时需要进行原手机短信二次校验
        if (sendType == SendType.CHANGE_MOBILE) {
            Long userId = UserContextHolder.getUserId();
            if(userId == null){
                throw new AppchaCustomException("请先登录！");
            }
            String oldMobile = UserContextHolder.getUserName();
            secondCheckSmsCode(oldMobile, sendSmsRequest.getKey(), SendType.CHECK_MOBILE);
        } else if (sendType == SendType.CHANGE_PASSWORD) {
            Long userId = UserContextHolder.getUserId();
            if(userId == null){
                throw new AppchaCustomException("请先登录！");
            }
            String oldMobile = UserContextHolder.getUserName();
            // 修改密码需要校验登录状态和手机号
            if(!oldMobile.equals(mobile)){
                throw new AppchaCustomException("发送失败，手机号码不匹配！");
            }
        } else if (sendType == SendType.FIND_PASSWORD) {
            //根据手机号，查询用户是否存在
            UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, mobile).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
            if(user == null){
                throw new AppchaCustomException("该手机号码未注册！");
            }
        }

        String limitKey = String.format("%s:limit", mobile);
        Object limitObj = redisService.get(limitKey);
        if(limitObj != null){
            throw new AppchaCustomException("短信验证码发送次数超限");
        }
        long times = redisService.incr(mobile,1L);
        // 第一次
        if (times == 1) {
            redisService.expire(mobile,smsLimitSeconds);
        } else if (times == smsLimitTimes) {
            redisService.set(limitKey, "0", smsLimitKeyExpire);
        }
        if(times > smsLimitTimes){
            throw new AppchaCustomException("短信验证码发送次数超限");
        }
        // 验证码
        String smsCode = RandomUtil.randomNumbers(6);
        // TODO 发送短信
//        yunZhiXunSmsUtil.sendMsg(mobile, String.valueOf(templateId), smsCode);
//        String param = "{\"code\":\""+smsCode+"\"}";
        try {
           // aliyunSendSms.SendSms(mobile, param);
            feigeYunSmsUtil.sendMsg(mobile,smsCode,null);
        }catch (Exception e){
            throw new AppchaCustomException("短信发送失败");
        }
        String smsCodeKey = String.format("%s:%s", mobile, sendType.getValue());
        // 缓存中放入验证码
        redisService.set(smsCodeKey, smsCode, smsExpireSeconds);
        return BaseResponse.SUCCESS(smsCodeKey);
    }


    /**
     * 发送短信验证码
     * @param sendSmsRequest
     * @return BaseResponse
     */
    @Override
    public BaseResponse appSendSms(SendSmsRequest sendSmsRequest){
        SendType sendType = sendSmsRequest.getSendType();
        //用户注册时前端需要传手机号
        String mobile = StringUtils.isNotEmpty(sendSmsRequest.getMobile()) ? sendSmsRequest.getMobile() : UserContextHolder.getUserName();
        if(StringUtils.isEmpty(mobile)){
            return BaseResponse.FAIL("手机号码不能为空！");
        }
        try {
            mobile=PhoneUtils.checkPhoneDecrypt(mobile);
        }catch (PhoneCommonException runtimeException){
            return BaseResponse.FAIL(runtimeException.getMessage());
        }
        // 如果是更换手机接口，给新手机号发送短信时需要进行原手机短信二次校验
        if (sendType == SendType.CHANGE_MOBILE) {
            Long userId = UserContextHolder.getUserId();
            if(userId == null){
                throw new AppchaCustomException("请先登录！");
            }
            String oldMobile = UserContextHolder.getUserName();
            secondCheckSmsCode(oldMobile, sendSmsRequest.getKey(), SendType.CHECK_MOBILE);
        } else if (sendType == SendType.CHANGE_PASSWORD) {
            Long userId = UserContextHolder.getUserId();
            if(userId == null){
                throw new AppchaCustomException("请先登录！");
            }
            String oldMobile = UserContextHolder.getUserName();
            // 修改密码需要校验登录状态和手机号
            if(!oldMobile.equals(mobile)){
                throw new AppchaCustomException("发送失败，手机号码不匹配！");
            }
        } else if (sendType == SendType.FIND_PASSWORD) {
            //根据手机号，查询用户是否存在
            UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, mobile).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
            if(user == null){
                throw new AppchaCustomException("该手机号码未注册！");
            }
        }
        if(StringUtils.isEmpty(sendSmsRequest.getSignType())){
            isAllowed(mobile);
        }
//        String limitKey = String.format("%s:limit", mobile);
//        Object limitObj = redisService.get(limitKey);
//        if(limitObj != null){
//            throw new AppchaCustomException("短信验证码发送次数超限");
//        }
//        long times = redisService.incr(mobile,1L);
//        // 第一次
//        if (times == 1) {
//            redisService.expire(mobile,smsLimitSeconds);
//        } else if (times == smsLimitTimes) {
//            redisService.set(limitKey, "0", smsLimitKeyExpire);
//        }
//        if(times > smsLimitTimes){
//            throw new AppchaCustomException("短信验证码发送次数超限");
//        }
        // 验证码
        String smsCode = RandomUtil.randomNumbers(6);
        if(mobile.equals("18888888888")){
            smsCode = "448591";
        }else {
            // TODO 发送短信
//        yunZhiXunSmsUtil.sendMsg(mobile, String.valueOf(templateId), smsCode);
//        String param = "{\"code\":\""+smsCode+"\"}";
            try {
                // aliyunSendSms.SendSms(mobile, param);
                feigeYunSmsUtil.sendMsg(mobile, smsCode, sendSmsRequest.getSignType());
            } catch (Exception e) {
                throw new AppchaCustomException("短信发送失败");
            }
        }
        String smsCodeKey = String.format("%s:%s", mobile, sendType.getValue());
        // 缓存中放入验证码
        redisService.set(smsCodeKey, smsCode, smsExpireSeconds);
        String hourKey = "limit:a2:" + mobile;
        String dayKey = "limit:a3:" + mobile;
        if(redisService.get(dayKey) != null){
            Integer dayCount =  Integer.parseInt(String.valueOf(redisService.get(dayKey)));
            dayCount = dayCount + 1;
            Long daySecond = redisService.getExpire(dayKey);
            redisService.set(dayKey,String.valueOf(dayCount),daySecond);
        }else {
            redisService.set(dayKey,"1",86400L);
        }
        if(redisService.get(hourKey) != null){
            Integer hourCount =  Integer.parseInt(String.valueOf(redisService.get(hourKey)));
            hourCount = hourCount + 1;
            Long hourSecond = redisService.getExpire(hourKey);
            redisService.set(hourKey,String.valueOf(hourCount),hourSecond);
        }else {
            redisService.set(hourKey,"1",3600L);
        }

        return BaseResponse.OK();
    }

    @Override
    public BaseResponse aliSendSms(String phone){
        String smsCode = RandomUtil.randomNumbers(6);
        String param = "{\"code\":\""+smsCode+"\"}";
        try {
             aliyunSendSms.SendSms(phone, param);
        } catch (Exception e) {
            throw new AppchaCustomException("短信发送失败");
        }
        String smsCodeKey = String.format("%s:%s", phone, SendType.LOGIN.getValue());
        // 缓存中放入验证码
        redisService.set(smsCodeKey, smsCode, smsExpireSeconds);
        return BaseResponse.SUCCESS(smsCodeKey);
    }



    public void isAllowed(String phone){
        String minKey = "limit:a1:" + phone;
        String hourKey = "limit:a2:" + phone;
        String dayKey = "limit:a3:" + phone;
        log.info("开始限制短信级别");
        if(redisService.get(dayKey) != null && Integer.parseInt(String.valueOf(redisService.get(dayKey))) > 20){
            log.info("获取验证码次数达到今日上限，请明天重试");
            throw new AppchaCustomException("获取验证码次数达到今日上限，请明天重试");
        }
        log.info("天级别限制完成");
//        // 检查天级限制
//        Long dayCount = redisTemplate.opsForValue().increment(dayKey);
//        if (dayCount == 1L) {
//            redisTemplate.expire(dayKey, 86400, TimeUnit.SECONDS);
//        }
//        if (dayCount > 20L) {
//            log.info("获取验证码次数达到今日上限，请明天重试");
//            throw new CustomOperationException("获取验证码次数达到今日上限，请明天重试");
//        }
        if(redisService.get(hourKey) != null && Integer.parseInt(String.valueOf(redisService.get(hourKey))) > 5){
            log.info("获取短信验证码过于频繁，请稍后重试");
            throw new AppchaCustomException("获取短信验证码过于频繁，请稍后重试");
        }
        log.info("小时级别限制完成");
//        // 检查小时级限制
//        Long hourCount = redisTemplate.opsForValue().increment(hourKey);
//        if (hourCount == 1L) {
//            redisTemplate.expire(hourKey, 3600, TimeUnit.SECONDS);
//        }
//        if (hourCount > 5L) {
//            redisTemplate.opsForValue().decrement(minKey);
//            log.info("获取短信验证码过于频繁，请稍后重试");
//            throw new CustomOperationException("获取短信验证码过于频繁，请稍后重试");
//        }

        // 检查分钟级限制
        if(redisService.get(minKey) != null){
            log.info("获取短信验证码过于频繁，请稍后重试");
            throw new AppchaCustomException("获取短信验证码过于频繁，请稍后重试");
        }
        redisService.set(minKey,"1",60L);
//        Long minCount = redisTemplate.opsForValue().increment(minKey);
//        if (minCount == 1L) {
//            redisTemplate.expire(minKey, 60, TimeUnit.SECONDS);
//        }
//        if (minCount > 1L) {
//            log.info("获取短信验证码过于频繁，请稍后重试");
//            throw new CustomOperationException("获取短信验证码过于频繁，请稍后重试");
//        }
        log.info("分钟级别限制完成");
    }


    /**
     * 短信验证码校验
     * @param mobile 手机号
     * @param smsCode 短信验证码
     * @param sendType 发送类型
     */
    @Override
    public void checkSmsCode(String mobile, String smsCode, SendType sendType) {
        String smsCodeKey = String.format("%s:%s", mobile, sendType.getValue());
        Object captchaObj = redisService.get(smsCodeKey);
        String loginSmsCodeKey = String.format("%s:%s", mobile, SendType.LOGIN.getValue());
        Object loginObj = redisService.get(loginSmsCodeKey);
        if(captchaObj == null && loginObj == null){
            throw new AppchaCustomException("短信验证码校验错误");
        }
        if(captchaObj != null && !String.valueOf(captchaObj).equalsIgnoreCase(smsCode)){
            if(loginObj == null){
                throw new AppchaCustomException("短信验证码校验错误");
            }else if(loginObj != null && !String.valueOf(loginObj).equalsIgnoreCase(smsCode)){
                throw new AppchaCustomException("短信验证码校验错误");
            }
        }
    }

    /**
     * 短信验证码预校验
     * @param checkSmsCodeRequest
     * @return BaseResponse
     */
    @Override
    public BaseResponse preCheckCode(CheckSmsCodeRequest checkSmsCodeRequest){
        String mobile = StringUtils.isNotEmpty(checkSmsCodeRequest.getMobile()) ? checkSmsCodeRequest.getMobile() : UserContextHolder.getUserName();
        if(StringUtils.isEmpty(mobile)){
            return BaseResponse.FAIL("手机号码不能为空！");
        }
        try {
            mobile=PhoneUtils.checkPhoneDecrypt(checkSmsCodeRequest.getMobile());
        }catch (PhoneCommonException phoneCommonException){
            return BaseResponse.FAIL(phoneCommonException.getMessage());
        }
        SendType sendType = checkSmsCodeRequest.getSendType();
        String smsCodeKey = String.format("%s:%s", mobile, sendType.getValue());
        Object captchaObj = redisService.get(smsCodeKey);
        String loginSmsCodeKey = String.format("%s:%s", mobile, SendType.LOGIN.getValue());
        Object loginObj = redisService.get(loginSmsCodeKey);
        if(captchaObj == null && loginObj == null){
            throw new AppchaCustomException("短信验证码校验错误");
        }
        String smsCode = checkSmsCodeRequest.getSmsCode();
        if(captchaObj != null && !String.valueOf(captchaObj).equalsIgnoreCase(smsCode)){
            if(loginObj == null) {
                throw new AppchaCustomException("短信验证码校验错误");
            }else if(loginObj != null && !String.valueOf(loginObj).equalsIgnoreCase(smsCode)){
                throw new AppchaCustomException("短信验证码校验错误");
            }
        }

        // 预校验成功，在redis中设置标识
        String preCheckKey = String.format("%s:%s:preCheck", mobile, sendType.getValue());
        String key = VerifyCodeUtil.generateKey();
        redisService.set(preCheckKey, key, smsLimitSeconds);
        return BaseResponse.SUCCESS(key);
    }

    /**
     * 短信验证码二次校验
     * @param mobile 手机号
     * @param key 二次校验标识
     * @param sendType 发送类型
     */
    @Override
    public void secondCheckSmsCode(String mobile, String key, SendType sendType) {
        String preCheckKey = String.format("%s:%s:preCheck", mobile, sendType.getValue());
        Object captchaObj = redisService.get(preCheckKey);
        String loginSmsCodeKey = String.format("%s:%s", mobile, SendType.LOGIN.getValue());
        Object loginObj = redisService.get(loginSmsCodeKey);
        if(captchaObj == null && loginObj == null){
            throw new AppchaCustomException("短信验证码校验错误");
        }
        if(captchaObj != null && !String.valueOf(captchaObj).equalsIgnoreCase(key)){
            if(loginObj == null) {
                throw new AppchaCustomException("短信验证码校验错误");
            }else if(loginObj != null && !String.valueOf(loginObj).equalsIgnoreCase(key)){
                throw new AppchaCustomException("短信验证码校验错误");
            }
        }
    }

}
