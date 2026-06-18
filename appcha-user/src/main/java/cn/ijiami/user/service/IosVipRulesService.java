package cn.ijiami.user.service;

import cn.ijiami.common.vo.IosVipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.IosVipRules;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * ios vip规则 service接口
 * @author dzy
 */
public interface IosVipRulesService  extends IService<IosVipRules> {

    /**
     * 获取vip规则列表
     * @return
     */
    BaseResponse<List<IosVipRulesVo>> findVipRules();
}
