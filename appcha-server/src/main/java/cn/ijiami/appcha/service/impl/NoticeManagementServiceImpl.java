package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.UserDeviceRelation;
import cn.ijiami.appcha.entity.UserPushManagement;
import cn.ijiami.appcha.mapper.UserDeviceRelationMapper;
import cn.ijiami.appcha.mapper.UserPushManagementMapper;
import cn.ijiami.appcha.service.INoticeManagementService;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.NoticeManagementDTO;
import cn.ijiami.common.dto.NoticeManagementUpdateDTO;
import cn.ijiami.common.enums.PhoneBrandEnum;
import cn.ijiami.common.vo.NoticeManagementVo;
import cn.ijiami.framework.common.response.BaseResponse;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

@Service
public class NoticeManagementServiceImpl implements INoticeManagementService {
    @Resource
    private UserDeviceRelationMapper userDeviceRelationMapper;
    @Resource
    private UserPushManagementMapper userPushManagementMapper;

    @Override
    public BaseResponse<NoticeManagementVo> getNoticeManagement(NoticeManagementDTO noticeManagementDTO) {
        BaseResponse<NoticeManagementVo> response = new BaseResponse<>();
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            return response;
        }
        NoticeManagementVo noticeManagementVo = new NoticeManagementVo();
        noticeManagementVo.setAbnormalTransactionMonitoringStatus(0);
        noticeManagementVo.setSystemNotificationStatus(0);
        if (PhoneBrandEnum.HUAWEI.getBrand().equals(noticeManagementDTO.getPhoneBrand())) {
            //华为特殊处理
            QueryWrapper<UserDeviceRelation> userDeviceRelationQueryWrapper = new QueryWrapper<>();
            userDeviceRelationQueryWrapper.eq("user_id", userId);
            userDeviceRelationQueryWrapper.eq("phone_brand", noticeManagementDTO.getPhoneBrand());
            UserDeviceRelation userDeviceRelation = userDeviceRelationMapper.selectOne(userDeviceRelationQueryWrapper);
            if (Objects.isNull(userDeviceRelation)) {
                response.setData(noticeManagementVo);
                return response;
            }
        }
        QueryWrapper<UserPushManagement> userPushManagementQueryWrapper = new QueryWrapper<>();
        userPushManagementQueryWrapper.eq("user_id", userId);
        UserPushManagement userPushManagement = userPushManagementMapper.selectOne(userPushManagementQueryWrapper);
        if (Objects.isNull(userPushManagement)) {
            response.setData(noticeManagementVo);
            return response;
        }
        noticeManagementVo.setAbnormalTransactionMonitoringStatus(userPushManagement.getAbnormalTransactionMonitoringStatus());
        noticeManagementVo.setSystemNotificationStatus(userPushManagement.getSystemNotificationStatus());
        response.setData(noticeManagementVo);
        return response;
    }

    @Override
    public BaseResponse<Boolean> updateSettings(NoticeManagementUpdateDTO noticeManagementUpdateDTO) {
        BaseResponse<Boolean> response = new BaseResponse<>();
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            response.setData(false);
            return response;
        }
        QueryWrapper<UserDeviceRelation> userDeviceRelationQueryWrapper = new QueryWrapper<>();
        userDeviceRelationQueryWrapper.eq("user_id", userId);
        userDeviceRelationQueryWrapper.eq("phone_brand", noticeManagementUpdateDTO.getPhoneBrand());
        UserDeviceRelation userDeviceRelation = userDeviceRelationMapper.selectOne(userDeviceRelationQueryWrapper);
        if (Objects.nonNull(userDeviceRelation)) {
            userDeviceRelation.setSystemNotificationStatus(noticeManagementUpdateDTO.getSystemNotificationStatus());
            userDeviceRelation.setAbnormalTransactionmonitoringStatus(noticeManagementUpdateDTO.getAbnormalTransactionMonitoringStatus());
            userDeviceRelationMapper.updateById(userDeviceRelation);
        }
        if (!PhoneBrandEnum.HUAWEI.getBrand().equals(noticeManagementUpdateDTO.getPhoneBrand())) {
            //则更新主表
            UserPushManagement userPushManagement = new UserPushManagement();
            userPushManagement.setUserId(userId);
            userPushManagement.setSystemNotificationStatus(noticeManagementUpdateDTO.getSystemNotificationStatus());
            userPushManagement.setAbnormalTransactionMonitoringStatus(noticeManagementUpdateDTO.getAbnormalTransactionMonitoringStatus());
            QueryWrapper<UserPushManagement> updateWrapper = new QueryWrapper<>();
            updateWrapper.eq("user_id", userId);
            userPushManagementMapper.update(userPushManagement, updateWrapper);
        }
        response.setData(true);
        return response;
    }
}
