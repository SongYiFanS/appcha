package cn.ijiami.user.service.impl;

import cn.dev33.satoken.stp.SaLoginConfig;
import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.ReUtil;
import cn.hutool.http.Header;
import cn.hutool.http.useragent.UserAgent;
import cn.hutool.http.useragent.UserAgentUtil;
import cn.ijiami.auth.constants.UserConstants;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.push.UniAppUserCidDTO;
import cn.ijiami.common.enums.*;
import cn.ijiami.common.exception.PhoneCommonException;
import cn.ijiami.common.request.*;
import cn.ijiami.common.util.PhoneUtils;
import cn.ijiami.framework.base.utils.RSAUtils;
import cn.ijiami.framework.common.enums.StatusEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.i18n.IjiamiMessageSourceAccessor;
import cn.ijiami.framework.redis.service.RedisService;
import cn.ijiami.user.constants.RegexConstant;
import cn.ijiami.user.entity.OldNewUser;
import cn.ijiami.user.entity.UserAccount;
import cn.ijiami.user.entity.UserAccountInfo;
import cn.ijiami.user.entity.UserLoginLog;
import cn.ijiami.user.mapper.OldNewUserMapper;
import cn.ijiami.user.mapper.UserAccountInfoMapper;
import cn.ijiami.user.mapper.UserAccountMapper;
import cn.ijiami.user.mapper.UserLoginLogMapper;
import cn.ijiami.user.service.ICommonService;
import cn.ijiami.user.service.IUniAppCidUserRelationService;
import cn.ijiami.user.service.IUserAccountService;
import cn.ijiami.user.service.IUserVipService;
import cn.ijiami.user.util.AesUtil;
import cn.ijiami.user.util.Des3Util;
import cn.ijiami.user.util.IpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.google.common.base.Preconditions;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RegExUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户service实现类
 *
 * @author wutao
 */
@Slf4j
@Service
public class UserAccountServiceImpl implements IUserAccountService {

    private static final long OFFSET = 9999999;
    private static final int INCR = 50;

    private static final Integer RETRY_TIMES = 3;

    private SecureRandom random = new SecureRandom();

    /**
     * 是否开启验证码
     */
    @Value("${captcha.ifOpen}")
    private Boolean ifOpen;

    @Value("${baidu.ocpc.url:https://ocpc.baidu.com/ocpcapi/api/uploadConvertData}")
    private String baiduOcpcUrl;

    @Value("${baidu.ocpc.token:yUUATqdZKNawbTFN1kijP0HZXKBVYrY5@mOBWtjUU2j0Bgn2qybsr8xgPPvDudPxx}")
    private String baiduOcpcToken;

    @Autowired
    private IjiamiMessageSourceAccessor ijiamiMessageSourceAccessor;
    @Autowired
    private UserAccountMapper userAccountMapper;
    @Autowired
    private RedisService redisService;
    @Autowired
    private ICommonService commonService;
    @Autowired
    private UserAccountInfoMapper userAccountInfoMapper;
    @Autowired
    private UserLoginLogMapper userLoginLogMapper;

    @Autowired
    private IUserVipService userVipService;

    @Autowired
    private OldNewUserMapper oldNewUserMapper;
    @Resource
    IUniAppCidUserRelationService iUniAppCidUserRelationService;

    private static final Gson gson = new Gson();


