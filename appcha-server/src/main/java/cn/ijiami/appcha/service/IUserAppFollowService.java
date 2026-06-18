package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.UserAppFollowAddDTO;
import cn.ijiami.common.dto.UserAppFollowCancelDTO;
import cn.ijiami.common.dto.UserAppFollowChangePageDTO;
import cn.ijiami.common.dto.UserAppFollowQueryDTO;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import cn.ijiami.common.vo.UserAppFollowQueryPageVo;
import cn.ijiami.common.vo.UserAppFollowQueryStatusVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.zyn.framework.web.domain.PageListResult;

/**
 * <p>
 * 用户关注公司表 服务类
 * </p>
 *
 * @author hj
 * @since 2026-04-22
 */
public interface IUserAppFollowService {


    /**
     * 关注应用
     *
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse focusApp(UserAppFollowAddDTO userCompanyFollowAddDTO);

    /**
     * 取消关注应用
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse cancelApp(UserAppFollowCancelDTO userAppFollowCancelDTO);

    /**
     * 查询用户是否关注应用
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse<UserAppFollowQueryStatusVo> focusAppStatus(UserAppFollowAddDTO userCompanyFollowAddDTO);

    /**
     * 用户关注应用列表
     * @param userAppFollowQueryDTO
     * @return
     */
    PageListResult<UserAppFollowQueryPageVo> queryListPage(UserAppFollowQueryDTO userAppFollowQueryDTO);

    /**
     * 用户关注应用异动记录分页
     * @param userAppFollowChangePageDTO
     * @return
     */
    PageListResult<FocusChangeRecordVO> appIndexChangeRecord(UserAppFollowChangePageDTO userAppFollowChangePageDTO);



    /**
     * 应用定时任务 生成异动记录
     */
    void appTaskTest(Long userId,Boolean push);
}
