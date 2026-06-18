package cn.ijiami.user.service.impl;

import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserReceiveVipDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OldNewUserVo;
import cn.ijiami.common.vo.UserVipVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.IosVipRules;
import cn.ijiami.user.entity.OldNewUser;
import cn.ijiami.user.entity.UserVip;
import cn.ijiami.user.entity.VipRules;
import cn.ijiami.user.mapper.IosVipRulesMapper;
import cn.ijiami.user.mapper.OldNewUserMapper;
import cn.ijiami.user.mapper.UserVipMapper;
import cn.ijiami.user.service.IUserVipService;
import cn.ijiami.user.service.IVipRulesService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 用户vip实现类
 */
@Slf4j
@Service
public class UserVipServiceImpl extends ServiceImpl<UserVipMapper, UserVip> implements IUserVipService {

    @Autowired
    private IVipRulesService vipRulesService;

    @Autowired
    private IosVipRulesMapper iosVipRulesMapper;

    @Autowired
    private OldNewUserMapper oldNewUserMapper;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 添加用户的vip
     * @param userVipDTO
     */
    @Override
    public void saveUserVip(UserVipDTO userVipDTO){
        if(userVipDTO.getVipRulesId() == null){
            throw new AppchaCustomException("vip规则id不能为空！");
        }
        log.info("规则id" + userVipDTO.getVipRulesId());
        VipRules vipRules = vipRulesService.getById(userVipDTO.getVipRulesId());
        if(vipRules == null){
            throw new AppchaCustomException("未获取到该vip规则");
        }

        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId,userVipDTO.getUserId());
        UserVip userVip = getOne(queryWrapper);
        LocalDateTime current = LocalDateTime.now();
        Integer vipYear = vipRules.getVipYear();
        if(userVip != null){
            LocalDateTime dateTime = userVip.getVipEffectTime();
            int timesSize = userVip.getTimesSize();
            BigDecimal totalAmount = userVip.getTotalAmount();
            if(dateTime.compareTo(current) > 0){
                dateTime = Objects.nonNull(vipYear) ? dateTime.plusYears(vipYear) :dateTime.plusMonths(vipRules.getVipMonth());
                Long days = ChronoUnit.DAYS.between(current,dateTime) + 1;
                totalAmount = totalAmount.add(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
                timesSize = timesSize + 1;
                userVip.setVipEffectDay(days);
                userVip.setVipEffectTime(dateTime);
                userVip.setTimesSize(timesSize);
                userVip.setTotalAmount(totalAmount);
                userVip.setStatus(1);
                userVip.setUpdatedBy(userVipDTO.getUserId());
                userVip.setUpdatedTime(current);
                userVip.setVipLevel(getVipLevel(totalAmount));
            }else{
                LocalDateTime newDateTime = Objects.nonNull(vipYear) ? current.plusYears(vipYear) : current.plusMonths(vipRules.getVipMonth());
                totalAmount = totalAmount.add(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
                userVip.setVipEffectTime(newDateTime);
                userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,newDateTime) + 1);
                userVip.setTotalAmount(totalAmount);
                userVip.setTimesSize(timesSize + 1);
                userVip.setUpdatedBy(userVipDTO.getUserId());
                userVip.setUpdatedTime(current);
                userVip.setStatus(1);
                userVip.setVipLevel(getVipLevel(totalAmount));
            }
        }else {
            userVip = new UserVip();
            LocalDateTime dateTime = Objects.nonNull(vipYear) ? current.plusYears(vipYear) : current.plusMonths(vipRules.getVipMonth());
            userVip.setUserId(userVipDTO.getUserId());
            userVip.setVipEffectTime(dateTime);
            userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,dateTime) + 1);
            userVip.setTotalAmount(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
            userVip.setTimesSize(1);
            userVip.setCreatedBy(userVipDTO.getUserId());
            userVip.setCreatedTime(current);
            userVip.setStatus(1);
            userVip.setVipLevel(getVipLevel(vipRules.getVipAmount()));
        }
        saveOrUpdate(userVip);
    }

    /**
     * 添加用户的vip
     * @param userVipDTO
     */
    @Override
    public void saveIosUserVip(UserVipDTO userVipDTO){
        if(userVipDTO.getIosVipRulesId() == null){
            throw new AppchaCustomException("ios vip规则id不能为空！");
        }
        log.info("规则id" + userVipDTO.getIosVipRulesId());
        IosVipRules vipRules = iosVipRulesMapper.selectById(userVipDTO.getIosVipRulesId());
        if(vipRules == null){
            throw new AppchaCustomException("未获取到该vip规则");
        }

        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId,userVipDTO.getUserId());
        UserVip userVip = getOne(queryWrapper);
        LocalDateTime current = LocalDateTime.now();
        Integer vipYear = vipRules.getVipYear();
        if(userVip != null){
            LocalDateTime dateTime = userVip.getVipEffectTime();
            int timesSize = userVip.getTimesSize();
            BigDecimal totalAmount = userVip.getTotalAmount();
            if(dateTime.compareTo(current) > 0){
                dateTime = Objects.nonNull(vipYear) ? dateTime.plusYears(vipYear) :dateTime.plusMonths(vipRules.getVipMonth());
                Long days = ChronoUnit.DAYS.between(current,dateTime) + 1;
                totalAmount = totalAmount.add(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
                timesSize = timesSize + 1;
                userVip.setVipEffectDay(days);
                userVip.setVipEffectTime(dateTime);
                userVip.setTimesSize(timesSize);
                userVip.setTotalAmount(totalAmount);
                userVip.setStatus(1);
                userVip.setUpdatedBy(userVipDTO.getUserId());
                userVip.setUpdatedTime(current);
                userVip.setVipLevel(getVipLevel(totalAmount));
            }else{
                LocalDateTime newDateTime = Objects.nonNull(vipYear) ? current.plusYears(vipYear) : current.plusMonths(vipRules.getVipMonth());
                totalAmount = totalAmount.add(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
                userVip.setVipEffectTime(newDateTime);
                userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,newDateTime) + 1);
                userVip.setTotalAmount(totalAmount);
                userVip.setTimesSize(timesSize + 1);
                userVip.setUpdatedBy(userVipDTO.getUserId());
                userVip.setUpdatedTime(current);
                userVip.setStatus(1);
                userVip.setVipLevel(getVipLevel(totalAmount));
            }
        }else {
            userVip = new UserVip();
            LocalDateTime dateTime = Objects.nonNull(vipYear) ? current.plusYears(vipYear) : current.plusMonths(vipRules.getVipMonth());
            userVip.setUserId(userVipDTO.getUserId());
            userVip.setVipEffectTime(dateTime);
            userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,dateTime) + 1);
            userVip.setTotalAmount(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount());
            userVip.setTimesSize(1);
            userVip.setCreatedBy(userVipDTO.getUserId());
            userVip.setCreatedTime(current);
            userVip.setStatus(1);
            userVip.setVipLevel(getVipLevel(vipRules.getDiscountAmount() != null ? vipRules.getDiscountAmount() : vipRules.getVipAmount()));
        }
        saveOrUpdate(userVip);
    }


    @Override
    public void updateUserVip(Long userId) {
        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId,userId);
        UserVip userVip = getOne(queryWrapper);
        LocalDateTime current = LocalDateTime.now();
        if(userVip != null){
            userVip.setVipEffectTime(current);
            userVip.setUpdatedTime(current);
            saveOrUpdate(userVip);
        }
    }

    /**
     * 用户免费领取vip
     * @param userReceiveVipDTO
     * @return
     */
    @Override
    public Boolean userReceiveVip(UserReceiveVipDTO userReceiveVipDTO) {
        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId,userReceiveVipDTO.getUserId());
        if(userReceiveVipDTO.getType() != null){
            queryWrapper.eq(UserVip::getType,userReceiveVipDTO.getType());
        }
        UserVip userVip = getOne(queryWrapper);
        if(userVip != null){
            return false;
        }
        LocalDateTime current = LocalDateTime.now();
        LocalDateTime dateTime = current.plusDays(3);
        userVip = new UserVip();
        userVip.setUserId(userReceiveVipDTO.getUserId());
        userVip.setVipEffectTime(dateTime);
        userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,dateTime) + 1);
        userVip.setVipEffectMonth(1);
        userVip.setTotalAmount(BigDecimal.valueOf(0));
        userVip.setTimesSize(0);
        userVip.setCreatedBy(userReceiveVipDTO.getUserId());
        userVip.setCreatedTime(current);
        userVip.setStatus(1);
        userVip.setVipLevel(0);
        saveOrUpdate(userVip);
        return true;
    }


    @Override
    public void oldUserReceiveVip(Long oldUserId) {
        //1.检查老用户是否已赠送过3次会员
        QueryWrapper<OldNewUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("old_user_id",oldUserId);
        Long count = oldNewUserMapper.selectCount(queryWrapper);
        if(count < 3){
            //2.检查用户会员是否过期
            LambdaQueryWrapper<UserVip> userVipWrapper = new LambdaQueryWrapper<>();
            userVipWrapper.eq(UserVip::getUserId, oldUserId);
            userVipWrapper.eq(UserVip::getStatus,1);
            userVipWrapper.ge(UserVip::getVipEffectTime, LocalDateTime.now());
            Long vipCount = count(userVipWrapper);
            if(vipCount > 0){
                UserVip userVip = getOne(userVipWrapper);
                LocalDateTime dateTime = userVip.getVipEffectTime();
                dateTime = dateTime.plusMonths(1);
                userVip.setVipEffectTime(dateTime);
                saveOrUpdate(userVip);
            }else {
                //用户会员已过期或者非会员
                LambdaQueryWrapper<UserVip> checkUserVipWrapper= new  LambdaQueryWrapper<>();
                checkUserVipWrapper.eq(UserVip::getUserId, oldUserId);
                UserVip userVip = getOne(checkUserVipWrapper);
                if(userVip != null){
                    //用户会员已过期或者注销过
                    userVip.setStatus(1);
                    userVip.setVipEffectTime(LocalDateTime.now().plusMonths(1));
                    saveOrUpdate(userVip);
                }else {
                    LocalDateTime current = LocalDateTime.now();
                    LocalDateTime dateTime = current.plusMonths(1);
                    userVip = new UserVip();
                    userVip.setUserId(oldUserId);
                    userVip.setVipEffectTime(dateTime);
                    userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,dateTime) + 1);
                    userVip.setVipEffectMonth(1);
                    userVip.setTotalAmount(BigDecimal.valueOf(0));
                    userVip.setTimesSize(0);
                    userVip.setCreatedBy(oldUserId);
                    userVip.setCreatedTime(LocalDateTime.now());
                    userVip.setStatus(1);
                    userVip.setVipLevel(0);
                    saveOrUpdate(userVip);
                }
            }
        }
    }


    /**
     * 老用户邀请会员列表
     * @param userId
     * @return
     */
    @Override
    public List<OldNewUserVo> oldUserReceiveVipList(Long userId) {
        QueryWrapper<OldNewUser> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("old_user_id",userId);
        queryWrapper.orderByAsc("created_time");
        queryWrapper.last("limit 3");

        List<OldNewUser> oldNewUserList = oldNewUserMapper.selectList(queryWrapper);
        List<OldNewUserVo> oldNewUserVos = new ArrayList<>();
        if(!CollectionUtils.isEmpty(oldNewUserList)){
            for(OldNewUser oldNewUser : oldNewUserList){
                OldNewUserVo oldNewUserVo = new OldNewUserVo();
                oldNewUserVo.setId(oldNewUser.getId());
                oldNewUserVo.setCreatedTime(oldNewUser.getCreatedTime().format(formatter));
                oldNewUserVos.add(oldNewUserVo);
            }
        }
        return oldNewUserVos;
    }

    /**
     * 检查用户是否vip
     * @param userId
     * @return
     */
    @Override
    public BaseResponse<Boolean> checkUserVip(Long userId) {
        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId, userId);
        queryWrapper.eq(UserVip::getStatus,1);
        queryWrapper.ge(UserVip::getVipEffectTime, LocalDateTime.now());
        return BaseResponse.SUCCESS(count(queryWrapper) > 0);
    }

    /**
     * 获取用户vip详情
     * @param userId
     * @return
     */
    @Override
    public BaseResponse<UserVipVo> getUserUserVipDetail(Long userId) {
        LambdaQueryWrapper<UserVip> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserVip::getUserId,userId);
        UserVip userVip = getOne(queryWrapper);
        if(null != userVip){
            LocalDateTime current = LocalDateTime.now();
            LocalDateTime dateTime = userVip.getVipEffectTime();
            userVip.setVipEffectDay(ChronoUnit.DAYS.between(current,dateTime) + 1);
            userVip.setVipEffectMonth(Integer.parseInt(String.valueOf(ChronoUnit.MONTHS.between(current,dateTime) + 1)));
            saveOrUpdate(userVip);
            UserVipVo userVipVo = new UserVipVo();
            BeanUtils.copyProperties(userVip, userVipVo);
            return BaseResponse.SUCCESS(userVipVo);
        }else {
            return BaseResponse.FAIL("获取不到用户vip详情");
        }
    }

    public int getVipLevel(BigDecimal totalAmount){
        int vipLevel = 0;
        BigDecimal a = new BigDecimal("3000");
        BigDecimal b = new BigDecimal("10000");
        BigDecimal c = new BigDecimal("30000");
        int aResult = totalAmount.compareTo(a);
        int bResult = totalAmount.compareTo(b);
        int cResult = totalAmount.compareTo(c);
        if (aResult >= 0) {
            vipLevel = 1;
        }
        if(bResult >= 0){
            vipLevel = 2;
        }
        if(cResult >= 0){
            vipLevel = 3;
        }
        return vipLevel;
    }

    public static void main(String[] args) {
//        DateTime dateTime = DateUtil.offsetMonth(new DateTime(), 5);
//        LocalDateTime current = LocalDateTime.now();
//        current = current.plusMonths(1);
//        System.out.println(DateUtil.toLocalDateTime(dateTime));
//        System.out.println(current);
//        System.out.println(ChronoUnit.MONTHS.between(LocalDateTime.now(),current) + 1);
//        System.out.println(current.compareTo( LocalDateTime.now()));

        BigDecimal ratio = BigDecimal.ONE;
        System.out.println(ratio.intValue());
        BigDecimal money = new BigDecimal(360);
        System.out.println(money.intValue());
    }
}
