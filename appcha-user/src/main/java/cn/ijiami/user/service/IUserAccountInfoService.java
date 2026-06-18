package cn.ijiami.user.service;

import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.common.dto.UserAccountInfoAmountDto;
import cn.ijiami.common.dto.UserAccountInfoDto;
import cn.ijiami.common.dto.UserAccountInfoEmailDto;
import cn.ijiami.common.dto.UserAccountInfoQueryDto;
import cn.ijiami.common.vo.UserAccountInfoListVo;
import cn.ijiami.common.vo.UserAccountInfoVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.excel.UserAccountInfoExcel;

import java.io.OutputStream;
import java.util.List;

/**
 * 账户信息service
 *
 * @author penghairong
 * @data 2023-03-17
 */
public interface IUserAccountInfoService {

    /**
     * 查询用户详情
     * @return BaseResponse<UserAccountInfoVo>
     */
    BaseResponse<UserAccountInfoVo> findUserDetail();

    /**
     * 保存
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> save(UserAccountInfoDto userAccountInfoDto);

    /**
     * 更新修改
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> update(UserAccountInfoDto userAccountInfoDto);

    /**
     * 查询列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<CommonPageInfo<UserAccountInfoListVo>>
     */
    BaseResponse<CommonPageInfo<UserAccountInfoListVo>> queryListPage(UserAccountInfoQueryDto userAccountInfoQueryDto);

    /**
     * 激活用户邮箱
     * @param url
     * @return String
     */
    String userEmailActivation(String url);

    /**
     * 开启用户邮箱提醒
     * @param status
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> userEmailCall(Integer status);

    /**
     * 修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> updateCertificationStatus(UserAccountInfoDto userAccountInfoDto);

    /**
     * 删除用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> deleteCertificationStatus(UserAccountInfoDto userAccountInfoDto);

    /**
     * 重新认证修改用户信息的认证状态
     * @param userAccountInfoDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> againCertificationStatus(UserAccountInfoDto userAccountInfoDto);

    /**
     * 检查邮箱是否已被绑定
     * @param email
     * @return BaseResponse<Boolean>
     */
    BaseResponse<Boolean> checkEmail(String email);

    /**
     * 绑定邮箱
     * @param userAccountInfoEmailDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> bindEmail(UserAccountInfoEmailDto userAccountInfoEmailDto);

    /**
     * 查询当前用户是否已激活邮箱
     * @return BaseResponse<Boolean>
     */
    BaseResponse<Boolean> activateEmail();

    /**
     * 导出用户数据，导出当前查询页面数据
     * @param userAccountInfoQueryDto
     */
    void exportExcel(OutputStream outputStream, UserAccountInfoQueryDto userAccountInfoQueryDto);

    /**
     * 查询导出数据列表
     * @param userAccountInfoQueryDto
     * @return BaseResponse<List<UserAccountInfoExcel>>
     */
    BaseResponse<List<UserAccountInfoExcel>> findExportList(UserAccountInfoQueryDto userAccountInfoQueryDto);

    /**
     * 根据用户ID,查询用户详情信息
     * @param userId
     * @return BaseResponse<UserAccountInfoVo>
     */
    BaseResponse<UserAccountInfoVo> findUserDetailByUserId(Long userId);

    /**
     * 发送邮箱(本地测试)
     * @param userAccountInfoEmailDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> sendEmail(UserAccountInfoEmailDto userAccountInfoEmailDto);

    /**
     * 修改个人累积消费金额
     * @param userAccountInfoAmountDto
     * @return BaseResponse<Boolean>
     * @throws AppchaCustomException
     */
    BaseResponse<Boolean> updateTotalAmount(UserAccountInfoAmountDto userAccountInfoAmountDto) throws AppchaCustomException;

    /**
     * 查询当前用户激活邮箱URL是否有效
     * @return BaseResponse<Boolean>
     */
    BaseResponse<Boolean> validEmailUrl();

}