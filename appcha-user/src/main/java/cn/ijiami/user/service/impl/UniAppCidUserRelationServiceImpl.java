package cn.ijiami.user.service.impl;

import cn.ijiami.common.dto.push.UniAppCidDTO;
import cn.ijiami.common.dto.push.UniAppUserCidDTO;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.common.enums.PhoneBrandEnum;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.entity.UniAppCidUserRelation;
import cn.ijiami.user.entity.UserDeviceRelation;
import cn.ijiami.user.entity.UserPushManagement;
import cn.ijiami.user.mapper.UniAppCidUserRelationMapper;
import cn.ijiami.user.mapper.UserDeviceRelationMapper;
import cn.ijiami.user.mapper.UserPushManagementMapper;
import cn.ijiami.user.service.IUniAppCidUserRelationService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * uniappcid 用户关联表 服务实现类
 * </p>
 *
 * @author hj
 * @since 2026-05-06
 */
@Slf4j
@Service
public class UniAppCidUserRelationServiceImpl implements IUniAppCidUserRelationService {
    @Resource
    UniAppCidUserRelationMapper uniAppCidUserRelationMapper;
    @Resource
    UserPushManagementMapper userPushManagementMapper;
    @Resource
    UserDeviceRelationMapper userDeviceRelationMapper;

    @Override
    public BaseResponse sava(UniAppCidDTO uniAppCidDTO) {
        QueryWrapper<UniAppCidUserRelation> uniAppCidUserRelationQueryWrapper = new QueryWrapper<>();
        uniAppCidUserRelationQueryWrapper.eq("cid", uniAppCidDTO.getCid());
        uniAppCidUserRelationQueryWrapper.eq("delete_time", 0L);
        UniAppCidUserRelation uniAppCidUserRelation = uniAppCidUserRelationMapper.selectOne(uniAppCidUserRelationQueryWrapper);
        if (Objects.isNull(uniAppCidUserRelation)) {
            //新增
            UniAppCidUserRelation uniAppCidUserRelationAdd = new UniAppCidUserRelation();
            uniAppCidUserRelationAdd.setCid(uniAppCidDTO.getCid());
            uniAppCidUserRelationAdd.setCreateTime(LocalDateTime.now());
            uniAppCidUserRelationAdd.setUpdateTime(LocalDateTime.now());
            try {
                uniAppCidUserRelationMapper.insert(uniAppCidUserRelationAdd);
            } catch (DuplicateKeyException e) {
                log.error("cid重复{}", uniAppCidDTO.getCid());
            } catch (Exception e) {
                log.error("保存cid异常{}", uniAppCidDTO.getCid(), e);
            }

        } else {
            //置空userId
            uniAppCidUserRelation.setUserId(0L);
            uniAppCidUserRelation.setUpdateTime(LocalDateTime.now());
            uniAppCidUserRelationMapper.updateById(uniAppCidUserRelation);
        }
        return BaseResponse.OK();

    }

