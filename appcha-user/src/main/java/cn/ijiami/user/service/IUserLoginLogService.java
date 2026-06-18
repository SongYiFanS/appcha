package cn.ijiami.user.service;

import cn.ijiami.common.dto.UserLoginLogDto;
import cn.ijiami.common.dto.UserLoginLogQueryDto;
import cn.ijiami.common.vo.UserLoginLogVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.ijiami.framework.common.response.BaseResponse;

import java.util.List;

/**
 * 账户登录日志信息service
 *
 * @author penghairong
 * @data 2023-05-25
 */
public interface IUserLoginLogService {

    /**
     * 保存账户登录日志
     * @param userLoginLogDto
     * @return BaseResponse<Integer>
     */
    BaseResponse<Integer> save(UserLoginLogDto userLoginLogDto);

    /**
     * 查询账户登录日志列表(全部)
     * @param userLoginLogQueryDto
     * @return BaseResponse<List<UserLoginLogVo>>
     */
    BaseResponse<List<UserLoginLogVo>> queryList(UserLoginLogQueryDto userLoginLogQueryDto);

    /**
     * 查询账户登录日志分页列表
     * @param userLoginLogQueryDto
     * @return BaseResponse<CommonPageInfo<UserLoginLogVo>>
     */
    BaseResponse<CommonPageInfo<UserLoginLogVo>> queryListPage(UserLoginLogQueryDto userLoginLogQueryDto);

    /**
     * 查询客户是否为当天第一次登录
     * @return BaseResponse<Boolean>
     */
    BaseResponse<Boolean> queryUserLogFrist();

}