package cn.ijiami.user.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.RandomUtil;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserAccountInfoAmountDto;
import cn.ijiami.common.dto.UserAccountInfoDto;
import cn.ijiami.common.dto.UserAccountInfoEmailDto;
import cn.ijiami.common.dto.UserAccountInfoQueryDto;
import cn.ijiami.common.enums.CertificationStatusEnum;
import cn.ijiami.common.enums.EmailActivationStatusEnum;
import cn.ijiami.common.enums.EmailCallStatusEnum;
import cn.ijiami.common.enums.SendType;
import cn.ijiami.common.util.AESUtils;
import cn.ijiami.common.vo.UserAccountInfoListVo;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.common.vo.UserEmailAvtiveVo;
import cn.ijiami.framework.common.enums.StatusEnum;
import cn.ijiami.framework.common.exception.IjiamiApplicationException;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.framework.email.IEmailService;
import cn.ijiami.framework.email.TemplateEmail;
import cn.ijiami.framework.redis.service.RedisService;
import cn.ijiami.user.entity.UserAccount;
import cn.ijiami.user.entity.UserAccountInfo;
import cn.ijiami.user.excel.UserAccountInfoExcel;
import cn.ijiami.user.mapper.UserAccountInfoMapper;
import cn.ijiami.user.mapper.UserAccountMapper;
import cn.ijiami.user.service.ICommonService;
import cn.ijiami.user.service.IUserAccountInfoService;
import cn.ijiami.user.util.BeanUtil;
import cn.ijiami.user.util.DateUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.support.ExcelTypeEnum;
import com.alibaba.fastjson2.JSON;
import com.alibaba.nacos.common.utils.DateFormatUtils;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.util.*;

/**
 * 账户信息service实现类
 *
 * @author penghairong
 * @data 2023-03-17
 */
@Slf4j
@Service
public class UserAccountInfoServiceImpl implements IUserAccountInfoService {

    @Autowired
    private UserAccountInfoMapper userAccountInfoMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private IEmailService iEmailService;

    @Autowired
    private ICommonService commonService;

    @Value("${spring.mail.username}")
    private String fromMailName;

    @Value("${spring.mail.activation-url}")
    private String activationUrl;

    public static final String activationEmail = "activation-email";

    public static final int MAX_ROWS = 100000;

    public static final int DEFAULT_ROWS = 1000;

    public static final String TIME = "time";

    public static final String SCORE = "score";

    public static final String DESC = "2";

    public static final String ASC = "1";