    @Override
    public void bindUser(UniAppUserCidDTO uniAppUserCidDTO) {
        try {
            //查询cid
            QueryWrapper<UniAppCidUserRelation> uniAppCidUserRelationQueryWrapper = new QueryWrapper<>();
            uniAppCidUserRelationQueryWrapper.and(wrapper -> wrapper.eq("user_id", uniAppUserCidDTO.getUserId()).or().eq("cid", uniAppUserCidDTO.getCid()));
            uniAppCidUserRelationQueryWrapper.eq("delete_time", 0L);
            UniAppCidUserRelation uniAppCidUserRelation = uniAppCidUserRelationMapper.selectOne(uniAppCidUserRelationQueryWrapper);
            if (Objects.isNull(uniAppCidUserRelation)) {
                log.error("cid不存在{}", JSONObject.toJSONString(uniAppCidUserRelation));
                uniAppCidUserRelation = new UniAppCidUserRelation();
                uniAppCidUserRelation.setCid(uniAppUserCidDTO.getCid());
                uniAppCidUserRelation.setUserId(uniAppUserCidDTO.getUserId());
                uniAppCidUserRelation.setCreateTime(LocalDateTime.now());
                uniAppCidUserRelation.setUpdateTime(LocalDateTime.now());
                uniAppCidUserRelationMapper.insert(uniAppCidUserRelation);
            } else {
                uniAppCidUserRelation.setUserId(uniAppUserCidDTO.getUserId());
                uniAppCidUserRelation.setCid(uniAppUserCidDTO.getCid());
                uniAppCidUserRelation.setUpdateTime(LocalDateTime.now());
                uniAppCidUserRelationMapper.updateById(uniAppCidUserRelation);
            }
            //设置是否推送信息
            //查询是否存在关注推送管理
            QueryWrapper<UserPushManagement> userPushManagementQueryWrapper = new QueryWrapper<>();
            userPushManagementQueryWrapper.eq("user_id", uniAppUserCidDTO.getUserId());
            UserPushManagement userPushManagement = userPushManagementMapper.selectOne(userPushManagementQueryWrapper);
            if (Objects.isNull(userPushManagement)) {
                userPushManagement = new UserPushManagement();
                userPushManagement.setUserId(uniAppUserCidDTO.getUserId());
                userPushManagement.setSystemNotificationStatus(1);
                userPushManagement.setCreateTime(LocalDateTime.now());
                userPushManagement.setModifyTime(LocalDateTime.now());
                userPushManagementMapper.insert(userPushManagement);
            }
            //查询品牌管理
            QueryWrapper<UserDeviceRelation> userDeviceRelationQueryWrapper = new QueryWrapper<>();
            userDeviceRelationQueryWrapper.eq("user_id", uniAppUserCidDTO.getUserId());
            userDeviceRelationQueryWrapper.eq("phone_brand", uniAppUserCidDTO.getPhoneBrand());
            UserDeviceRelation userDeviceRelation = userDeviceRelationMapper.selectOne(userDeviceRelationQueryWrapper);
            if (Objects.isNull(userDeviceRelation)) {
                userDeviceRelation = new UserDeviceRelation();
                if (!PhoneBrandEnum.HUAWEI.getBrand().equals(uniAppUserCidDTO.getPhoneBrand())) {
                    userDeviceRelation.setAbnormalTransactionmonitoringStatus(userPushManagement.getAbnormalTransactionMonitoringStatus());
                    userDeviceRelation.setSystemNotificationStatus(userPushManagement.getSystemNotificationStatus());
                }else {
                    userDeviceRelation.setSystemNotificationStatus(0);
                }
                userDeviceRelation.setUserId(uniAppUserCidDTO.getUserId());
                userDeviceRelation.setPhoneBrand(uniAppUserCidDTO.getPhoneBrand());
                userDeviceRelation.setCreateTime(LocalDateTime.now());
                userDeviceRelation.setModifyTime(LocalDateTime.now());
                userDeviceRelation.setCid(uniAppUserCidDTO.getCid());
                BeanUtils.copyProperties(uniAppUserCidDTO, userDeviceRelation);
                userDeviceRelationMapper.insert(userDeviceRelation);
            } else {
                if (!PhoneBrandEnum.HUAWEI.getBrand().equals(uniAppUserCidDTO.getPhoneBrand())) {
                    userDeviceRelation.setAbnormalTransactionmonitoringStatus(userPushManagement.getAbnormalTransactionMonitoringStatus());
                    userDeviceRelation.setSystemNotificationStatus(userPushManagement.getSystemNotificationStatus());
                }
                userDeviceRelation.setModifyTime(LocalDateTime.now());
                userDeviceRelation.setCid(uniAppUserCidDTO.getCid());
                BeanUtils.copyProperties(uniAppUserCidDTO, userDeviceRelation);
                userDeviceRelationMapper.updateById(userDeviceRelation);
            }

        } catch (Exception e) {
            log.error("绑定用户与cid异常{}", JSONObject.toJSONString(uniAppUserCidDTO));
        }

    }

    @Override
    public void unbindUser(UniAppUserCidDTO uniAppUserCidDTO) {
        try {
            //查询cid
            QueryWrapper<UniAppCidUserRelation> uniAppCidUserRelationQueryWrapper = new QueryWrapper<>();
            uniAppCidUserRelationQueryWrapper.eq("user_id", uniAppUserCidDTO.getUserId());
            uniAppCidUserRelationQueryWrapper.eq("delete_time", 0L);
            UniAppCidUserRelation uniAppCidUserRelation = uniAppCidUserRelationMapper.selectOne(uniAppCidUserRelationQueryWrapper);
            if (Objects.isNull(uniAppCidUserRelation)) {
                log.error("cid关联不存在{}", JSONObject.toJSONString(uniAppCidUserRelation));
                return;
            }
            uniAppCidUserRelation.setUpdateTime(LocalDateTime.now());
            uniAppCidUserRelation.setDeleteTime(System.currentTimeMillis());
            uniAppCidUserRelationMapper.updateById(uniAppCidUserRelation);
        } catch (Exception e) {
            log.error("解绑用户与cid异常{}", JSONObject.toJSONString(uniAppUserCidDTO));
        }

    }

