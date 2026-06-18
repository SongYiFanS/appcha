package cn.ijiami.user.service;

import cn.ijiami.common.dto.UserReceiveVipDTO;
import cn.ijiami.common.dto.UserVipDTO;
import cn.ijiami.common.vo.OldNewUserVo;
import cn.ijiami.common.vo.UserVipVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.OldNewUser;
import cn.ijiami.user.entity.UserVip;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IUserVipService extends IService<UserVip> {

    /**
     * 添加用户的vip
     * @param userVipDTO
     */
    void saveUserVip(UserVipDTO userVipDTO);

    /**
     * 修改用户vip
     * @param userId
     */
    void updateUserVip(Long userId);

    /**
     * 添加ios用户的vip
     * @param userVipDTO
     */
    void saveIosUserVip(UserVipDTO userVipDTO);

    /**
     * 用户免费领取vip
     * @param userReceiveVipDTO
     * @return
     */
    Boolean userReceiveVip(UserReceiveVipDTO userReceiveVipDTO);


    /**
     * 老用户邀新赠送会员
     */
     void oldUserReceiveVip(Long oldUserId);


    /**
     * 老用户邀请会员列表
     */
    List<OldNewUserVo> oldUserReceiveVipList(Long userId);

    /**
     * 查询用户是否vip
     * @param userId
     * @return
     */
    BaseResponse<Boolean> checkUserVip(Long userId);


    /**
     * 查询用户vip详情
     * @param userId
     * @return
     */
    BaseResponse<UserVipVo> getUserUserVipDetail(Long userId);
}