    /**
     * 查询用户详情
     * @return BaseResponse<UserAccountInfoVo>
     */
    @Override
    public BaseResponse<UserAccountInfoVo> findUserDetail() {
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        //查询用户基本信息
        LambdaQueryWrapper<UserAccount> wrapper = Wrappers.lambdaQuery(UserAccount.class)
                .eq(UserContextHolder.getUserId() != null, UserAccount::getUserId, UserContextHolder.getUserId());
        UserAccount userAccount = userAccountMapper.selectOne(wrapper);
        //查询用户扩展信息
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserContextHolder.getUserId() != null, UserAccountInfo::getUserId, UserContextHolder.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        //转化数据
        UserAccountInfoVo vo = new UserAccountInfoVo();
        BeanUtils.copyProperties(userAccountInfo, vo);
        vo.setUserName(userAccount.getUserName().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"));
        //进行加密
//        vo.setMobile(userAccount.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"));
        vo.setMobile(AESUtils.encryptForDecPwd(userAccount.getMobile()));
        vo.setNickName("IJMYH" + userAccount.getUserId());
        return BaseResponse.SUCCESS(vo);
    }

    /**
     * 保存
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> save(UserAccountInfoDto userAccountInfoDto) {
        //转换对象
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        BeanUtils.copyProperties(userAccountInfoDto, userAccountInfo);
        return BaseResponse.SUCCESS(userAccountInfoMapper.insert(userAccountInfo));
    }

    /**
     * 更新修改
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> update(UserAccountInfoDto userAccountInfoDto) {
        //转换对象
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        BeanUtils.copyProperties(userAccountInfoDto, userAccountInfo);
        return BaseResponse.SUCCESS(userAccountInfoMapper.updateById(userAccountInfo));
    }

    /**
     * 查询列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<CommonPageInfo<UserAccountInfoListVo>>
     */
    @Override
    public BaseResponse<CommonPageInfo<UserAccountInfoListVo>> queryListPage(UserAccountInfoQueryDto userAccountInfoQueryDto) {
        //判断页码和单页条数
        if (0 != userAccountInfoQueryDto.getPage() && userAccountInfoQueryDto.getRows() != 0) {
            PageHelper.startPage(Long.valueOf(userAccountInfoQueryDto.getPage()).intValue(), Long.valueOf(userAccountInfoQueryDto.getRows()).intValue());
        }
        LambdaQueryWrapper<UserAccountInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()),wrapper -> wrapper
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getUserId,
                        userAccountInfoQueryDto.getUserQuery()).or()
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getMobile,
                        userAccountInfoQueryDto.getUserQuery()));
        queryWrapper.eq(userAccountInfoQueryDto.getCertificationStatus() != null, UserAccountInfo::getCertificationStatus, userAccountInfoQueryDto.getCertificationStatus());
        queryWrapper.between((null != userAccountInfoQueryDto.getStartTime() && null != userAccountInfoQueryDto.getEndTime()),
                UserAccountInfo::getCreatedTime, userAccountInfoQueryDto.getStartTime(), userAccountInfoQueryDto.getEndTime());
        queryWrapper.orderByDesc(UserAccountInfo::getCreatedTime);
        //根据用户id或真实姓名查询用户列表数据
        List<UserAccountInfo> userAccountInfoList = userAccountInfoMapper.selectList(queryWrapper);
        List<UserAccountInfoListVo> userAccountInfoListVo = new ArrayList<>();
        userAccountInfoList.forEach(userAccountInfo -> {
            UserAccountInfoListVo vo = new UserAccountInfoListVo();
            BeanUtils.copyProperties(userAccountInfo, vo);
            userAccountInfoListVo.add(vo);
        });
        PageInfo<UserAccountInfo> pageInfo = new PageInfo<>(userAccountInfoList);
        CommonPageInfo<UserAccountInfoListVo> commonPageInfo = Convert.convert(CommonPageInfo.class, pageInfo);
        return BaseResponse.SUCCESS(commonPageInfo);
    }

    /**
     * 激活用户邮箱
     * @param url
     * @return String
     */
    @SneakyThrows
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String userEmailActivation(String url) {
        //激活邮箱
        Resource resource = new ClassPathResource("emailActivated.html");
        InputStream is;
        StringBuilder builder = new StringBuilder();
        try {
            is = resource.getInputStream();
            InputStreamReader reader = new InputStreamReader(is, "UTF-8");
            BufferedReader bfReader = new BufferedReader(reader);
            String tmpContent;
            while ((tmpContent = bfReader.readLine()) != null) {
                builder.append(tmpContent);
            }
            bfReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        String htmlStr = builder.toString();
        //查询用户基本信息
        String[] urlArr = url.split("_");
        LambdaQueryWrapper<UserAccountInfo> wrapper = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserAccountInfo::getUserId, urlArr[urlArr.length-1]);
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapper);
        //本地图片转base64
        //将图片文件转化为字节数组字符串，并对其进行Base64编码处理
        byte[] buffer = null;
        //读取图片字节数组
        try(InputStream inputStream = new ClassPathResource("mailbox.png").getInputStream()){
            int count = 0;
            while (count == 0) {
                count = inputStream.available();
            }
            buffer = new byte[count];
            inputStream.read(buffer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 对字节数组Base64编码
        Base64.Encoder encode = Base64.getEncoder();
        String mailboxBase64 = "data:image/png;base64," + encode.encodeToString(buffer);
        htmlStr = htmlStr.replace("${mobile}", userAccountInfo.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"))
                .replace("${sendDate}", DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"))
                .replace("${mailbox}", mailboxBase64);

        UserEmailAvtiveVo vo = new UserEmailAvtiveVo();
        vo.setMobile(userAccountInfo.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"));
        vo.setSendDate(DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        //判断邮箱链接是否在有效期48小时内
        boolean val = redisService.hasKey(url);
        if(!val){
            htmlStr = htmlStr.replace("${result}", "由于激活链接已失效，您本次邮箱激活失败！");
        } else {
            //获取激活链接次数
            String key = "activatedUrlCount_" + urlArr[urlArr.length-1];
            boolean urlCount = redisService.hasKey(key);
            int countActivated = 0;
            if(urlCount){
                Object countActivatedObj = redisService.get(key);
                if(countActivatedObj != null){
                    countActivated = (int)countActivatedObj;
                }
            }
            if(countActivated > 5){
                //删除激活链接缓存
                redisService.del(url);
                htmlStr = htmlStr.replace("${result}", "由于24小时内，激活次数已超过5次，您本次邮箱激活失败！");
            }else{
                //设置邮箱为激活
                UserAccountInfo userAccountInfoUpdate = new UserAccountInfo();
                userAccountInfoUpdate.setId(userAccountInfo.getId());
                userAccountInfoUpdate.setIsEmailActivation(EmailActivationStatusEnum.YES);
                int count = userAccountInfoMapper.updateById(userAccountInfoUpdate);
                if(count > 0){
                    //删除激活链接缓存
                    redisService.del(url);
                }
                htmlStr = htmlStr.replace("${result}", "您的登录邮箱已激活成功。");
            }
        }
        return htmlStr;
    }

    /**
     * 开启用户邮箱提醒
     * @param status
     * @return BaseResponse<Integer>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> userEmailCall(Integer status) {
        if(status == null){
            return BaseResponse.FAIL("修改状态为空，请重新输入!");
        }
        //查询用户基本信息
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        LambdaQueryWrapper<UserAccountInfo> wrapper = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserContextHolder.getUserId() != null, UserAccountInfo::getUserId, UserContextHolder.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapper);
        if(StringUtils.isEmpty(userAccountInfo.getEmail())){
            return BaseResponse.FAIL("用户未绑定邮箱!");
        }
        //开启或关闭邮箱提醒
        UserAccountInfo ua = new UserAccountInfo();
        ua.setId(userAccountInfo.getId());
        ua.setIsEmailCall(EmailCallStatusEnum.getItem(status));
        return BaseResponse.SUCCESS(userAccountInfoMapper.updateById(ua));
    }

    /**
     * 检查邮箱是否已被绑定
     * @param email
     * @return BaseResponse<Boolean>
     */
    @Override
    public BaseResponse<Boolean> checkEmail(String email) {
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        //查询邮箱是否已经被绑定使用
        LambdaQueryWrapper<UserAccountInfo> wrapperEmail = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserAccountInfo::getEmail, email)
                .eq(UserAccountInfo::getStatus, StatusEnum.ACTIVATION)
                .eq(UserAccountInfo::getIsEmailActivation, EmailActivationStatusEnum.YES.getValue());
        List<UserAccountInfo> userAccountInfoList = userAccountInfoMapper.selectList(wrapperEmail);
        if(userAccountInfoList.size() > 0){
            return BaseResponse.SUCCESS(true);
        }
        return BaseResponse.SUCCESS(false);
    }

    /**
     * 绑定邮箱
     * @param userAccountInfoEmailDto
     * @return BaseResponse<Integer>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Integer> bindEmail(UserAccountInfoEmailDto userAccountInfoEmailDto) {
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        //查询用户基本信息
        LambdaQueryWrapper<UserAccount> wrapper = Wrappers.lambdaQuery(UserAccount.class)
                .eq(UserAccount::getUserId, UserContextHolder.getUserId());
        UserAccount userAccount = userAccountMapper.selectOne(wrapper);
        //手机短信验证码二次校验
        commonService.secondCheckSmsCode(userAccount.getMobile(), userAccountInfoEmailDto.getKey(), SendType.BIND_EMAIL);
        //查询用户扩展信息
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserAccountInfo::getUserId, UserContextHolder.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        //获取上下文用户id
        if(userAccountInfo == null){
            return BaseResponse.FAIL("用户不存在!");
        }
        //查询邮箱是否已经被绑定使用
        LambdaQueryWrapper<UserAccountInfo> wrapperEmail = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserAccountInfo::getEmail, userAccountInfoEmailDto.getEmail())
                //是否激活邮箱提醒（1：是，2：否）
                .eq(UserAccountInfo::getIsEmailActivation, EmailActivationStatusEnum.YES.getValue())
                .eq(UserAccountInfo::getStatus, StatusEnum.ACTIVATION);
        List<UserAccountInfo> userAccountInfoList = userAccountInfoMapper.selectList(wrapperEmail);
        if(userAccountInfoList.size() > 0){
            return BaseResponse.FAIL(userAccountInfoEmailDto.getEmail() + "邮箱已经被绑定，请更换其他邮箱号!");
        }
        //获取激活链接次数
        int countActivated = 0;
        String urlCountKey = "activatedUrlCount_" + UserContextHolder.getUserId();
        Boolean keyHas = redisService.hasKey(urlCountKey);
        if(keyHas){
            Object count = redisService.get(urlCountKey);
            if(count != null){
                countActivated = (int)count;
            }
        }
        if(countActivated > 5){
            return BaseResponse.FAIL("您当天设置绑定邮箱次数超限，请改天再试!");
        }
        //绑定邮箱
        UserAccountInfo userAccountInfoUpdate = new UserAccountInfo();
        userAccountInfoUpdate.setId(userAccountInfo.getId());
        userAccountInfoUpdate.setEmail(userAccountInfoEmailDto.getEmail());
        userAccountInfoUpdate.setIsEmailActivation(EmailActivationStatusEnum.NO);
        int update = userAccountInfoMapper.updateById(userAccountInfoUpdate);
        //发送邮件
        TemplateEmail templateEmail = new TemplateEmail();
        templateEmail.setFromAddr(fromMailName);
        templateEmail.setToAddr(userAccountInfoEmailDto.getEmail());
        templateEmail.setSubject("您的绑定邮箱已申请成功，请激活！");
        //读取邮件模板内容，并替换相应的值
        templateEmail.setTemplateName("emailTemplate.ftl");
        Map<Object, Object> params = new HashMap<>();
        params.put("mobile", userAccount.getMobile().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"));
        params.put("emailNew", userAccountInfoEmailDto.getEmail());
        // 随机字符串
        String urlRandom = RandomUtil.randomString(30);
        String activationUrlStr = activationEmail + "_" + urlRandom + "_" + UserContextHolder.getUserId();
        params.put("activeUrl", activationUrl + activationUrlStr);
        params.put("sendDate", DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        templateEmail.setParams(params);
        try {
            iEmailService.sendEmail(templateEmail);
        } catch (IjiamiApplicationException e) {
            e.printStackTrace();
            return BaseResponse.FAIL("发送邮件失败!");
        }
        //redis设置24小时内，邮箱绑定修改不能超过5次
        //String urlCountKey = "activatedUrlCount_" + UserContextHolder.getUserId();
        //Boolean keyHas = redisService.hasKey(urlCountKey);
        if(keyHas){
            Object count = redisService.get(urlCountKey);
            if (count == null) {
                redisService.set(urlCountKey, 1, DateUtil.getRemainSecondsOneDay(new Date()));
            } else {
                redisService.set(urlCountKey, (int)count + 1, DateUtil.getRemainSecondsOneDay(new Date()));
            }
        } else {
            redisService.set(urlCountKey, 1, DateUtil.getRemainSecondsOneDay(new Date()));
        }
        //redis设置链接失效时间为48小时
        redisService.set(activationUrlStr, UserContextHolder.getUserId(), 48*60*60L);
        //重新发送连接时，删除之前的有效链接,在设置新的
        String keyUserUrl = "activatedUrl_" + UserContextHolder.getUserId();
        Boolean keyHasUserUrl = redisService.hasKey(keyUserUrl);
        if(keyHasUserUrl){
            String keyVal = (String) redisService.get(keyUserUrl);
            //删除上次设置的链接
            redisService.del(keyVal);
            //删除上次设置的链接key
            redisService.del(keyUserUrl);
        }
        redisService.set("activatedUrl_" + UserContextHolder.getUserId(), activationUrlStr, 48*60*60L);
        return BaseResponse.SUCCESS(update);
    }

    /**
     * 查询当前用户是否已激活邮箱
     * @return BaseResponse<Boolean>
     */
    @Override
    public BaseResponse<Boolean> activateEmail() {
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        //查询用户扩展信息
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserContextHolder.getUserId() != null, UserAccountInfo::getUserId, UserContextHolder.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        if(userAccountInfo.getIsEmailActivation().equals(EmailActivationStatusEnum.YES)){
            //已激活
            return BaseResponse.SUCCESS(true);
        } else {
            //未激活
            return BaseResponse.SUCCESS(false);
        }
    }

    /**
     * 导出用户数据，导出当前查询页面数据
     * @param userAccountInfoQueryDto
     */
    @Override
    public void exportExcel(OutputStream outputStream, UserAccountInfoQueryDto userAccountInfoQueryDto) {
        //判断页码和单页条数
        if (0 != userAccountInfoQueryDto.getPage() && userAccountInfoQueryDto.getRows() != 0) {
            PageHelper.startPage(Long.valueOf(userAccountInfoQueryDto.getPage()).intValue(), Long.valueOf(userAccountInfoQueryDto.getRows()).intValue());
        }
        LambdaQueryWrapper<UserAccountInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()),wrapper -> wrapper
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getUserId,
                        userAccountInfoQueryDto.getUserQuery()).or()
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getMobile,
                        userAccountInfoQueryDto.getUserQuery()));
        queryWrapper.eq(userAccountInfoQueryDto.getCertificationStatus() != null, UserAccountInfo::getCertificationStatus, userAccountInfoQueryDto.getCertificationStatus());
        queryWrapper.between((null != userAccountInfoQueryDto.getStartTime() && null != userAccountInfoQueryDto.getEndTime()),
                UserAccountInfo::getCreatedTime, userAccountInfoQueryDto.getStartTime(), userAccountInfoQueryDto.getEndTime());
        queryWrapper.orderByDesc(UserAccountInfo::getCreatedTime);
        //根据用户id或真实姓名查询用户列表数据
        List<UserAccountInfo> userAccountInfoList = userAccountInfoMapper.selectList(queryWrapper);
        List<UserAccountInfoListVo> userAccountInfoListVo = new ArrayList<>();
        userAccountInfoList.forEach(userAccountInfo -> {
            UserAccountInfoListVo vo = new UserAccountInfoListVo();
            BeanUtils.copyProperties(userAccountInfo, vo);
            userAccountInfoListVo.add(vo);
        });
        // 向Excel中写入数据
        EasyExcel.write(outputStream, UserAccountInfoExcel.class)
                .excelType(ExcelTypeEnum.XLSX)
                .useDefaultStyle(false) // 不使用默认风格
                .sheet("平台用户数据") // Sheet 自定义名称
                .doWrite(handleData(userAccountInfoListVo)); // 写入的数据
    }

    /**
     * 查询导出数据列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<List<UserAccountInfoExcel>>
     */
    @Override
    public BaseResponse<List<UserAccountInfoExcel>> findExportList(UserAccountInfoQueryDto userAccountInfoQueryDto) {
        LambdaQueryWrapper<UserAccountInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()),wrapper -> wrapper
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getUserId,
                        userAccountInfoQueryDto.getUserQuery()).or()
                .like(StringUtils.isNotBlank(userAccountInfoQueryDto.getUserQuery()), UserAccountInfo::getMobile,
                        userAccountInfoQueryDto.getUserQuery()));
        queryWrapper.eq(userAccountInfoQueryDto.getCertificationStatus() != null, UserAccountInfo::getCertificationStatus, userAccountInfoQueryDto.getCertificationStatus());
        queryWrapper.between((null != userAccountInfoQueryDto.getStartTime() && null != userAccountInfoQueryDto.getEndTime()),
                UserAccountInfo::getCreatedTime, userAccountInfoQueryDto.getStartTime(), userAccountInfoQueryDto.getEndTime());
        queryWrapper.orderByDesc(UserAccountInfo::getCreatedTime);
        //根据用户id或真实姓名查询用户列表数据
        List<UserAccountInfo> userAccountInfoList = userAccountInfoMapper.selectList(queryWrapper);
        List<UserAccountInfoListVo> userAccountInfoListVo = new ArrayList<>();
        userAccountInfoList.forEach(userAccountInfo -> {
            UserAccountInfoListVo vo = new UserAccountInfoListVo();
            BeanUtils.copyProperties(userAccountInfo, vo);
            userAccountInfoListVo.add(vo);
        });
        return BaseResponse.SUCCESS(handleData(userAccountInfoListVo));
    }

    /**
     * 转换list
     * @param records
     * @return List<UserAccountInfoExcel>
     */
    private List<UserAccountInfoExcel> handleData(List<UserAccountInfoListVo> records) {
        List<UserAccountInfoExcel> list = new ArrayList<>();
        for (UserAccountInfoListVo record : records) {
            UserAccountInfoExcel recordExcel = new UserAccountInfoExcel();
            BeanUtil.copyPropertiesIgnoreNull(record, recordExcel);
            recordExcel.setStatus(record.getStatus().getName());
            recordExcel.setCertificationStatus(record.getCertificationStatus().getName());
            list.add(recordExcel);
        }
        return list;
    }

    /**
     * 修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> updateCertificationStatus(UserAccountInfoDto userAccountInfoDto) {
        //根据用户id查询用户认证详情
        if(userAccountInfoDto.getId() == null && userAccountInfoDto.getUserId() != null){
            Wrapper<UserAccountInfo> queryUserInfoWrapper = new QueryWrapper<UserAccountInfo>().lambda()
                    .eq(UserAccountInfo::getUserId, userAccountInfoDto.getUserId());
            UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(queryUserInfoWrapper);
            //判断认证状态
            if(userAccountInfo != null && CertificationStatusEnum.COMPANY_CERTIFIED.equals(userAccountInfoDto.getCertificationStatus())){
                //当修改状态为个人认证时，用户本身已经进行过企业认证，则将状态改为个人+企业认证
                if(userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.PERSON_CERTIFIED)){
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.PERSON_COMPANY_CERTIFIED);
                }
            }else if(userAccountInfo != null && CertificationStatusEnum.PERSON_CERTIFIED.equals(userAccountInfoDto.getCertificationStatus())){
                //当修改状态为企业认证时，用户本身已经进行过个人认证，则将状态改为个人+企业认证
                if(userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.COMPANY_CERTIFIED)){
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.PERSON_COMPANY_CERTIFIED);
                }
            } else if(userAccountInfo != null && userAccountInfoDto.getCertificationStatus().equals(CertificationStatusEnum.NO_CERTIFIED)){
                //用户撤销认证
                if(userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.COMPANY_CERTIFIED)){

                }
            }
            userAccountInfoDto.setId(userAccountInfo.getId());
        }
        //转换对象
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        userAccountInfo.setId(userAccountInfoDto.getId());
        userAccountInfo.setCertificationStatus(userAccountInfoDto.getCertificationStatus());
        return BaseResponse.SUCCESS(userAccountInfoMapper.updateById(userAccountInfo));
    }

    /**
     * 删除用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> deleteCertificationStatus(UserAccountInfoDto userAccountInfoDto) {
        //根据用户id查询用户认证详情
        if(userAccountInfoDto.getId() == null && userAccountInfoDto.getUserId() != null){
            Wrapper<UserAccountInfo> queryUserInfoWrapper = new QueryWrapper<UserAccountInfo>().lambda()
                    .eq(UserAccountInfo::getUserId, userAccountInfoDto.getUserId());
            UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(queryUserInfoWrapper);
            //判断认证状态
            if(userAccountInfo != null && CertificationStatusEnum.COMPANY_CERTIFIED.equals(userAccountInfoDto.getCertificationStatus())){
                //当删除状态为企业认证时，用户本身已经进行过个人+企业认证，则将状态改为个人认证
                if(userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.PERSON_COMPANY_CERTIFIED)
                        || userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.PERSON_CERTIFIED)){
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.PERSON_CERTIFIED);
                } else if (userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.COMPANY_CERTIFIED)) {
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.NO_CERTIFIED);
                }
            } else if (userAccountInfo != null && CertificationStatusEnum.PERSON_CERTIFIED.equals(userAccountInfoDto.getCertificationStatus())){
                //当删除状态为个人认证时，用户本身已经进行过个人+企业认证，则将状态改为企业认证
                if(userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.PERSON_COMPANY_CERTIFIED)
                        || userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.COMPANY_CERTIFIED)){
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.COMPANY_CERTIFIED);
                } else if (userAccountInfo.getCertificationStatus().equals(CertificationStatusEnum.PERSON_CERTIFIED)) {
                    userAccountInfoDto.setCertificationStatus(CertificationStatusEnum.NO_CERTIFIED);
                }
            }
            userAccountInfoDto.setId(userAccountInfo.getId());
        }
        //转换对象
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        userAccountInfo.setId(userAccountInfoDto.getId());
        userAccountInfo.setCertificationStatus(userAccountInfoDto.getCertificationStatus());
        return BaseResponse.SUCCESS(userAccountInfoMapper.updateById(userAccountInfo));
    }

    /**
     * 重新认证修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> againCertificationStatus(UserAccountInfoDto userAccountInfoDto) {
        //根据用户id查询用户认证详情
        if(userAccountInfoDto.getId() == null && userAccountInfoDto.getUserId() != null){
            Wrapper<UserAccountInfo> queryUserInfoWrapper = new QueryWrapper<UserAccountInfo>().lambda()
                    .eq(UserAccountInfo::getUserId, userAccountInfoDto.getUserId());
            UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(queryUserInfoWrapper);
            userAccountInfoDto.setId(userAccountInfo.getId());
        }
        //转换对象
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        userAccountInfo.setId(userAccountInfoDto.getId());
        userAccountInfo.setCertificationStatus(userAccountInfoDto.getCertificationStatus());
        return BaseResponse.SUCCESS(userAccountInfoMapper.updateById(userAccountInfo));
    }

    /**
     * 根据用户ID,查询用户详情信息
     * @param userId
     * @return BaseResponse<UserAccountInfoVo>
     */
    @Override
    public BaseResponse<UserAccountInfoVo> findUserDetailByUserId(Long userId) {
        //获取上下文用户id
        if(userId == null){
            return BaseResponse.FAIL("用户ID为空!");
        }
        //查询用户基本信息
        LambdaQueryWrapper<UserAccount> wrapper = Wrappers.lambdaQuery(UserAccount.class)
                .eq(UserContextHolder.getUserId() != null, UserAccount::getUserId, userId);
        UserAccount userAccount = userAccountMapper.selectOne(wrapper);
        //查询用户扩展信息
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserContextHolder.getUserId() != null, UserAccountInfo::getUserId, userId);
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        //转化数据
        UserAccountInfoVo vo = new UserAccountInfoVo();
        BeanUtils.copyProperties(userAccountInfo, vo);
        vo.setUserName(userAccount.getUserName());
        vo.setMobile(userAccount.getMobile());
        return BaseResponse.SUCCESS(vo);
    }

    /**
     * 发送邮箱(本地测试)
     * @param userAccountInfoEmailDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> sendEmail(UserAccountInfoEmailDto userAccountInfoEmailDto) {
        //发送邮件
        TemplateEmail templateEmail = new TemplateEmail();
        templateEmail.setFromAddr(fromMailName);
        templateEmail.setToAddr(userAccountInfoEmailDto.getEmail());
        templateEmail.setSubject("您的绑定邮箱已申请成功，请激活！");
        //读取邮件模板内容，并替换相应的值
        templateEmail.setTemplateName("emailTemplate.ftl");
        Map<Object, Object> params = new HashMap<>();
        params.put("mobile", UserContextHolder.getUserName().replaceAll("(\\d{3})\\d{4}(\\d{4})","$1****$2"));
        params.put("emailNew", userAccountInfoEmailDto.getEmail());
        log.info("UserContextHolder:" + JSON.toJSONString(UserContextHolder.getUserContext()));
        // 随机字符串
        String urlRandom = RandomUtil.randomString(30);
        String activationUrlStr = activationEmail + "_" + urlRandom + "_" + UserContextHolder.getUserId();
        params.put("activeUrl", activationUrl + activationUrlStr);
        params.put("sendDate", DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss"));
        templateEmail.setParams(params);
        try {
            iEmailService.sendEmail(templateEmail);
        } catch (IjiamiApplicationException e) {
            e.printStackTrace();
            return BaseResponse.FAIL("发送邮件失败!");
        }
        //redis设置24小时内，邮箱绑定修改不能超过5次
        log.info("userId:" + UserContextHolder.getUserId());
        String urlCountKey = "activatedUrlCount_" + UserContextHolder.getUserId();
        Boolean keyHas = redisService.hasKey(urlCountKey);
        if(keyHas){
            Object count = redisService.get(urlCountKey);
            if (count == null) {
                redisService.set(urlCountKey, 1, DateUtil.getRemainSecondsOneDay(new Date()));
            } else {
                redisService.set(urlCountKey, (int)count + 1, DateUtil.getRemainSecondsOneDay(new Date()));
            }
        } else {
            redisService.set(urlCountKey, 1, DateUtil.getRemainSecondsOneDay(new Date()));
        }
        //redis设置链接失效时间为48小时
        redisService.set(activationUrlStr, UserContextHolder.getUserId(), 48*60*60L);
        return BaseResponse.SUCCESS(1);
    }

    /**
     * 修改个人累积消费金额
     * @param userAccountInfoAmountDto
     * @return BaseResponse<Boolean>
     * @throws AppchaCustomException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public BaseResponse<Boolean> updateTotalAmount(UserAccountInfoAmountDto userAccountInfoAmountDto) throws AppchaCustomException {
        //根据用户id查询用户扩展信息表
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(userAccountInfoAmountDto.getUserId() != null, UserAccountInfo::getUserId, userAccountInfoAmountDto.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        if(userAccountInfo != null){
            //修改账户表累积金额
            userAccountInfoMapper.updateUserAmount(userAccountInfoAmountDto);
            return BaseResponse.SUCCESS(true);
        } else{
            return BaseResponse.FAIL("用户信息未查询到");
        }
    }

    /**
     * 查询当前用户激活邮箱URL是否有效
     * @return BaseResponse<Boolean>
     */
    @Override
    public BaseResponse<Boolean> validEmailUrl() {
        //获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        //查询用户扩展信息
        LambdaQueryWrapper<UserAccountInfo> wrapperInfo = Wrappers.lambdaQuery(UserAccountInfo.class)
                .eq(UserContextHolder.getUserId() != null, UserAccountInfo::getUserId, UserContextHolder.getUserId());
        UserAccountInfo userAccountInfo = userAccountInfoMapper.selectOne(wrapperInfo);
        if(userAccountInfo.getIsEmailActivation().equals(EmailActivationStatusEnum.YES)){
            //已激活
            return BaseResponse.SUCCESS(false);
        } else {
            //未激活
            //查询邮箱激活链接URL是否有效
            String keyUserUrl = "activatedUrl_" + UserContextHolder.getUserId();
            Boolean keyHasUserUrl = redisService.hasKey(keyUserUrl);
            if (keyHasUserUrl) {
                return BaseResponse.SUCCESS(true);
            } else {
                return BaseResponse.SUCCESS(false);
            }
        }
    }

}
