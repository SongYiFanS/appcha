package cn.ijiami.appcha.rest.user;

import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.UserAccountInfoDto;
import cn.ijiami.common.dto.UserAccountInfoEmailDto;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.framework.common.enums.HttpStatusEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.UserAccountApiFeign;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

/**
 * 用户扩展信息(客户端)controller
 *
 * @author penghairong
 * @data 2023-03-17
 */
@Slf4j
@RestController
@RequestMapping("/userAccountInfo")
@Api(value = "/userAccountInfo",tags = {"用户扩展信息(客户端)控制器"})
public class UserAccountInfoController {

    @Autowired
    private UserAccountApiFeign userAccountApiFeign;

    @ApiOperation(value = "查询用户详情信息", notes = "查询用户详情信息")
    @GetMapping(value = "/findUserDetail")
    public BaseResponse<UserAccountInfoVo> findUserDetail(){
        // 获取上下文用户id
        if(UserContextHolder.getUserId() == null){
            return BaseResponse.FAIL("用户未登录!");
        }
        BaseResponse<UserAccountInfoVo> baseResponse = userAccountApiFeign.findUserDetail();
        // 判断接口返回值
        if (baseResponse != null && baseResponse.getData() != null) {
            UserAccountInfoVo vo = baseResponse.getData();
            // 设置用户是否有提交认证记录（true:有；false:无）
            return BaseResponse.SUCCESS(vo);
        } else {
            return BaseResponse.FAIL("查询用户信息失败！");
        }
    }

    @ApiOperation(value = "保存用户详情信息", notes = "保存用户详情信息")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse save(@RequestBody UserAccountInfoDto userAccountInfoDto){
        return userAccountApiFeign.save(userAccountInfoDto);
    }

    @ApiOperation(value = "更新用户详情信息", notes = "更新用户详情信息")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse update(@RequestBody UserAccountInfoDto userAccountInfoDto){
        return userAccountApiFeign.update(userAccountInfoDto);
    }

    @ApiOperation(value = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）", notes = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）")
    @GetMapping(value = "/checkEmail/{email}")
    public BaseResponse<Boolean> checkEmail(@ApiParam(name = "email", value = "邮箱号", required = true) @PathVariable("email") String email){
        return userAccountApiFeign.checkEmail(email);
    }

    @ApiOperation(value = "激活用户邮箱", notes = "激活用户邮箱")
    @GetMapping(value = "/userEmailActivation/{url}")
    public String userEmailActivation(@ApiParam("url链接") @PathVariable("url") String url){
        return userAccountApiFeign.userEmailActivation(url);
    }

    @ApiOperation(value = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）", notes = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）")
    @GetMapping(value = "/userEmailCall/{status}")
    public BaseResponse<Integer> userEmailCall(@ApiParam(name = "status", value = "状态值", required = true) @PathVariable("status") Integer status){
        return userAccountApiFeign.userEmailCall(status);
    }

    @ApiOperation(value = "绑定邮箱", notes = "绑定邮箱")
    @PostMapping(value = "/bindEmail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> bindEmail(@RequestBody UserAccountInfoEmailDto userAccountInfoEmailDto){
        return userAccountApiFeign.bindEmail(userAccountInfoEmailDto);
    }

    @ApiOperation(value = "查询当前用户是否已激活邮箱（true: 已激活；false：未激活）", notes = "查询当前用户是否已激活邮箱（true: 已激活；false：未激活）")
    @GetMapping(value = "/activateEmail")
    public BaseResponse<Boolean> activateEmail(){
        return userAccountApiFeign.activateEmail();
    }

    @ApiOperation(value = "查询当前用户激活邮箱URL是否有效(true:有效；false:无效)", notes = "查询当前用户激活邮箱Url是否有效(true:有效；false:无效)")
    @GetMapping(value = "/validEmailUrl")
    public BaseResponse<Boolean> validEmailUrl(){
        return userAccountApiFeign.validEmailUrl();
    }

}
