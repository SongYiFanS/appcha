package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.constant.FocusConstant;
import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.entity.armp.channel.ChannelInfo;
import cn.ijiami.appcha.mapper.UserAppFollowMapper;
import cn.ijiami.appcha.mapper.UserAppFollowVersionChangeRecordMapper;
import cn.ijiami.appcha.mapper.UserAppFollowVersionMapper;
import cn.ijiami.appcha.mapper.armp.channel.ChannelInfoMapper;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.IMessageRecordService;
import cn.ijiami.appcha.service.IUniAppPushService;
import cn.ijiami.appcha.service.IUserAppFollowService;
import cn.ijiami.appcha.util.NumberFormatUtil;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.enums.MessageSourceEnum;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.common.search.CategoryEntityInfo;
import cn.ijiami.common.search.CompanyEntity;
import cn.ijiami.common.vo.FocusChangeRecordVO;
import cn.ijiami.common.vo.UserAppFollowQueryPageVo;
import cn.ijiami.common.vo.UserAppFollowQueryStatusVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserUniAppService;
import cn.ijiami.user.openfeign.IUserVipService;
import cn.zyn.framework.web.domain.PageListResult;
import cn.zyn.framework.web.domain.PageTable;
import cn.zyn.framework.web.page.PageList;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户关注公司表 服务实现类
 * </p>
 *
 * @author hj
 * @since 2026-04-22
 */
@Slf4j
@Service
public class UserAppFollowServiceImpl implements IUserAppFollowService {
    @Resource
    IUserVipService userVipService;
    @Resource
    UserAppFollowMapper userAppFollowMapper;
    @Resource
    UserAppFollowVersionChangeRecordMapper userAppFollowVersionChangeRecordMapper;
    @Resource
    UserAppFollowVersionMapper userAppFollowVersionMapper;
    @Resource
    IAppSearchService iAppSearchService;
    @Resource
    ChannelInfoMapper channelInfoMapper;
    @Resource
    IUniAppPushService iUniAppPushService;
    @Resource
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    IMessageRecordService iMessageRecordService;
    @Resource
    IUserUniAppService iUserUniAppService;
    //异动消息 应用
    private final String APP_CHANGE_PUSH_KEY = "app_change_push_key";
    //异动消息 应用 消息推送
    private final String APP_CHANGE_PUSH_TASK_KEY = "app_change_push_task_key";
    //异动消息 应用 消息生产
    private final String APP_CHANGE_TASK_KEY = "app_change_task_key";

    @Override
    public BaseResponse focusApp(UserAppFollowAddDTO userCompanyFollowAddDTO) {
        Long userId = UserContextHolder.getUserId();
        if (!userVipService.checkUserVip(userId).getData()) {
            return BaseResponse.FAIL(FocusConstant.USER_NOT_VIP);
        }
        EsAppInfo esAppInfo = iAppSearchService.findAppBasicInfo(userCompanyFollowAddDTO.getAppId());
        if (esAppInfo == null) {
            log.error("应用未找到");
            return null;
        }
        //记录关注版本
        UserAppFollow userAppFollow = new UserAppFollow();
        userAppFollow.setAppType(Long.valueOf(esAppInfo.getAppType()));
        userAppFollow.setAppId(userCompanyFollowAddDTO.getAppId());
        userAppFollow.setAppName(esAppInfo.getName());
        userAppFollow.setUserId(userId);
        userAppFollow.setFocusTime(LocalDateTime.now());
        userAppFollow.setCreatedTime(LocalDateTime.now());
        userAppFollow.setChangeNumber(0);
        userAppFollow.setUnreadChangeNumber(0);
        try {
            userAppFollowMapper.insert(userAppFollow);
        } catch (DuplicateKeyException duplicateKeyException) {
            log.error("用户重复关注应用");
            return BaseResponse.OK();
        }
        //记录当前版本信息
        UserAppFollowVersion userAppFollowVersion = new UserAppFollowVersion();
        userAppFollowVersion.setAppType(userAppFollow.getAppType());
        userAppFollowVersion.setCreatedTime(LocalDateTime.now());
        userAppFollowVersion.setUserAppFollowId(userAppFollow.getId());
        userAppFollowVersion.setAppVersion(esAppInfo.getLatestVersion());
        userAppFollowVersion.setUpdatedTime(LocalDateTime.now());
        userAppFollowVersion.setUserId(userId);
        userAppFollowVersion.setAppId(userAppFollow.getAppId());
        userAppFollowVersionMapper.insert(userAppFollowVersion);
        return BaseResponse.OK();
    }

