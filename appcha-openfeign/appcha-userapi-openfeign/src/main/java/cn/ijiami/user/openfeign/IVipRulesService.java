package cn.ijiami.user.openfeign;

import cn.ijiami.common.vo.VipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * vip规则列表
 * @author dzy
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface IVipRulesService {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/vipRules";

    @ApiOperation(value = "查询vip规则列表", notes = "查询vip规则列表")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/findVipRulesList")
    BaseResponse<List<VipRulesVo>> findVipRulesList();

    @ApiOperation(value = "获取vip规则详情", notes = "获取vip规则详情")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING + "/findVipRulesById/{id}")
    VipRulesVo findVipRulesDetail(@PathVariable Integer id);

    @ApiOperation(value = "获取vip规则详情", notes = "获取vip规则详情")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING + "/findVipRulesByName/{name}")
    VipRulesVo findVipRulesDetailByName(@PathVariable String name);
}
