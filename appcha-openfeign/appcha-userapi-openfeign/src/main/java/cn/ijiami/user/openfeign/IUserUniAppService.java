package cn.ijiami.user.openfeign;

import cn.ijiami.common.dto.push.UniAppCidDTO;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 用户充值vip
 * @author dzy
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface IUserUniAppService {


    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/uni-app";

    @ApiOperation(value = "通过userId 获取cid列表", notes = "通过userId 获取cid 可发送的列表")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/cid-user/query")
    BaseResponse<List<String>> queryCidByUser(@RequestParam("userId") Long userId,@RequestParam("messageType") Integer messageType);



    @ApiOperation(value = "绑定cid", notes = "绑定cid")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/cid/store")
    BaseResponse cidStore(@RequestBody UniAppCidDTO uniAppCidDTO);

}