    /**
     * 注册
     *
     * @param registerRequest
     * @return BaseResponse<String>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<SaTokenInfo> register(RegisterRequest registerRequest) {
        String password = registerRequest.getPassword();
        // 还原明文密码
        password = decPwd(password);
        // 校验密码复杂度
        checkPwd(password);
        registerRequest.setPassword(password);
        String mobile = registerRequest.getMobile();
        // 短信验证码校验
        commonService.checkSmsCode(mobile, registerRequest.getSmsCode(), SendType.REGISTER);
        // 手机号账号校验
        if (!checkMobileAccount(mobile)) {
            throw new AppchaCustomException("手机号已注册");
        }
        // 创建用户、租户
        addRegisterUser(registerRequest);

        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, mobile).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));

        // 连缀写法追加多个
        StpUtil.login(user.getUserId(), SaLoginConfig
                .setExtra(UserConstants.USER_NAME, user.getUserName())
                .setExtra(UserConstants.USER_ID, user.getUserId())
                .setExtra(UserConstants.USER_ROLE, UserConstants.USER_ROLE_REGISTER)
        );

        //插入用户相关信息数据
        insertUserInfo(user);
        if (null != registerRequest.getReferer()){
            //请求百度接口
            sendWithRetry(registerRequest.getReferer());
        }
        return BaseResponse.SUCCESS(StpUtil.getTokenInfo());
    }

    /**
     * 登录
     *
     * @param loginRequest
     * @return BaseResponse<SaTokenInfo>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<SaTokenInfo> login(LoginRequest loginRequest) {
        LoginType loginType = loginRequest.getLoginType();
        switch (loginType) {
            case MOBILE:
                if (StringUtils.isEmpty(loginRequest.getPassword())) {
                    throw new AppchaCustomException("密码不能为空");
                }
                if (StringUtils.isEmpty(loginRequest.getCaptcha())) {
                    throw new AppchaCustomException("验证码不能为空");
                }
                // 校验验证码，为了配合测试做自动化测试，需要绕过验证码，可以配置一个开关，是否校验验证码
                if (ifOpen) {
                    checkCaptcha(loginRequest);
                }
                break;
            case SMS:
                if (StringUtils.isEmpty(loginRequest.getSmsCode())) {
                    throw new AppchaCustomException("短信验证码不能为空");
                }
                // 校验短信验证码
                commonService.checkSmsCode(loginRequest.getMobile(), loginRequest.getSmsCode(), SendType.LOGIN);
                break;
            default:
                throw new RuntimeException("不支持的登录类型");
        }
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, loginRequest.getMobile()).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        if (user == null) {
            throw new AppchaCustomException("用户未注册");
        }

        // 手机号登录校验密码
        if (loginType == LoginType.MOBILE) {
            // 密码校验
            checkPwd(loginRequest.getPassword(), user);
        }

        BaseResponse<Boolean> isVip = userVipService.checkUserVip(user.getUserId());

        // 连缀写法追加多个
        StpUtil.login(user.getUserId(), SaLoginConfig
                .setExtra(UserConstants.USER_NAME, user.getUserName())
                .setExtra(UserConstants.USER_ID, user.getUserId())
                .setExtra(UserConstants.USER_ROLE, isVip.getData() ? UserConstants.USER_ROLE_VIP : UserConstants.USER_ROLE_REGISTER)
        );

        //插入用户相关信息数据
        insertUserInfo(user);

        return BaseResponse.SUCCESS(StpUtil.getTokenInfo());
    }

    /**
     * 手机号登录注册
     * @param appLoginRequest
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<SaTokenInfo> appLogin(AppLoginRequest appLoginRequest) {

        if (StringUtils.isNotBlank(appLoginRequest.getMobile())){
            try {
                appLoginRequest.setMobile(PhoneUtils.checkPhoneDecrypt(appLoginRequest.getMobile()));
            }catch (PhoneCommonException phoneCommonException){
                throw new AppchaCustomException(phoneCommonException.getMessage());
            }
        }
        if(appLoginRequest.getLoginType() != null){
            LoginType loginType = appLoginRequest.getLoginType();
            switch (loginType) {
                case MOBILE:
                    if (StringUtils.isEmpty(appLoginRequest.getPassword())) {
                        throw new AppchaCustomException("密码不能为空");
                    }
                    break;
                case SMS:
                    if (StringUtils.isEmpty(appLoginRequest.getSmsCode())) {
                        throw new AppchaCustomException("短信验证码不能为空");
                    }
                    // 校验短信验证码
                    commonService.checkSmsCode(appLoginRequest.getMobile(), appLoginRequest.getSmsCode(), SendType.LOGIN);
                    break;
                default:
                    throw new RuntimeException("不支持的登录类型");
            }
        }else {
            if (StringUtils.isEmpty(appLoginRequest.getSmsCode())) {
                throw new AppchaCustomException("短信验证码不能为空");
            }
            // 校验短信验证码
            commonService.checkSmsCode(appLoginRequest.getMobile(), appLoginRequest.getSmsCode(), SendType.LOGIN);
        }
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, appLoginRequest.getMobile()).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        if (user == null) {
            if (appLoginRequest.getLoginType() != null && appLoginRequest.getLoginType() == LoginType.MOBILE) {
                throw new AppchaCustomException("用户未注册,请注册后再登录");
            }
            // 创建用户、租户
            RegisterRequest registerRequest = new RegisterRequest();
            registerRequest.setMobile(appLoginRequest.getMobile());
            registerRequest.setPassword("ijiami@1234");
            registerRequest.setSmsCode(appLoginRequest.getSmsCode());
            if(StringUtils.isNotEmpty(appLoginRequest.getSource())){
                try {
                    registerRequest.setSource(Des3Util.decode(appLoginRequest.getSource(), "F797UI3Yi5e96hX9L0G7ai3YkxM"));
                }catch (Exception e){
                    throw new AppchaCustomException("来源解密失败");
                }
            }
            if(StringUtils.isNotEmpty(appLoginRequest.getOldUserId())){
                try {
                    registerRequest.setOldUserId(Des3Util.decode(appLoginRequest.getOldUserId(), "F797UI3Yi5e96hX9L0G7ai3YkxM"));
                }catch (Exception e){
                    throw new AppchaCustomException("来源解密失败");
                }
            }
            addRegisterUser(registerRequest);
            if (null != registerRequest.getReferer()){
                //请求百度接口
                sendWithRetry(registerRequest.getReferer());
            }
            user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, appLoginRequest.getMobile()).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        }else{
            // 手机号登录校验密码
            if (appLoginRequest.getLoginType() != null && appLoginRequest.getLoginType() == LoginType.MOBILE) {
                // 密码校验
                checkPwd(appLoginRequest.getPassword(), user);
            }
        }
        BaseResponse<Boolean> isVip = userVipService.checkUserVip(user.getUserId());
        // 连缀写法追加多个
        StpUtil.login(user.getUserId(), SaLoginConfig
                .setExtra(UserConstants.USER_NAME, user.getUserName())
                .setExtra(UserConstants.USER_ID, user.getUserId())
                .setExtra(UserConstants.USER_ROLE, isVip.getData() ? UserConstants.USER_ROLE_VIP : UserConstants.USER_ROLE_REGISTER)
        );

        //插入用户相关信息数据
        insertUserInfo(user);
        if (StringUtils.isNotBlank(appLoginRequest.getCid())){
            //关联user和cid
            UniAppUserCidDTO uniAppUserCidDTO=new UniAppUserCidDTO();
            BeanUtils.copyProperties(appLoginRequest,uniAppUserCidDTO);
            uniAppUserCidDTO.setCid(appLoginRequest.getCid());
            uniAppUserCidDTO.setUserId(user.getUserId());
            iUniAppCidUserRelationService.bindUser(uniAppUserCidDTO);
        }
        return BaseResponse.SUCCESS(StpUtil.getTokenInfo());
    }

    /**
     * 插入用户相关信息数据
     *
     * @param userAccount
     */
    private void insertUserInfo(UserAccount userAccount) {
        // 记录用户登录日志
        UserLoginLog userLoginLog = new UserLoginLog();
        ServletRequestAttributes sra = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        String ip = IpUtil.getIpAddr(sra.getRequest());
        userLoginLog.setLoginIp(ip);
        // 需要用到百度地图sdk,通过IP反向查询IP地址，目前未申请，暂时为空
        userLoginLog.setLoginAddress("");
        // 判断是用户登录方式
        UserAgent ua = UserAgentUtil.parse(sra.getRequest().getHeader(Header.USER_AGENT.toString()));
        String uaStr = ua.getPlatform().toString();
        if (uaStr.equals(DeviceTypeEnum.WINDOWS.getName()) || uaStr.equals(DeviceTypeEnum.LINUX.getName())) {
            userLoginLog.setLoginType(UserLoginTypeEnum.LOGIN_PC);
        } else if (uaStr.equals(DeviceTypeEnum.ANDROID.getName()) || uaStr.equals(DeviceTypeEnum.IPHONE.getName())) {
            userLoginLog.setLoginType(UserLoginTypeEnum.LOGIN_MOBILE);
        } else {
            userLoginLog.setLoginType(UserLoginTypeEnum.LOGIN_PC);
        }
        userLoginLog.setUserId(userAccount.getUserId());
        userLoginLog.setLoginTime(LocalDateTime.now());
        userLoginLog.setLoginStatus(UserLoginStatusEnum.LOGIN_SUCCESS);
        userLoginLog.setLoginMsg(UserLoginStatusEnum.LOGIN_SUCCESS.getName());
        // 插入用户登录日志
        userLoginLogMapper.insert(userLoginLog);
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(
                new QueryWrapper<UserAccountInfo>().lambda()
                        .eq(UserAccountInfo::getUserId, userAccount.getUserId())
                        .eq(UserAccountInfo::getStatus, StatusEnum.ACTIVATION));
        if (userAccountInfo != null) {
            // 修改用户最后一次登录的ip记录
            userAccountInfo.setLastestLoginIp(ip);
            userAccountInfo.setLastestLoginTime(LocalDateTime.now());
            userAccountInfoMapper.updateById(userAccountInfo);
        }
    }

