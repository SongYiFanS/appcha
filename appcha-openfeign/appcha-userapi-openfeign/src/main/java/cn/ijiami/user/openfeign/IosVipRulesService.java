package cn.ijiami.user.openfeign;


import cn.ijiami.common.vo.IosVipRulesVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * ios vip规则列表
 * @author dzy
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface IosVipRulesService {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/iosVipRules";

    @ApiOperation(value = "查询vip规则列表", notes = "查询vip规则列表")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/findVipRulesList")
    BaseResponse<List<IosVipRulesVo>> findVipRulesList();


}
