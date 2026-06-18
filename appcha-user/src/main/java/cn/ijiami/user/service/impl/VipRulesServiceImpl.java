package cn.ijiami.user.service.impl;

import cn.hutool.core.convert.Convert;
import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.VipRules;
import cn.ijiami.user.mapper.VipRulesMapper;
import cn.ijiami.user.service.IVipRulesService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * vip规则实现类
 */
@Slf4j
@Service
public class VipRulesServiceImpl extends ServiceImpl<VipRulesMapper, VipRules> implements IVipRulesService {

    /**
     * 获取vip规则列表
     * @return
     */
    @Override
    public BaseResponse<List<VipRulesVo>> findVipRules() {
        List<VipRules> list = list();
        List<VipRulesVo> voList = Convert.toList(VipRulesVo.class, list);
        return BaseResponse.SUCCESS(voList);
    }


    /**
     * 根据规则id获取规则详情
     * @param vipRulesId
     * @return
     */
    @Override
    public VipRulesVo findVipRulesDetail(int vipRulesId) {
        VipRules vipRules = super.getById(vipRulesId);
        VipRulesVo vipRulesVo = new VipRulesVo();
        BeanUtils.copyProperties(vipRules, vipRulesVo);
        return vipRulesVo;
    }


    @Override
    public VipRulesVo findVipRulesDetailByName(String name) {
        LambdaQueryWrapper<VipRules> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VipRules::getVipName,name);
        VipRules vipRules = getOne(queryWrapper);
        VipRulesVo vipRulesVo = new VipRulesVo();
        BeanUtils.copyProperties(vipRules, vipRulesVo);
        return vipRulesVo;
    }
}
