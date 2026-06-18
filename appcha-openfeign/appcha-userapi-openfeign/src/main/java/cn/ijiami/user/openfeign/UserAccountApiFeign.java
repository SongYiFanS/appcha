package cn.ijiami.user.openfeign;

import cn.ijiami.common.dto.UserAccountInfoDto;
import cn.ijiami.common.dto.UserAccountInfoEmailDto;
import cn.ijiami.common.dto.UserAccountInfoQueryDto;
import cn.ijiami.common.vo.UserAccountInfoExcel;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 账户信息Feign
 *
 * @author penghairong
 * @data 2023-04-17
 */
@RefreshScope
@FeignClient(value = "${ijiami-cloud-user-server-name:APPCHA-USER}")
public interface UserAccountApiFeign {

    String CONTEXT_PATH = "/appcha-user";

    String REQUEST_MAPPING = "/userAccountInfo";

    /**
     * 查询用户详情信息
     * @return BaseResponse<UserAccountInfoVo>
     */
    @ApiOperation(value = "查询用户详情信息", notes = "查询用户详情信息")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/findUserDetail")
    BaseResponse<UserAccountInfoVo> findUserDetail();

    /**
     * 保存用户详情信息
     * @param userAccountInfoDto
     * @return BaseResponse
     */
    @ApiOperation(value = "保存用户详情信息", notes = "保存用户详情信息")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/save", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse save(@RequestBody UserAccountInfoDto userAccountInfoDto);

    /**
     * 更新用户详情信息
     * @param userAccountInfoDto
     * @return BaseResponse
     */
    @ApiOperation(value = "更新用户详情信息", notes = "更新用户详情信息")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/update", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse update(@RequestBody UserAccountInfoDto userAccountInfoDto);

    /**
     * 查询用户信息分页列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<CommonPageInfo<UserAccountInfoVo>>
     */
    @ApiOperation(value = "查询用户信息分页列表", notes = "查询用户信息分页列表")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/queryListPage", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<CommonPageInfo<UserAccountInfoVo>> queryListPage(@RequestBody UserAccountInfoQueryDto userAccountInfoQueryDto);

//    @ApiOperation(value = "激活用户邮箱", notes = "激活用户邮箱")
//    @GetMapping(value = "/userEmailActivation/{url}")
//    BaseResponse<UserEmailAvtiveVo> userEmailActivation(@PathVariable("url") String url);

    /**
     * 检查邮箱是否已被绑定（true: 已绑定；false：未绑定）
     * @param email
     * @return BaseResponse<Boolean>
     */
    @ApiOperation(value = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）", notes = "检查邮箱是否已被绑定（true: 已绑定；false：未绑定）")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/checkEmail/{email}")
    BaseResponse<Boolean> checkEmail(@PathVariable("email") String email);

    /**
     * 激活用户邮箱
     * @param url
     * @return String
     */
    @ApiOperation(value = "激活用户邮箱", notes = "激活用户邮箱")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/userEmailActivation/{url}")
    String userEmailActivation(@PathVariable("url") String url);

    /**
     * 开启或关闭用户邮箱提醒（status 1：开启；2：关闭）
     * @param status
     * @return BaseResponse<Integer>
     */
    @ApiOperation(value = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）", notes = "开启或关闭用户邮箱提醒（status 1：开启；2：关闭）")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/userEmailCall/{status}")
    BaseResponse<Integer> userEmailCall(@PathVariable("status") Integer status);

    /**
     * 绑定邮箱
     * @param userAccountInfoEmailDto
     * @return BaseResponse<Integer>
     */
    @ApiOperation(value = "绑定邮箱", notes = "绑定邮箱")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/bindEmail", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Integer> bindEmail(@RequestBody UserAccountInfoEmailDto userAccountInfoEmailDto);

    /**
     * 查询当前用户是否已激活邮箱
     * @return BaseResponse<Boolean>
     */
    @ApiOperation(value = "查询当前用户是否已激活邮箱", notes = "查询当前用户是否已激活邮箱")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/activateEmail")
    BaseResponse<Boolean> activateEmail();

//    @ApiOperation(value = "导出用户信息列表", notes = "导出用户信息列表")
//    @PostMapping(value = "/exportList")
//    void exportList(@RequestBody UserAccountInfoQueryDto userAccountInfoQueryDto);

    /**
     * 查询导出用户信息列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<List<UserAccountInfoExcel>>
     */
    @ApiOperation(value = "查询导出用户信息列表", notes = "查询导出用户信息列表")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/findExportList")
    BaseResponse<List<UserAccountInfoExcel>> findExportList(@RequestBody UserAccountInfoQueryDto userAccountInfoQueryDto);

    /**
     * 修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @ApiOperation(value = "修改用户信息的认证状态", notes = "修改用户信息的认证状态")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/updateCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Integer> updateCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto);

    /**
     * 删除用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @ApiOperation(value = "删除用户信息的认证状态", notes = "删除用户信息的认证状态")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/deleteCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Integer> deleteCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto);


    /**
     * 重新认证修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    @ApiOperation(value = "重新认证修改用户信息的认证状态", notes = "重新认证修改用户信息的认证状态")
    @PostMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/againCertificationStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    BaseResponse<Integer> againCertificationStatus(@RequestBody UserAccountInfoDto userAccountInfoDto);

    /**
     * 根据用户ID,查询用户详情信息
     * @param userId
     * @return BaseResponse<UserAccountInfoVo>
     */
    @ApiOperation(value = "根据用户ID,查询用户详情信息", notes = "根据用户ID,查询用户详情信息")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/findUserDetaildByUserId/{userId}")
    BaseResponse<UserAccountInfoVo> findUserDetailByUserId(@PathVariable("userId") Long userId);

    /**
     * 查询当前用户激活邮箱URL是否有效(true:有效；false:无效)
     * @return BaseResponse<Boolean>
     */
    @ApiOperation(value = "查询当前用户激活邮箱URL是否有效(true:有效；false:无效)", notes = "查询当前用户激活邮箱Url是否有效(true:有效；false:无效)")
    @GetMapping(value =  CONTEXT_PATH + REQUEST_MAPPING +"/validEmailUrl")
    BaseResponse<Boolean> validEmailUrl();

}
