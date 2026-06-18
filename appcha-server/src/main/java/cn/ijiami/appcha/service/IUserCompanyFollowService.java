package cn.ijiami.appcha.service;

import cn.ijiami.common.dto.*;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import cn.ijiami.common.vo.UserCompanyFollowQueryStatusVo;
import cn.ijiami.common.vo.UserCompanyFollowQueryVo;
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
public interface IUserCompanyFollowService {
    /**
     * 关注公司分页
     *
     * @param userCompanyFollowQueryDTO
     * @return
     */
    PageListResult<UserCompanyFollowQueryVo> queryListPage(UserCompanyFollowQueryDTO userCompanyFollowQueryDTO);


    /**
     * 关注异动记录
     *
     * @param userCompanyFollowChangeDTO
     * @return
     */
    PageListResult<FocusChangeRecordVO> companyIndexChangeRecord(UserCompanyFollowChangePageDTO userCompanyFollowChangeDTO);

    /**
     * 关注公司
     *
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse focusCompany(UserCompanyFollowAddDTO userCompanyFollowAddDTO);

    /**
     * 查询用户是否关注公司
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse<UserCompanyFollowQueryStatusVo> focusCompanyStatus(UserCompanyFollowAddDTO userCompanyFollowAddDTO);

    /**
     * 取消关注公司
     *
     * @param userCompanyFollowAddDTO
     * @return
     */
    BaseResponse cancelCompany(UserCompanyFollowCancelDTO userCompanyFollowCancelDTO);



    /**
     * 更新公司指数信息 进行异动记录生成
     */
    //提供接口测试
    void companyTaskTest(Long userId,Boolean push);
}