    /**
     * 校验密码复杂度
     *
     * @param password
     */
    private void checkPwd(String password) {
        int len = password.length();
        if (len < 8 && len > 20) {
            throw new AppchaCustomException("密码长度为8-20位");
        }
        boolean match = ReUtil.isMatch(RegexConstant.LETTER_DIGIT_CHARACTER_MATCH2, password);
        if (!match) {
            throw new AppchaCustomException("密码格式为数字、英文、字符中的2种");
        }
    }

    /**
     * 还原明文密码
     *
     * @param password 加密后密码
     * @return String
     */
    private String decPwd(String password) {
        String plainPassword = password;
        if (password.length() > 100 && password.contains("|||")) {
            String[] rawPassPair = StringUtils.split(password, "|||");
            String resKey = rawPassPair[0];
            String encryptPassword = rawPassPair[1];
            encryptPassword = RegExUtils.replaceAll(encryptPassword, " ", "+");
            resKey = RegExUtils.replaceAll(resKey, " ", "+");
            String privateKey = "MIICdQIBADANBgkqhkiG9w0BAQEFAASCAl8wggJbAgEAAoGBAIXvSPoQe43XrNJ9xEuGgH9c6hJxSZoeBetrs96E/kuvLL6xh2Squg47yWebJsBjWyz+LZANZdNDDQsYrTsHNfjH9uidi/lE6qUBGrTE7adCcl209THt9R8atR5L7evJHDzLNt5bc3HWVCNXegzgj4Yeh24C8w/TnN3wS1jzFmUrAgMBAAECgYBckS//3Mp4EzsX0+KKTHCdFiuVCYVUJjHzLuIHBiX3SyACwBISikjDM6EUoU/cIg9O/nGhIRFiPPJT2/9GT8qFl1rjGtHfbBMz7Woi2L6hZcX7U52kf9/AwYBuIdT4TrLLKyysgJOdRuJ4weHCgwu5w2TmqorX9nmcGJqTWd24QQJBAPesSajQf1XlSi8vOt0EApVLdirla0ZwPgHPJNzzG2wjnNZNukO9lg9dCjEBQ/v7iZuO0UtOHPFn9la/qzIPpGECQQCKcA5ca8uaYB4cMLWxFNywgFmRQa/NEvf1HwPH0gYY2Vkq51KrAgd2jWNm8e9whCgagpcUeQ80A4bpn2pKinULAkAyv/3z9o0xF6PE2WOxaCHzX5weHBaIP3WlP0HpeHM1DHMVwqWZPd7i1QjCk+TPXHKNCo2+ZYouuUPT8MBuqJ/hAkAgVO9lsl9I3K3rk4y7oM2yAyfn/tlaIdX7T5UIdAqsfwaOOJxcCAtKKtdOUa7ELnlXR6yVQXjFgxVdNrgSVKflAkB9kWfpJNxUr82Lf0aVki1i8MANW4PDHMMqcP/iKaW8HpxXmBr2GV1ni73jya8ZuwsNv0S9IMzQkO7E5yRF+0yj";

            try {
                String aesKey = RSAUtils.decode(resKey, privateKey);
                plainPassword = AesUtil.decrypt(encryptPassword, aesKey);
            } catch (Exception e) {
                log.error(ijiamiMessageSourceAccessor.getMessage("password.decryptError"), e);
                throw new AppchaCustomException("密码加密错误");
            }
        }
        return plainPassword;
    }