    @Override
    public BaseResponse<List<String>> queryUidByUser(Long userId,Integer messageType) {
        QueryWrapper<UniAppCidUserRelation> uniAppCidUserRelationQueryWrapper = new QueryWrapper<>();
        uniAppCidUserRelationQueryWrapper.eq("user_id", userId);
        uniAppCidUserRelationQueryWrapper.eq("delete_time", 0L);
        List<UniAppCidUserRelation> uniAppCidUserRelations = uniAppCidUserRelationMapper.selectList(uniAppCidUserRelationQueryWrapper);
        if (CollectionUtils.isEmpty(uniAppCidUserRelations)) {
            return BaseResponse.OK();
        }
        //查询这部分cid 对应的设备是否发送信息
        List<String> cids = uniAppCidUserRelations.stream().map(UniAppCidUserRelation::getCid).collect(Collectors.toList());
        QueryWrapper<UserDeviceRelation> userDeviceRelationQueryWrapper = new QueryWrapper<>();
        userDeviceRelationQueryWrapper.in("cid", cids);
        List<UserDeviceRelation> userDeviceRelations = userDeviceRelationMapper.selectList(userDeviceRelationQueryWrapper);
        if (CollectionUtils.isEmpty(userDeviceRelations)) {
            return BaseResponse.OK();
        }
        if(messageType.equals(MessageTypeEnum.SUBSCRIBE.getValue())){
            //筛选 abnormal_transaction_monitoring_status
        }
        if (messageType.equals(MessageTypeEnum.SYSTEM.getValue())){
            // 筛选system_notification_status
        }
        List<String> cidsResult=new ArrayList<>();
        //过滤出是否有除华为的其他品牌
        List<UserDeviceRelation> otherBrand = userDeviceRelations.stream().filter(userDeviceRelation -> !PhoneBrandEnum.HUAWEI.getBrand().equals(userDeviceRelation.getPhoneBrand())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(otherBrand)) {
            //查询
            QueryWrapper<UserPushManagement> userPushManagementQueryWrapper = new QueryWrapper<>();
            userPushManagementQueryWrapper.in("user_id", userId);
            if(messageType.equals(MessageTypeEnum.SUBSCRIBE.getValue())){
                //筛选 abnormal_transaction_monitoring_status
                userPushManagementQueryWrapper.in("abnormal_transaction_monitoring_status", 1);
            }
            if(messageType.equals(MessageTypeEnum.SYSTEM.getValue())){
                //筛选
                userPushManagementQueryWrapper.in("system_notification_status", 1);
            }
            UserPushManagement userPushManagement = userPushManagementMapper.selectOne(userPushManagementQueryWrapper);
            if (Objects.nonNull(userPushManagement)){
                cidsResult.addAll(otherBrand.stream().map(UserDeviceRelation::getCid).collect(Collectors.toList()));
            }
        }
        //筛选
        List<UserDeviceRelation> huaweiBrand = userDeviceRelations.stream().filter(userDeviceRelation -> PhoneBrandEnum.HUAWEI.getBrand().equals(userDeviceRelation.getPhoneBrand())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(huaweiBrand)){
            if(messageType.equals(MessageTypeEnum.SUBSCRIBE.getValue())&&huaweiBrand.get(0).getAbnormalTransactionmonitoringStatus().equals(1)){
                cidsResult.add(huaweiBrand.get(0).getCid());
            }
            if(messageType.equals(MessageTypeEnum.SYSTEM.getValue())&&huaweiBrand.get(0).getSystemNotificationStatus().equals(1)){
                cidsResult.add(huaweiBrand.get(0).getCid());
            }
        }
        return BaseResponse.SUCCESS(uniAppCidUserRelations.stream().map(UniAppCidUserRelation::getCid).collect(Collectors.toList()));
    }
}