    @Override
    public BaseResponse cancelApp(UserAppFollowCancelDTO userAppFollowCancelDTO) {
        Long userId = UserContextHolder.getUserId();

        if (Objects.isNull(userAppFollowCancelDTO)) {
            return BaseResponse.OK();
        }
        if (CollectionUtils.isEmpty(userAppFollowCancelDTO.getAppIds())) {
            return BaseResponse.OK();
        }
        userAppFollowCancelDTO.getAppIds().forEach(appId -> {
            QueryWrapper<UserAppFollow> userCompanyFollowQueryWrapper = new QueryWrapper<>();
            userCompanyFollowQueryWrapper.eq("app_id", appId);
            userCompanyFollowQueryWrapper.eq("user_id", userId);
            userCompanyFollowQueryWrapper.eq("delete_time", 0L);
            UserAppFollow userAppFollow = userAppFollowMapper.selectOne(userCompanyFollowQueryWrapper);
            if (Objects.isNull(userAppFollow)) {
                return;
            }
            userAppFollow.setDeleteTime(System.currentTimeMillis());
            userAppFollowMapper.updateById(userAppFollow);
            LambdaUpdateWrapper<UserAppFollowVersion> wrapper = new LambdaUpdateWrapper<>();
            wrapper.in(UserAppFollowVersion::getUserAppFollowId, userAppFollow.getId()).eq(UserAppFollowVersion::getDeleteTime, 0L).set(UserAppFollowVersion::getDeleteTime, System.currentTimeMillis());
            userAppFollowVersionMapper.update(null, wrapper);
        });

        return BaseResponse.OK();
    }

    @Override
    public BaseResponse<UserAppFollowQueryStatusVo> focusAppStatus(UserAppFollowAddDTO userAppFollowAddDTO) {
        UserAppFollowQueryStatusVo userAppFollowQueryStatusVo = new UserAppFollowQueryStatusVo();
        userAppFollowQueryStatusVo.setFocus(false);
        Long userId = UserContextHolder.getUserId();
        QueryWrapper<UserAppFollow> userAppFollowQueryWrapper = new QueryWrapper<>();
        userAppFollowQueryWrapper.eq("app_id", userAppFollowAddDTO.getAppId());
        userAppFollowQueryWrapper.eq("user_id", userId);
        userAppFollowQueryWrapper.eq("delete_time", 0L);
        UserAppFollow userAppFollow = userAppFollowMapper.selectOne(userAppFollowQueryWrapper);
        if (Objects.isNull(userAppFollow)) {
            return BaseResponse.SUCCESS(userAppFollowQueryStatusVo);
        }
        userAppFollowQueryStatusVo.setFocus(true);
        BeanUtils.copyProperties(userAppFollow, userAppFollowQueryStatusVo);
        return BaseResponse.SUCCESS(userAppFollowQueryStatusVo);
    }