    /**
     * 校验密码
     *
     * @param password
     * @param user
     */
    private void checkPwd(String password, UserAccount user) {
        // 还原明文密码
        String md5Pass = decPwd(password);
        String salt = "F797UI3Yi5e96hX9L0G7ai3YkxM";
        String userPwd = user.getPassword();
        // 用户输入密码
        String finalMd5Pass = "";
        try {
            finalMd5Pass = Des3Util.encode(md5Pass, salt);
        } catch (Exception e) {
            throw new AppchaCustomException("验证密码加密错误");
        }
        // 数据库中密码
//        if (!finalMd5Pass.equalsIgnoreCase(userPwd)) {
//            throw new AppchaCustomException("密码错误");
//        }
    }

    /**
     * 登录验证码校验
     *
     * @param loginRequest
     */
    private void checkCaptcha(LoginRequest loginRequest) {
        String sn = loginRequest.getSn();
        if (StringUtils.isEmpty(sn)) {
            throw new AppchaCustomException("随机码错误");
        }
        Object captchaObj = redisService.get(sn);
        if (captchaObj == null) {
            throw new AppchaCustomException("验证码没有获取到");
        }
        if (!String.valueOf(captchaObj).equalsIgnoreCase(loginRequest.getCaptcha())) {
            throw new AppchaCustomException("验证码错误");
        }
    }

