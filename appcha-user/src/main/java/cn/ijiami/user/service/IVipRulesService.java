package cn.ijiami.user.service;

import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.VipRules;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * vip规则 service接口
 * @author dzy
 */
public interface IVipRulesService extends IService<VipRules> {

    /**
     * 获取vip规则列表
     * @return
     */
    BaseResponse<List<VipRulesVo>> findVipRules();

    /**
     * 根据规则id获取规则详情
     * @param vipRulesId
     * @return
     */
    VipRulesVo findVipRulesDetail(int vipRulesId);

    /**
     * 根据名称获取规则详情
     * @param name
     * @return
     */
    VipRulesVo findVipRulesDetailByName(String name);
}
