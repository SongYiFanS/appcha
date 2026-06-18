package cn.ijiami.user.service.impl;

import cn.hutool.core.convert.Convert;
import cn.ijiami.common.vo.IosVipRulesVo;
import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.IosVipRules;
import cn.ijiami.user.mapper.IosVipRulesMapper;
import cn.ijiami.user.service.IosVipRulesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * ios vip规则实现类
 */
@Slf4j
@Service
public class IosVipRulesServiceImpl extends ServiceImpl<IosVipRulesMapper, IosVipRules> implements IosVipRulesService {

    /**
     * 获取ios vip规则列表
     * @return
     */
    @Override
    public BaseResponse<List<IosVipRulesVo>> findVipRules() {
        List<IosVipRules> list = list();
        List<IosVipRulesVo> voList = Convert.toList(IosVipRulesVo.class, list);
        return BaseResponse.SUCCESS(voList);
    }

}
