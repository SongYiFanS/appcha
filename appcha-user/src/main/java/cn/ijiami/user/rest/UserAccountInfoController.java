package cn.ijiami.user.rest;

import cn.ijiami.common.dto.UserAccountInfoDto;
import cn.ijiami.common.dto.UserAccountInfoEmailDto;
import cn.ijiami.common.dto.UserAccountInfoQueryDto;
import cn.ijiami.common.vo.UserAccountInfoListVo;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.UserAccountInfo;
import cn.ijiami.user.excel.UserAccountInfoExcel;
import cn.ijiami.user.service.IUserAccountInfoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户扩展信息管理接口controller
 *
 * @author penghairong
 * @data 2023-03-17
 */
@Slf4j
@RestController
@RequestMapping("/userAccountInfo")
@Api(value = "/userAccountInfo",tags = {"用户扩展信息管理控制器"})
public class UserAccountInfoController {

    @Autowired
    private IUserAccountInfoService userAccountInfoService;

    @ApiOperation(value = "查询用户详情信息", notes = "查询用户详情信息")
    @GetMapping(value = "/findUserDetail")
    public BaseResponse<UserAccountInfoVo> findUserDetail(){
        return userAccountInfoService.findUserDetail();
    }

    @ApiOperation(value = "保存用户详情信息", notes = "保存用户详情信息")
    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse save(@RequestBody UserAccountInfoDto userAccountInfoDto){
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        BeanUtils.copyProperties(userAccountInfoDto, userAccountInfo);
        return userAccountInfoService.save(userAccountInfoDto);
    }

    @ApiOperation(value = "更新用户详情信息", notes = "更新用户详情信息")
    @PostMapping(value = "/update", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse update(@RequestBody UserAccountInfoDto userAccountInfoDto){
        UserAccountInfo userAccountInfo = new UserAccountInfo();
        BeanUtils.copyProperties(userAccountInfoDto, userAccountInfo);
        return userAccountInfoService.update(userAccountInfoDto);
    }

    @ApiOperation(value = "查询用户信息分页列表", notes = "查询用户信息分页列表")
    @PostMapping(value = "/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<CommonPageInfo<UserAccountInfoListVo>> queryListPage(@RequestBody UserAccountInfoQueryDto userAccountInfoQueryDto){
        return userAccountInfoService.queryListPage(userAccountInfoQueryDto);
    }

    @ApiOperation(value = "激活用户邮箱", notes = "激活用户邮箱")
    @GetMapping(value = "/userEmailActivation/{url}")
    public String userEmailActivation(@ApiParam(name = "url", value = "url链接", required = true) @PathVariable("url") String url){
        return userAccountInfoService.userEmailActivation(url);
    }

    @ApiOperation(value = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）", notes = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）")
    @GetMapping(value = "/userEmailCall/{status}")
    public BaseResponse<Integer> userEmailCall(@ApiParam(name = "status", value = "状态值", required = true) @PathVariable("status") Integer status){
        return userAccountInfoService.userEmailCall(status);
    }

    @ApiOperation(value = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）", notes = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）")
    @GetMapping(value = "/checkEmail/{email}")
    public BaseResponse<Boolean> checkEmail(@ApiParam(name = "email", value = "邮箱号", required = true) @PathVariable("email") String email){
        return userAccountInfoService.checkEmail(email);
    }

    @ApiOperation(value = "绑定邮箱", notes = "绑定邮箱")
    @PostMapping(value = "/bindEmail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> bindEmail(@RequestBody UserAccountInfoEmailDto userAccountInfoEmailDto){
        return userAccountInfoService.bindEmail(userAccountInfoEmailDto);
    }

    @ApiOperation(value = "查询当前用户是否已激活邮箱", notes = "查询当前用户是否已激活邮箱")
    @GetMapping(value = "/activateEmail")
    public BaseResponse<Boolean> activateEmail(){
        return userAccountInfoService.activateEmail();
    }

    @ApiOperation(value = "修改用户信息的认证状态", notes = "修改用户信息的认证状态")
    @PostMapping(value = "/updateCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> updateCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto){
        return userAccountInfoService.updateCertificationStatus(userAccountInfoDto);
    }

    @ApiOperation(value = "删除用户信息的认证状态", notes = "删除用户信息的认证状态")
    @PostMapping(value = "/deleteCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> deleteCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto){
        return userAccountInfoService.deleteCertificationStatus(userAccountInfoDto);
    }

    @ApiOperation(value = "重新认证修改用户信息的认证状态", notes = "重新认证修改用户信息的认证状态")
    @PostMapping(value = "/againCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> againCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto){
        return userAccountInfoService.againCertificationStatus(userAccountInfoDto);
    }

    @ApiOperation(value = "查询导出用户信息列表", notes = "查询导出用户信息列表")
    @PostMapping(value = "/findExportList")
    public BaseResponse<List<UserAccountInfoExcel>> findExportList(@RequestBody UserAccountInfoQueryDto userAccountInfoQueryDto) {
        return userAccountInfoService.findExportList(userAccountInfoQueryDto);
    }

    @ApiOperation(value = "根据用户ID,查询用户详情信息", notes = "根据用户ID,查询用户详情信息")
    @GetMapping(value = "/findUserDetaildByUserId/{userId}")
    public BaseResponse<UserAccountInfoVo> findUserDetailByUserId(@ApiParam(name = "userId", value = "用户id", required = true) @PathVariable("userId") Long userId){
        return userAccountInfoService.findUserDetailByUserId(userId);
    }

    @ApiOperation(value = "测试发送邮件", notes = "测试发送邮件")
    @PostMapping(value = "/sendEmail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public BaseResponse<Integer> sendEmail(@RequestBody UserAccountInfoEmailDto userAccountInfoEmailDto){
        return userAccountInfoService.sendEmail(userAccountInfoEmailDto);
    }


    @ApiOperation(value = "查询当前用户激活邮箱URL是否有效(true:有效；false:无效)", notes = "查询当前用户激活邮箱Url是否有效(true:有效；false:无效)")
    @GetMapping(value = "/validEmailUrl")
    public BaseResponse<Boolean> validEmailUrl(){
        return userAccountInfoService.validEmailUrl();
    }
}
