package cn.ijiami.user.rest;

import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.VipRules;
import cn.ijiami.user.service.IVipRulesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * vip规则前端控制器
 * @author dzy
 */
@Api(tags = {"vip规则前端控制器"})
@RestController
@RequestMapping("/vipRules")
@Slf4j
public class VipRulesController {

    @Autowired
    private IVipRulesService vipRulesService;

    @ApiOperation(value = "查询vip规则列表", notes = "查询免费商品信息列表")
    @GetMapping(value = "/findVipRulesList")
    public BaseResponse<List<VipRulesVo>> findVipRulesList() {
        return vipRulesService.findVipRules();
    }

    @ApiOperation(value = "获取vip规则详情", notes = "获取vip规则详情")
    @GetMapping(value = "/findVipRulesById/{id}")
    public VipRulesVo findVipRulesDetail(@PathVariable Integer id){
        return vipRulesService.findVipRulesDetail(id);
    }

    @ApiOperation(value = "通过名称获取vip规则详情", notes = "通过名称获取vip规则详情")
    @GetMapping(value = "/findVipRulesByName/{name}")
    public VipRulesVo findVipRulesDetailByName(@PathVariable String name){
        return vipRulesService.findVipRulesDetailByName(name);
    }
}
