package cn.ijiami.appcha.rest.goods;

import cn.ijiami.common.vo.IosVipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IosVipRulesService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * ios vip规则前端控制器
 * @author dzy
 */
@RestController
@RequestMapping("/iosVipRules")
@Api(tags = {"ios vip规则前端控制器"})
@Slf4j
public class IosVipRulesController {

    @Autowired
    private IosVipRulesService iosVipRulesService;

    @ApiOperation(value = "查询ios vip规则列表", notes = "查询ios vip规则列表")
    @GetMapping(value = "/findVipRulesList")
    public BaseResponse<List<IosVipRulesVo>> findVipRulesList() {
        return iosVipRulesService.findVipRulesList();
    }

}
