package cn.ijiami.user.openfeign;

import cn.ijiami.common.dto.UserLoginLogQueryDto;
import cn.ijiami.common.vo.UserLoginLogVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 账户信息Feign
 *
 * @author penghairong
 * @data 2023-04-17
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface UserLoginLogApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/userLoginLog";

    /**
     * 查询用户信息分页列表
     * @param userLoginLogQueryDto
     * @return BaseResponse<CommonPageInfo<UserLoginLogVo>>
     */
    @ApiOperation(value = "查询用户信息分页列表", notes = "查询用户信息分页列表")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<UserLoginLogVo>> queryListPage(@RequestBody UserLoginLogQueryDto userLoginLogQueryDto);

    /**
     * 查询客户是否为当天第一次登录(true:是；false：否)
     * @return BaseResponse<Boolean>
     */
    @ApiOperation(value = "查询客户是否为当天第一次登录(true:是；false：否)", notes = "查询客户是否为当天第一次登录(true:是；false：否)")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/queryUserLogFrist")
    BaseResponse<Boolean> queryUserLogFrist();

}