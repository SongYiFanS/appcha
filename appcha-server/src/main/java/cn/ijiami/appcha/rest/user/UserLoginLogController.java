package cn.ijiami.appcha.rest.user;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserLoginLogQueryDto;
import cn.ijiami.common.vo.UserLoginLogVo;
import cn.ijiami.framework.common.enums.HttpStatusEnum;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.UserLoginLogApiFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 客户登录日志管理接口controller
 * @author penghairong
 * @data 2023-03-17
 */
@Slf4j
@RestController
@RequestMapping("/userAccountInfo")
@Api(value = "/userAccountInfo",tags = {"用户登录日志控制器"})
public class UserLoginLogController {

    @Autowired
    private UserLoginLogApiFeign userLoginLogApiFeign;

    @ApiOperation(value = "查询客户登录记录分页列表", notes = "查询客户登录记录分页列表")
    @PostMapping(value = "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<UserLoginLogVo>> queryListPage(@RequestBody UserLoginLogQueryDto userLoginLogQueryDto){
        userLoginLogQueryDto.setUserId(UserContextHolder.getUserId());
        return userLoginLogApiFeign.queryListPage(userLoginLogQueryDto);
    }

    @ApiOperation(value = "查询客户是否为每日第一次登录，并提交认证信息(true:是；false：否)", notes = "查询客户是否为每日第一次登录，并提交认证信息(true:是；false：否)")
    @GetMapping(value = "/queryUserLogFrist")
    public BaseResponse<Boolean> queryUserLogFrist(){
        // 查询用户是否为美日第一次登录
        BaseResponse<Boolean> userLoginResp = userLoginLogApiFeign.queryUserLogFrist();
        boolean ifUserLogin = true;
        if (userLoginResp != null && userLoginResp.getData() != null) {
            ifUserLogin = userLoginResp.getData();
        } else {
            // 接口返回报错
            if(userLoginResp.getStatus() != HttpStatusEnum.SUCCESS.getValue() && StringUtils.isNotEmpty(userLoginResp.getMessage())){
               return BaseResponse.FAIL(userLoginResp.getMessage());
            }
        }
        // 查询用户是否提交或已经进行个人认证或企业认证
        boolean ifUserCertification = false;
        // 用户未提交或未通过个人认证或企业认证（只判断已提交、已通过）每日首次登录平台，则返回true
        if (ifUserCertification) {
            return BaseResponse.SUCCESS(false);
        } else {
            if (ifUserLogin) {
                return BaseResponse.SUCCESS(true);
            } else {
                return BaseResponse.SUCCESS(false);
            }
        }
    }
}
