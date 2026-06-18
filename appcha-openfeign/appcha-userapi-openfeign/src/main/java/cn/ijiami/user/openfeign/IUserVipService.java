package cn.ijiami.user.openfeign;

import cn.ijiami.common.dto.UserReceiveVipDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OldNewUserVo;
import cn.ijiami.common.vo.UserVipVo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户充值vip
 * @author dzy
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface IUserVipService {


    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/userVip";

    @ApiOperation(value = "添加用户vip", notes = "添加用户vip")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/saveUserVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> saveUserVip(@RequestBody @Valid UserVipDTO userVipDTO);

    @ApiOperation(value = "添加用户vip", notes = "添加用户vip")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/saveIosUserVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> saveIosUserVip(@RequestBody @Valid UserVipDTO userVipDTO);

    @ApiOperation(value = "修改用户为非vip", notes = "修改用户为非vip")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/updateUserVip/{userId}")
    BaseResponse<Boolean> updateUserVip(@RequestBody @Valid Long userId);

    @ApiOperation(value = "添加用户vip", notes = "添加用户vip")
    @PostMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/userReceiveVip", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Boolean> userReceiveVip(@RequestBody @Valid UserReceiveVipDTO userReceiveVipDTO);

    @ApiOperation(value = "检查是否是vip", notes = "检查是否是vip")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/oldUserReceiveVipList/{userId}")
    BaseResponse<List<OldNewUserVo>> oldUserReceiveVipList(@PathVariable Long userId);


    @ApiOperation(value = "检查是否是vip", notes = "检查是否是vip")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/checkUserVip/{userId}")
    BaseResponse<Boolean> checkUserVip(@PathVariable Long userId);

    @ApiOperation(value = "获取用户vip详情", notes = "获取用户vip详情")
    @GetMapping(value = CONTEXT_PATH + REQUEST_MAPPING +"/getUserUserVipDetail/{userId}")
    BaseResponse<UserVipVo> getUserUserVipDetail(@PathVariable Long userId);
}
