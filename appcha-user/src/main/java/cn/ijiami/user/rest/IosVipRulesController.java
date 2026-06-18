package cn.ijiami.user.rest;


import cn.ijiami.common.vo.IosVipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.service.IosVipRulesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * vip规则前端控制器
 * @author dzy
 */
@Api(tags = {"ios vip规则前端控制器"})
@RestController
@RequestMapping("/iosVipRules")
@Slf4j
public class IosVipRulesController {

    @Autowired
    private IosVipRulesService iosVipRulesService;

    @ApiOperation(value = "查询vip规则列表", notes = "查询免费商品信息列表")
    @GetMapping(value = "/findVipRulesList")
    public BaseResponse<List<IosVipRulesVo>> findVipRulesList() {
        return iosVipRulesService.findVipRules();
    }


}
