package cn.ijiami.appcha.rest.goods;

import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IVipRulesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * vip规则前端控制器
 * @author dzy
 */
@RestController
@RequestMapping("/vipRules")
@Api(tags = {"vip规则前端控制器"})
@Slf4j
public class VipRulesController {

    @Autowired
    private IVipRulesService vipRulesService;

    @ApiOperation(value = "查询vip规则列表", notes = "查询vip规则列表")
    @GetMapping(value = "/findVipRulesList")
    public BaseResponse<List<VipRulesVo>> findVipRulesList() {
        return vipRulesService.findVipRulesList();
    }

    @ApiOperation(value = "通过名称获取vip规则详情", notes = "通过名称获取vip规则详情")
    @GetMapping(value = "/findVipRulesByName/{name}")
    public VipRulesVo findVipRulesDetailByName(@PathVariable String name){
        return vipRulesService.findVipRulesDetailByName(name);
    }
}
