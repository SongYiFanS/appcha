package cn.ijiami.user.service.impl;

import cn.hutool.core.convert.Convert;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserLoginLogDto;
import cn.ijiami.common.dto.UserLoginLogQueryDto;
import cn.ijiami.common.vo.UserLoginLogVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.UserLoginLog;
import cn.ijiami.user.mapper.UserLoginLogMapper;
import cn.ijiami.user.service.IUserLoginLogService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 账户登录日志信息service实现类
 *
 * @author penghairong
 * @data 2023-05-25
 */
@Slf4j
@Service
public class UserLoginLogServiceImpl extends ServiceImpl<UserLoginLogMapper, UserLoginLog> implements IUserLoginLogService {

    @Autowired
    private UserLoginLogMapper userLoginLogMapper;

    /**
     * 保存账户登录日志
     * @param userLoginLogDto
     * @return BaseResponse<Integer>
     */
    @Override
    public BaseResponse<Integer> save(UserLoginLogDto userLoginLogDto) {
        //转换对象
        UserLoginLog userLoginLog = new UserLoginLog();
        BeanUtils.copyProperties(userLoginLogDto, userLoginLog);
        return BaseResponse.SUCCESS(userLoginLogMapper.insert(userLoginLog));
    }

    /**
     * 查询账户登录日志列表(全部)
     * @param userLoginLogQueryDto
     * @return BaseResponse<List<UserLoginLogVo>>
     */
    @Override
    public BaseResponse<List<UserLoginLogVo>> queryList(UserLoginLogQueryDto userLoginLogQueryDto) {
        LambdaQueryWrapper<UserLoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userLoginLogQueryDto.getUserId() != null, UserLoginLog::getUserId, userLoginLogQueryDto.getUserId());
        List<UserLoginLog> list = list(queryWrapper);
        List<UserLoginLogVo> listVo = new ArrayList<>();
        list.forEach(UserLoginLog -> {
            UserLoginLogVo vo = new UserLoginLogVo();
            BeanUtils.copyProperties(UserLoginLog, vo);
            listVo.add(vo);
        });
        return BaseResponse.SUCCESS(listVo);
    }

    /**
     * 查询账户登录日志分页列表
     * @param userLoginLogQueryDto
     * @return BaseResponse<CommonPageInfo<UserLoginLogVo>>
     */
    @Override
    public BaseResponse<CommonPageInfo<UserLoginLogVo>> queryListPage(UserLoginLogQueryDto userLoginLogQueryDto) {
        //判断页码和单页条数
        if (0 != userLoginLogQueryDto.getPage() && userLoginLogQueryDto.getRows() != 0) {
            PageHelper.startPage(Long.valueOf(userLoginLogQueryDto.getPage()).intValue(), Long.valueOf(userLoginLogQueryDto.getRows()).intValue());
        }
        LambdaQueryWrapper<UserLoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userLoginLogQueryDto.getUserId() != null, UserLoginLog::getUserId, userLoginLogQueryDto.getUserId());
        queryWrapper.orderByDesc(UserLoginLog::getLoginTime);
        List<UserLoginLog> list = list(queryWrapper);
        PageInfo<UserLoginLog> pageInfo = new PageInfo<>(list);
        CommonPageInfo<UserLoginLogVo> commonPageInfo = Convert.convert(CommonPageInfo.class, pageInfo);
        return BaseResponse.SUCCESS(commonPageInfo);
    }

    /**
     * 查询客户是否为当天第一次登录
     * @return BaseResponse<Boolean>
     */
    @Override
    public BaseResponse<Boolean> queryUserLogFrist(){
        LambdaQueryWrapper<UserLoginLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserContextHolder.getUserId() != null, UserLoginLog::getUserId, UserContextHolder.getUserId());
        //当天有效时间
        LocalDateTime localDateTime = LocalDateTime.now();
        String localDate = DateTimeFormatter.ofPattern("yyyy-MM-dd").format(localDateTime);
        queryWrapper.ge(UserLoginLog::getLoginTime, localDate + " 00:00:00");
        queryWrapper.le(UserLoginLog::getLoginTime, localDate + " 23:59:59");
        queryWrapper.orderByDesc(UserLoginLog::getLoginTime);
        List<UserLoginLog> list = list(queryWrapper);
        //用户登录进入系统后在查询，所以记录数要大于2
        if (list != null && list.size() > 2) {
            return BaseResponse.SUCCESS(false);
        } else {
            return BaseResponse.SUCCESS(true);
        }
    }
}