    /**
     * 退出
     *
     * @return BaseResponse
     */
    @Override
    public BaseResponse logout() {
        StpUtil.logout();
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setStatus(HttpStatus.OK.value());
        baseResponse.setMessage(ijiamiMessageSourceAccessor.getMessage("logout.success"));
        return baseResponse;
    }

    /**
     * 手机号是否已注册
     *
     * @param mobile
     * @return 存在返回true 不存在返回false
     */
    @Override
    public boolean checkMobileAccount(String mobile) {
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, mobile).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        return user == null;
    }

    /**
     * 手机号是否已注册
     *
     * @param mobile
     * @return BaseResponse
     */
    @Override
    public BaseResponse checkMobile(String mobile) {
        if (!checkMobileAccount(mobile)) {
            throw new AppchaCustomException("手机号已注册");
        }
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setMessage("手机号可以注册");
        return baseResponse;
    }

    /**
     * 创建用户，并返回手机号
     *
     * @param registerRequestVo
     * @return String
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addRegisterUser(RegisterRequest registerRequestVo) {
        UserAccount userAccount = new UserAccount();
        String mobile = registerRequestVo.getMobile();
        userAccount.setUserName(mobile);
        userAccount.setMobile(mobile);
        String salt = "F797UI3Yi5e96hX9L0G7ai3YkxM";
        // salt|finalPwd
        try {
            userAccount.setPassword(Des3Util.encode(registerRequestVo.getPassword(), salt));
        } catch (Exception e) {
            throw new AppchaCustomException("存储密码加密错误");
        }
        userAccount.setUserId(0L);
        userAccountMapper.insert(userAccount);
        // 记录客户
        Long id = userAccount.getId();
        // 租户Id = OFFSET+自增Id*INCR+(INCR-5)内随机数
        Long userId = OFFSET + id * INCR + random.nextInt(INCR - 5);
        userAccount.setUserId(userId);
        userAccountMapper.updateById(userAccount);
        // 记录用户扩展信息数据
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        userAccountInfo.setMobile(mobile);
        userAccountInfo.setTenantId(0L);
        userAccountInfo.setUserId(userId);
        userAccountInfo.setCreatedTime(LocalDateTime.now());
        if(StringUtils.isNotEmpty(registerRequestVo.getSource())){
            userAccountInfo.setSource(registerRequestVo.getSource());
        }
        userAccountInfoMapper.insert(userAccountInfo);
        if(StringUtils.isNotEmpty(registerRequestVo.getOldUserId())){
            //1.为老用户增加一个月会员
            userVipService.oldUserReceiveVip(Long.parseLong(registerRequestVo.getOldUserId()));
            //2.插入老用户与新用户关系
            OldNewUser oldNewUser = new OldNewUser();
            oldNewUser.setOldUserId(Long.parseLong(registerRequestVo.getOldUserId()));
            oldNewUser.setNewUserId(userId);
            oldNewUser.setCreatedTime(LocalDateTime.now());
            oldNewUserMapper.insert(oldNewUser);
        }
        return registerRequestVo.getMobile();
    }

    /**
     * 找回密码/修改密码
     *
     * @param changePasswordRequest
     * @return BaseResponse
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse changePassword(ChangePasswordRequest changePasswordRequest) {
        String password = changePasswordRequest.getPassword();
        String confirmPassword = changePasswordRequest.getConfirmPassword();

        SendType sendType = changePasswordRequest.getSendType();
        // 校验发送类型
        if (!(sendType == SendType.FIND_PASSWORD || sendType == SendType.CHANGE_PASSWORD)) {
            throw new AppchaCustomException("短信验证码发送类型错误");
        }
        // 还原明文密码
        password = decPwd(password);
        // 还原确认密码
        confirmPassword = decPwd(confirmPassword);
        // 校验2次输入密码
        if (!password.equals(confirmPassword)) {
            throw new AppchaCustomException("两次输入密码不一致");
        }
        // 校验密码复杂度
        checkPwd(password);
        String mobile = StringUtils.isNotEmpty(changePasswordRequest.getMobile()) ? changePasswordRequest.getMobile() : UserContextHolder.getUserName();
        if (StringUtils.isEmpty(mobile)) {
            return BaseResponse.FAIL("手机号码不能为空！");
        }
        try {
            mobile = PhoneUtils.checkPhoneDecrypt(mobile);
        } catch (PhoneCommonException phoneCommonException) {
            return BaseResponse.FAIL(phoneCommonException.getMessage());
        }

        // 短信验证码二次校验
        commonService.secondCheckSmsCode(mobile, changePasswordRequest.getKey(), sendType);
        // 账号校验
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getMobile, mobile).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        if (user == null) {
            throw new AppchaCustomException("账号不存在");
        }
        // 待更新对象
        UserAccount userAccount = new UserAccount();
        userAccount.setId(user.getId());
        String salt = "F797UI3Yi5e96hX9L0G7ai3YkxM";
        // salt|finalPwd
        try {
            userAccount.setPassword(Des3Util.encode(password, salt));
        } catch (Exception e) {
            throw new AppchaCustomException("密码加密错误");
        }
        // 修改密码
        userAccountMapper.updateById(userAccount);
        return BaseResponse.OK();
    }

    /**
     * 更改绑定手机
     *
     * @param changeMobileRequest
     * @return BaseResponse
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse changeMobile(ChangeMobileRequest changeMobileRequest) {
        String newMobile = changeMobileRequest.getNewMobile();
        // 新手机短信验证码二次校验
        commonService.secondCheckSmsCode(newMobile, changeMobileRequest.getKey(), SendType.CHANGE_MOBILE);
        //String oldMobile = changeMobileRequest.getOldMobile();
        //修改手机号时前端不需要传旧的手机号，从用户的上下文中获取
        if (UserContextHolder.getUserId() == null) {
            throw new AppchaCustomException("请先登录！");
        }
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getUserId, UserContextHolder.getUserId()).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        if (user == null) {
            throw new AppchaCustomException("账号不存在");
        }
        // 校验新手机号是否已注册
        if (!checkMobileAccount(newMobile)) {
            throw new AppchaCustomException("该手机号已注册");
        }
        // 待更新对象
        UserAccount userAccount = new UserAccount();
        userAccount.setId(user.getId());
        userAccount.setMobile(newMobile);
        userAccount.setUserName(newMobile);
        // 修改手机号
        userAccountMapper.updateById(userAccount);
        // 修改客户扩展信息手机号
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        userAccountInfo.setId(user.getId());
        userAccountInfo.setMobile(newMobile);
        userAccountInfoMapper.updateById(userAccountInfo);
        return BaseResponse.OK();
    }

    /**
     * 根据用户Id获取手机号
     *
     * @param userId
     * @return
     */
    @Override
    public String getMobileByUserId(Long userId) {
        UserAccount user = userAccountMapper.selectOne(new QueryWrapper<UserAccount>().lambda().eq(UserAccount::getUserId, userId).eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        Preconditions.checkArgument(user != null, "用户不存在");
        return user.getMobile();
    }


    @Override
    public BaseResponse logoff(Long userId) {
        UserAccount user = userAccountMapper.selectOne(
                new QueryWrapper<UserAccount>().lambda().
                        eq(UserAccount::getUserId, userId)
                        .eq(UserAccount::getStatus, StatusEnum.ACTIVATION));
        if (Objects.nonNull(user)){
            user.setStatus(StatusEnum.DISABLED);
            userAccountMapper.updateById(user);
        }
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(
                new QueryWrapper<UserAccountInfo>().lambda()
                        .eq(UserAccountInfo::getUserId, userId)
                        .eq(UserAccountInfo::getStatus, StatusEnum.ACTIVATION));
        if (Objects.nonNull(userAccountInfo)){
            userAccountInfo.setStatus(StatusEnum.DISABLED);
            userAccountInfoMapper.updateById(userAccountInfo);
        }
        //解绑cid
        UniAppUserCidDTO uniAppUserCidDTO=new UniAppUserCidDTO();
        uniAppUserCidDTO.setUserId(userId);
        iUniAppCidUserRelationService.unbindUser(uniAppUserCidDTO);
        return BaseResponse.OK();
    }

    private void sendWithRetry(String logidUrl) {
        //组装数据
        List<ConversionType> conversionTypes = buildConversionTypes(logidUrl);
        JsonObject data = new JsonObject();
        data.addProperty("token", baiduOcpcToken);
        data.add("conversionTypes", gson.toJsonTree(conversionTypes));
        log.info("请求百度API入参： " + data);
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpPost post = new HttpPost(baiduOcpcUrl);
            post.setHeader("Content-type", "application/json; charset=UTF-8");
            StringEntity entity = new StringEntity(data.toString(), StandardCharsets.UTF_8);
            post.setEntity(entity);
            // 添加失败重试
            for (int i = 0; i < RETRY_TIMES; i++) {
                try {
                    HttpResponse response = client.execute(post);
                    int code = response.getStatusLine().getStatusCode();
                    if (code == org.apache.http.HttpStatus.SC_OK) {
                        String res = EntityUtils.toString(response.getEntity());
                        log.info("百度接口 retry times: {}, response data: {}", i, res);
                        JsonObject returnData = JsonParser.parseString(res).getAsJsonObject();
                        int status = returnData.getAsJsonObject("header").get("status").getAsInt();
                        // status为4，代表服务端异常，可添加重试
                        if (status != 4) {
                            return;
                        }
                    } else {
                        log.warn("HTTP状态码异常: {}", code);
                    }

                    // 如果不是最后一次重试，等待一段时间再重试
                    if (i < RETRY_TIMES - 1) {
                        Thread.sleep(1000L * (i + 1));
                    }

                } catch (IOException e) {
                    log.error("第{}次请求百度接口失败：{}", i + 1, e.getMessage());
                    // 如果是最后一次重试仍然失败，直接返回false
                    if (i == RETRY_TIMES - 1) {
                        return;
                    }
                    try {
                        Thread.sleep(1000L * (i + 1)); // 等待后重试
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        } catch (IOException e) {
            log.error("创建HttpClient失败：{}", e.getMessage());
        }
    }

    private List<ConversionType> buildConversionTypes(String logidUrl) {
        List<ConversionType> conversionTypes = new ArrayList<>();
        long currentTime = System.currentTimeMillis() / 1000; // Unix时间戳（秒）
        ConversionType cv = new ConversionType();
        cv.setLogidUrl(logidUrl);
        cv.setNewType(27);
        cv.setDeviceType(2);
        cv.setConvertTime(currentTime);
        conversionTypes.add(cv);

        ConversionType cv1 = new ConversionType();
        cv1.setLogidUrl(logidUrl);
        cv1.setNewType(25);
        cv1.setDeviceType(2);
        cv1.setConvertTime(currentTime);
        conversionTypes.add(cv1);
        return conversionTypes;
    }

}
