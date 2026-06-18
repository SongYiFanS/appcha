package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.AppVersion;
import cn.ijiami.appcha.mapper.AppVersionMapper;
import cn.ijiami.appcha.service.AppVersionService;
import cn.ijiami.common.vo.AppVersionVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author dzy
 */
@Service
public class AppVersionServiceImpl implements AppVersionService {

    @Autowired
    private AppVersionMapper appVersionMapper;

    @Override
    public AppVersionVO getAppVersion(String appType) throws Exception {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("app_type",appType);
        queryWrapper.orderByDesc("create_time");
        queryWrapper.last("limit 1");
        AppVersion appVersion = appVersionMapper.selectOne(queryWrapper);
        AppVersionVO appVersionVO = new AppVersionVO();
        BeanUtils.copyProperties(appVersion,appVersionVO);
        return appVersionVO;
    }
}