    @Override
    public PageListResult<UserAppFollowQueryPageVo> queryListPage(UserAppFollowQueryDTO userAppFollowQueryDTO) {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return null;
        }
        Page<UserAppFollow> page = new Page<>(userAppFollowQueryDTO.getPage(), userAppFollowQueryDTO.getRows());
        IPage<UserAppFollow> userAppFollowQueryPageVoIPage = userAppFollowMapper.queryUserAppFollowPage(page, userId);
        List<UserAppFollow> userAppFollows = userAppFollowQueryPageVoIPage.getRecords();
        PageListResult<UserAppFollowQueryPageVo> commonPageInfo = new PageListResult<>();
        PageTable<UserAppFollowQueryPageVo> userAppFollowQueryPageVoPageTable = new PageTable<>();
        PageList<UserAppFollowQueryPageVo> userAppFollowQueryPageVoPageList = new PageList<>();
        userAppFollowQueryPageVoPageList.setPageNum((int) userAppFollowQueryPageVoIPage.getCurrent());
        userAppFollowQueryPageVoPageList.setPageSize((int) userAppFollowQueryPageVoIPage.getSize());
        userAppFollowQueryPageVoPageList.setTotal((int) userAppFollowQueryPageVoIPage.getTotal());
        userAppFollowQueryPageVoPageList.setTotalPage((int) userAppFollowQueryPageVoIPage.getPages());
        userAppFollowQueryPageVoPageTable.setTotalCount(userAppFollowQueryPageVoIPage.getTotal());
        if (CollectionUtils.isEmpty(userAppFollows)) {
            userAppFollowQueryPageVoPageList.setList(null);
            return commonPageInfo;
        }
        List<UserAppFollowQueryPageVo> userAppFollowQueryPageVos = new ArrayList<>();
        //查询应用列表
        List<String> appIds = userAppFollows.stream().map(UserAppFollow::getAppId).collect(Collectors.toList());
        List<EsAppInfo> esAppInfoList = iAppSearchService.getAppInfoFlowDetailByAppIds(appIds);
        Map<String, EsAppInfo> esAppInfoMap = esAppInfoList.stream().collect(Collectors.toMap(EsAppInfo::getId, detection -> detection, (oldVal, newVal) -> oldVal));
        userAppFollows.forEach(userAppFollow -> {
            UserAppFollowQueryPageVo userAppFollowQueryPageVo = new UserAppFollowQueryPageVo();
            userAppFollowQueryPageVo.setUserAppFollowId(userAppFollow.getId());
            BeanUtils.copyProperties(userAppFollow, userAppFollowQueryPageVo);
            EsAppInfo esAppInfo = esAppInfoMap.get(userAppFollow.getAppId());
            if (Objects.nonNull(esAppInfo)) {
                userAppFollowQueryPageVo.setAllChannelDownTotal(NumberFormatUtil.formatNumber(esAppInfo.getAllChannelDownTotal()));
                if (!CollectionUtils.isEmpty(esAppInfo.getCategoryList())) {
                    List<CategoryEntityInfo> categoryEntities = esAppInfo.getCategoryList().stream().map(source -> new CategoryEntityInfo(source.getId(), source.getName())).collect(Collectors.toList());
                    userAppFollowQueryPageVo.setCategory(categoryEntities);
                }
                if (!CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId())) {
                    List<CompanyEntity> companyEntityInfos = esAppInfo.getBussinessSubjectId().stream().map(source -> new CompanyEntity(source.getId(), source.getName())).collect(Collectors.toList());
                    userAppFollowQueryPageVo.setBusinessCompanyList(companyEntityInfos);
                }
                userAppFollowQueryPageVo.setLogoPath(esAppInfo.getLogoPath());

            }
            userAppFollowQueryPageVos.add(userAppFollowQueryPageVo);
        });
        userAppFollowQueryPageVoPageList.setList(userAppFollowQueryPageVos);
        userAppFollowQueryPageVoPageTable.setPageData(userAppFollowQueryPageVoPageList);
        commonPageInfo.setData(userAppFollowQueryPageVoPageTable);
        return commonPageInfo;
    }

    @Override
    public PageListResult<FocusChangeRecordVO> appIndexChangeRecord(UserAppFollowChangePageDTO userAppFollowChangePageDTO) {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return null;
        }
        PageListResult<FocusChangeRecordVO> commonPageInfo = new PageListResult<>();
        PageList<FocusChangeRecordVO> pageList = new PageList<>();
        //判断是否还关注
        QueryWrapper<UserAppFollow> userAppFollowQueryWrapper = new QueryWrapper<>();
        userAppFollowQueryWrapper.eq("id", userAppFollowChangePageDTO.getUserAppFollowId());
        userAppFollowQueryWrapper.eq("user_id", userId);
        userAppFollowQueryWrapper.eq("delete_time", 0L);
        UserAppFollow userAppFollow = userAppFollowMapper.selectOne(userAppFollowQueryWrapper);
        if (Objects.isNull(userAppFollow)) {
            return commonPageInfo;
        }
        Page<FocusChangeRecordVO> page = new Page<>(userAppFollowChangePageDTO.getPage(), userAppFollowChangePageDTO.getRows());
        IPage<FocusChangeRecordVO> appIndexChangeRecordVOIPage = userAppFollowVersionChangeRecordMapper.queryListByFollowId(page, userAppFollowChangePageDTO.getUserAppFollowId());

        PageTable<FocusChangeRecordVO> pageTable = new PageTable<>();
        pageList.setPageNum((int) appIndexChangeRecordVOIPage.getCurrent());
        pageList.setPageSize((int) appIndexChangeRecordVOIPage.getSize());
        pageList.setTotal((int) appIndexChangeRecordVOIPage.getTotal());
        pageList.setTotalPage((int) appIndexChangeRecordVOIPage.getPages());
        pageList.setList(appIndexChangeRecordVOIPage.getRecords());
        pageTable.setTotalCount(appIndexChangeRecordVOIPage.getTotal());
        pageTable.setPageData(pageList);
        commonPageInfo.setData(pageTable);
        //查询未读记录 进行全部更新20260507
        QueryWrapper<UserAppFollowVersionChangeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("read_status", 0);
        queryWrapper.eq("user_app_follow_id", userAppFollowChangePageDTO.getUserAppFollowId());
        List<UserAppFollowVersionChangeRecord> userCompanyFollowIndexChangeRecords = userAppFollowVersionChangeRecordMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(userCompanyFollowIndexChangeRecords)) {
            return commonPageInfo;
        }
        //阅读
        List<Long> recordIds = userCompanyFollowIndexChangeRecords.stream().map(UserAppFollowVersionChangeRecord::getId).collect(Collectors.toList());
        readAppIndexChangeRecord(recordIds);
        return commonPageInfo;
    }

    private void readAppIndexChangeRecord(List<Long> recordIds) {
        QueryWrapper<UserAppFollowVersionChangeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", recordIds);
        queryWrapper.eq("read_status", 0);
        List<UserAppFollowVersionChangeRecord> userCompanyFollowIndexChangeRecords = userAppFollowVersionChangeRecordMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(userCompanyFollowIndexChangeRecords)) {
            log.info("记录已阅读{}", JSONObject.toJSONString(recordIds));
            return;
        }
        //分组
        Map<Long, List<UserAppFollowVersionChangeRecord>> userCompanyFollowIndexChangeRecordsMap = userCompanyFollowIndexChangeRecords.stream().collect(Collectors.groupingBy(UserAppFollowVersionChangeRecord::getUserAppFollowId));
        userCompanyFollowIndexChangeRecordsMap.forEach((k, v) -> {
            //更新未读数量
            userAppFollowMapper.reduceUnChangeNum(k, v.size());
        });
        LambdaUpdateWrapper<UserAppFollowVersionChangeRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(UserAppFollowVersionChangeRecord::getId, recordIds).eq(UserAppFollowVersionChangeRecord::getReadStatus, 0).set(UserAppFollowVersionChangeRecord::getReadStatus, 1).set(UserAppFollowVersionChangeRecord::getReadTime, LocalDateTime.now());
        userAppFollowVersionChangeRecordMapper.update(null, wrapper);
    }


    @Scheduled(cron = "59 59 23 * * ?")
    public void appTask() {
        log.info("appTask:开始设置定时任务");
        String appChangeTaskStatusValue = redisTemplate.opsForValue().get(APP_CHANGE_TASK_KEY);
        if (StringUtils.isNotBlank(appChangeTaskStatusValue)){
            log.info("appTask:定时任务已存在{}",appChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(APP_CHANGE_TASK_KEY, new DateTime().toString("yyyy-MM-dd HH:mm:ss"));
        List<String> appIds = userAppFollowMapper.focusAppIds(null);
        if (CollectionUtils.isEmpty(appIds)) {
            redisTemplate.delete(APP_CHANGE_TASK_KEY);
            log.info("没有关注中的应用");
            return;
        }
        appIds.forEach(appId -> {
            //处理单个应用的当前版本 生成变动记录
            //查询当前应用的最新版本
            EsAppInfo esAppInfo = iAppSearchService.findAppBasicInfo(appId);
            if (Objects.isNull(esAppInfo)) {
                log.error("应用信息查询异常appId:{}", appId);
                return;
            }
            //查询该应用 关注的用户
            List<UserAppFollowVersion> userCompanyFollowIndices = userAppFollowVersionMapper.queryUserAppFollowIndexByAppId(appId);
            if (CollectionUtils.isEmpty(userCompanyFollowIndices)) {
                log.info("应用当前无需要通知的用户appId:{}", appId);
                return;
            }
            //筛选 是否有需要通知的版本用户
            if (userCompanyFollowIndices.stream().anyMatch(userAppFollowVersion -> !userAppFollowVersion.getAppVersion().equals(esAppInfo.getLatestVersion()))) {
                //查询该应用 需要通知的版本信息
//                if (AppTypeEnum.ANDROID.getValue().equals(Integer.valueOf(esAppInfo.getAppType()))) {
                //获取更新到该版本的渠道列表
                List<AppChannelEntity> appChannelEntities = esAppInfo.getChannelList().stream().filter(appChannelEntity -> appChannelEntity.getLatestVersion().equals(esAppInfo.getLatestVersion())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(appChannelEntities)) {
                    log.info("从渠道匹配版本信息为空:{}", appId);
                    return;
                }
                Map<String, AppChannelEntity> channelEntityMap = appChannelEntities.stream().collect(Collectors.toMap(AppChannelEntity::getChannelId, detection -> detection, (oldVal, newVal) -> oldVal));
                //从权重表 获取需要生成异动记录的渠道信息
                List<String> channelIds = appChannelEntities.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList());
                QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
                queryWrapper.in("id", channelIds);
                queryWrapper.last("order by trustworthiness_score desc limit 1");
                ChannelInfo channelInfo = channelInfoMapper.selectOne(queryWrapper);
                if (Objects.isNull(channelInfo)) {
                    log.info("从渠道权重匹配渠道信息为空:{}", channelIds);
                    return;
                }
                userCompanyFollowIndices.forEach(userAppFollowVersion -> {
                    if (userAppFollowVersion.getAppVersion().equals(esAppInfo.getLatestVersion())) {
                        log.info("该用户关注应用版本无变化,无需通知userId:{},appId:{}", userAppFollowVersion.getUserId(), userAppFollowVersion.getAppId());
                        return;
                    }
                    String noticeFormat = "%s%s在%s应用市场有更新，更新版本为%s";
                    String notice = String.format(noticeFormat, esAppInfo.getName(), StringUtils.isBlank(channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime()) ? new DateTime().toString("yyyy年MM月dd日") : channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime(), channelInfo.getName(), esAppInfo.getLatestVersion());
                    //ios 渠道 渠道判断
                    if (channelInfo.getId().equals("422")) {
                        String iosNoticeFormat = "%s%s在AppStore有更新，更新版本为%s";
                        notice = String.format(iosNoticeFormat, esAppInfo.getName(), StringUtils.isBlank(channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime()) ? new DateTime().toString("yyyy年MM月dd日") : channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime(), esAppInfo.getLatestVersion());
                    }
                    addAppChangeRecord(userAppFollowVersion, esAppInfo, notice);
                });


            }
        });
        redisTemplate.delete(APP_CHANGE_TASK_KEY);

    }


    @Override
    public void appTaskTest(Long userId,Boolean push) {
        log.info("appTask:手动开始设置定时任务");
        String appChangeTaskStatusValue = redisTemplate.opsForValue().get(APP_CHANGE_TASK_KEY);
        if (StringUtils.isNotBlank(appChangeTaskStatusValue)){
            log.info("appTask:定时任务已存在{}",appChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(APP_CHANGE_TASK_KEY, new DateTime().toString("yyyyMMddHHMMss"));
        List<String> appIds = userAppFollowMapper.focusAppIds(userId);
        if (CollectionUtils.isEmpty(appIds)) {
            redisTemplate.delete(APP_CHANGE_TASK_KEY);
            log.info("没有关注中的应用");
            return;
        }
        appIds.forEach(appId -> {
            //处理单个应用的当前版本 生成变动记录
            //查询当前应用的最新版本
            EsAppInfo esAppInfo = iAppSearchService.findAppBasicInfo(appId);
            if (Objects.isNull(esAppInfo)) {
                log.error("应用信息查询异常appId:{}", appId);
                return;
            }
            //查询该应用 关注的用户
            List<UserAppFollowVersion> userCompanyFollowIndices = userAppFollowVersionMapper.queryUserAppFollowIndexByAppId(appId);
            if (CollectionUtils.isEmpty(userCompanyFollowIndices)) {
                log.info("应用当前无需要通知的用户appId:{}", appId);
                return;
            }
            //筛选 是否有需要通知的版本用户
            if (userCompanyFollowIndices.stream().anyMatch(userAppFollowVersion -> !userAppFollowVersion.getAppVersion().equals(esAppInfo.getLatestVersion()))) {
                //查询该应用 需要通知的版本信息
//                if (AppTypeEnum.ANDROID.getValue().equals(Integer.valueOf(esAppInfo.getAppType()))) {
                //获取更新到该版本的渠道列表
                List<AppChannelEntity> appChannelEntities = esAppInfo.getChannelList().stream().filter(appChannelEntity -> appChannelEntity.getLatestVersion().equals(esAppInfo.getLatestVersion())).collect(Collectors.toList());
                if (CollectionUtils.isEmpty(appChannelEntities)) {
                    log.info("从渠道匹配版本信息为空:{}", appId);
                    return;
                }
                Map<String, AppChannelEntity> channelEntityMap = appChannelEntities.stream().collect(Collectors.toMap(AppChannelEntity::getChannelId, detection -> detection, (oldVal, newVal) -> oldVal));
                //从权重表 获取需要生成异动记录的渠道信息
                List<String> channelIds = appChannelEntities.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList());
                QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
                queryWrapper.in("id", channelIds);
                queryWrapper.last("order by trustworthiness_score desc limit 1");
                ChannelInfo channelInfo = channelInfoMapper.selectOne(queryWrapper);
                if (Objects.isNull(channelInfo)) {
                    log.info("从渠道权重匹配渠道信息为空:{}", channelIds);
                    return;
                }
                userCompanyFollowIndices.forEach(userAppFollowVersion -> {
                    if (userAppFollowVersion.getAppVersion().equals(esAppInfo.getLatestVersion())) {
                        log.info("该用户关注应用版本无变化,无需通知userId:{},appId:{}", userAppFollowVersion.getUserId(), userAppFollowVersion.getAppId());
                        return;
                    }
                    String noticeFormat = "%s%s在%s应用市场有更新，更新版本为%s";
                    String notice = String.format(noticeFormat, esAppInfo.getName(), StringUtils.isBlank(channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime()) ? new DateTime().toString("yyyy年MM月dd日") : channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime(), channelInfo.getName(), esAppInfo.getLatestVersion());
                    //ios 渠道 渠道判断
                    if (channelInfo.getId().equals("422")) {
                        String iosNoticeFormat = "%s%s在AppStore有更新，更新版本为%s";
                        notice = String.format(iosNoticeFormat, esAppInfo.getName(), StringUtils.isBlank(channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime()) ? new DateTime().toString("yyyy年MM月dd日") : channelEntityMap.get(channelInfo.getId()).getLatestVersionPublishTime(), esAppInfo.getLatestVersion());
                    }
                    addAppChangeRecord(userAppFollowVersion, esAppInfo, notice);
                });


            }
        });
        redisTemplate.delete(APP_CHANGE_TASK_KEY);
        //todo 后续改成定时任务
        if (Boolean.TRUE.equals(push)){
            appUniAppPush();
        }
    }


    /**
     * 异动记录增加
     */
    @Transactional
    public void addAppChangeRecord(UserAppFollowVersion userAppFollowVersion, EsAppInfo esAppInfo, String notice) {
        //记录异动详情
        UserAppFollowVersionChangeRecord userAppFollowVersionChangeRecord = new UserAppFollowVersionChangeRecord();
        userAppFollowVersionChangeRecord.setUserAppFollowId(userAppFollowVersion.getId());
        userAppFollowVersionChangeRecord.setUserAppFollowId(userAppFollowVersion.getUserAppFollowId());
        userAppFollowVersionChangeRecord.setCreateTime(LocalDateTime.now());
        userAppFollowVersionChangeRecord.setNotice(notice);
        userAppFollowVersionChangeRecord.setReadStatus(0);
        userAppFollowVersionChangeRecord.setIndexBeforeSnapshot(userAppFollowVersion.getAppVersion());
        userAppFollowVersionChangeRecord.setIndexAfterSnapshot(esAppInfo.getLatestVersion());
        userAppFollowVersionChangeRecordMapper.insert(userAppFollowVersionChangeRecord);

        //更新记录
        userAppFollowVersion.setAppVersion(esAppInfo.getLatestVersion());
        userAppFollowVersion.setUpdatedTime(LocalDateTime.now());
        userAppFollowVersionMapper.updateById(userAppFollowVersion);
        //增加异动次数
        userAppFollowMapper.addChangeNum(userAppFollowVersion.getUserAppFollowId());
        redisTemplate.opsForList().leftPush(APP_CHANGE_PUSH_KEY, String.valueOf(userAppFollowVersionChangeRecord.getId()));
    }

    @Scheduled(cron = "0 0 9 * * ?", zone = "Asia/Shanghai")
    public void appUniAppPush() {
        log.info("appUniAppPush:开始设置定时任务");
        String appChangeTaskStatusValue = redisTemplate.opsForValue().get(APP_CHANGE_PUSH_TASK_KEY);
        if (StringUtils.isNotBlank(appChangeTaskStatusValue)) {
            log.info("appUniAppPush:任务已运行中,请勿重复运行{}",appChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(APP_CHANGE_PUSH_TASK_KEY, new DateTime().toString("yyyyMMddHHMMss"));
        while (true) {
            String appChangeIdValue = redisTemplate.opsForList().leftPop(APP_CHANGE_PUSH_KEY);
            if (StringUtils.isBlank(appChangeIdValue)) {
                break;
            }
            Long appChangeId = Long.valueOf(appChangeIdValue);
            UserAppFollowVersionChangeRecord userAppFollowVersionChangeRecord = userAppFollowVersionChangeRecordMapper.selectById(appChangeId);
            if (Objects.isNull(userAppFollowVersionChangeRecord)) {
                log.error("推送应用指数消息异常--{}", appChangeId);
                continue;
            }
            if (userAppFollowVersionChangeRecord.getPushTime().compareTo(0L) > 0) {
                log.error("消息已推送--{}", appChangeId);
                continue;
            }
            UserAppFollow userAppFollow = userAppFollowMapper.selectById(userAppFollowVersionChangeRecord.getUserAppFollowId());
            if (Objects.isNull(userAppFollow)) {
                continue;
            }
            UniAppPushDTO uniAppPushDTO = buildUniAppPushDTO(userAppFollow, userAppFollowVersionChangeRecord);
            iUniAppPushService.pushMessage(uniAppPushDTO);
            userAppFollowVersionChangeRecord.setPushTime(System.currentTimeMillis());
            userAppFollowVersionChangeRecordMapper.updateById(userAppFollowVersionChangeRecord);
        }
        redisTemplate.delete(APP_CHANGE_PUSH_TASK_KEY);
    }
    UniAppPushDTO buildUniAppPushDTO(UserAppFollow userAppFollow, UserAppFollowVersionChangeRecord userAppFollowVersionChangeRecord) {
        UniAppPushDTO uniAppPushDTO = new UniAppPushDTO();
        uniAppPushDTO.setUserId(userAppFollow.getUserId());
        uniAppPushDTO.setBusinessId(String.valueOf(userAppFollow.getId()));
        uniAppPushDTO.setRelationId(String.valueOf(userAppFollowVersionChangeRecord.getId()));
        uniAppPushDTO.setMessageTitle("关注的应用版本异动");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("source", MessageSourceEnum.APP.getCode());
        jsonObject.put("id", userAppFollow.getId());
        uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
        uniAppPushDTO.setMessageSourceEnum(MessageSourceEnum.APP);
        uniAppPushDTO.setMessageType(MessageTypeEnum.SUBSCRIBE);
        String messageNote = String.format("关注的应用版本异动%n【%s】版本异动", userAppFollow.getAppName());
        uniAppPushDTO.setMessageNote(messageNote);
        return uniAppPushDTO;
    }

}
