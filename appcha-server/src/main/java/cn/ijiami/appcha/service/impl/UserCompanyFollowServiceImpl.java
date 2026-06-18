package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.constant.FocusConstant;
import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.mapper.CompanyIndexRelationMapper;
import cn.ijiami.appcha.mapper.UserCompanyFollowIndexChangeRecordMapper;
import cn.ijiami.appcha.mapper.UserCompanyFollowIndexMapper;
import cn.ijiami.appcha.mapper.UserCompanyFollowMapper;
import cn.ijiami.appcha.service.*;
import cn.ijiami.appcha.service.edvi.IEdviRadarChartService;
import cn.ijiami.appcha.util.SpringContextUtil;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.enums.MessageSourceEnum;
import cn.ijiami.common.enums.MessageTypeEnum;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.util.ScoreUtil;
import cn.ijiami.common.vo.*;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarChartVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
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
public class UserCompanyFollowServiceImpl implements IUserCompanyFollowService {

    @Resource
    ICompanySearchService iCompanySearchService;
    @Resource
    UserCompanyFollowMapper userCompanyFollowMapper;
    @Resource
    IUserVipService userVipService;
    @Resource
    IUserUniAppService iUserUniAppService;
    @Resource
    IEdviRadarChartService iEdviRadarChartService;
    @Resource
    ICompanyLifeIndexService companyLifeIndexService;
    @Resource
    IEntDigRiskService entDigRiskService;
    @Resource
    ICompetitivenessService competitivenessService;
    @Resource
    CompanyIndexRelationMapper companyIndexRelationMapper;
    @Resource
    UserCompanyFollowIndexMapper userCompanyFollowIndexMapper;
    @Resource
    UserCompanyFollowIndexChangeRecordMapper userCompanyFollowIndexChangeRecordMapper;
    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Resource
    IUniAppPushService iUniAppPushService;
    //异动消息公司指数
    private final String COMPANY_CHANGE_PUSH_KEY = "company_change_push_key";
    //异动消息任务状态
    private final String COMPANY_CHANGE_TASK_STATUS = "company_change_task_status";
    //异动消息推送任务
    private final String COMPANY_CHANGE_PUSH_TASK_KEY = "company_change_push_task_key";

    @Override
    public PageListResult<UserCompanyFollowQueryVo> queryListPage(UserCompanyFollowQueryDTO userCompanyFollowQueryDTO) {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return null;
        }
        Page<UserCompanyFollowQueryVo> page = new Page<>(userCompanyFollowQueryDTO.getPage(), userCompanyFollowQueryDTO.getRows());
        IPage<UserCompanyFollowQueryVo> userCompanyFollowIPage = userCompanyFollowMapper.queryUserCompanyFollowPage(page, userId);
        List<UserCompanyFollowQueryVo> userCompanyFollowQueryVos = userCompanyFollowIPage.getRecords();
        PageListResult<UserCompanyFollowQueryVo> commonPageInfo = new PageListResult<>();
        PageTable<UserCompanyFollowQueryVo> userCompanyFollowQueryVoPageTable = new PageTable<>();
        if (CollectionUtils.isEmpty(userCompanyFollowQueryVos)) {
            commonPageInfo.setData(userCompanyFollowQueryVoPageTable);
            return commonPageInfo;
        }
        //查询关注的公司列表
        List<String> companyIds = userCompanyFollowQueryVos.stream().map(UserCompanyFollowQueryVo::getCompanyId).collect(Collectors.toList());
        List<EsCompanyInfo> companyInfos = iCompanySearchService.findCompanyInfoByCompanyIds(companyIds);
        Map<String, EsCompanyInfo> companyInfoMap = companyInfos.stream().collect(Collectors.toMap(EsCompanyInfo::getId, detection -> detection, (oldVal, newVal) -> oldVal));
        userCompanyFollowQueryVos.forEach(userCompanyFollow -> {
            EsCompanyInfo esCompanyInfo = companyInfoMap.get(userCompanyFollow.getCompanyId());
            if (Objects.nonNull(esCompanyInfo)) {
                userCompanyFollow.setLegalPerson(esCompanyInfo.getLegalPerson());
                userCompanyFollow.setRegisteredCapital(esCompanyInfo.getRegistrationCapital());
            }
        });
        PageList<UserCompanyFollowQueryVo> userCompanyFollowQueryVoPageList = new PageList<>();
        userCompanyFollowQueryVoPageList.setList(userCompanyFollowQueryVos);
        userCompanyFollowQueryVoPageList.setPageNum((int) userCompanyFollowIPage.getCurrent());
        userCompanyFollowQueryVoPageList.setPageSize((int) userCompanyFollowIPage.getSize());
        userCompanyFollowQueryVoPageList.setTotalPage((int) userCompanyFollowIPage.getPages());
        userCompanyFollowQueryVoPageList.setTotal((int) userCompanyFollowIPage.getTotal());
        userCompanyFollowQueryVoPageTable.setTotalCount(userCompanyFollowIPage.getTotal());
        userCompanyFollowQueryVoPageTable.setPageData(userCompanyFollowQueryVoPageList);
        commonPageInfo.setData(userCompanyFollowQueryVoPageTable);
        return commonPageInfo;
    }

    @Override
    public PageListResult<FocusChangeRecordVO> companyIndexChangeRecord(UserCompanyFollowChangePageDTO userCompanyFollowChangeDTO) {
        Long userId = UserContextHolder.getUserId();
        if (Objects.isNull(userId)) {
            return null;
        }
        PageListResult<FocusChangeRecordVO> commonPageInfo = new PageListResult<>();
        //判断是否还关注
        QueryWrapper<UserCompanyFollow> userCompanyFollowQueryWrapper = new QueryWrapper<>();
        userCompanyFollowQueryWrapper.eq("id", userCompanyFollowChangeDTO.getUserCompanyFollowId());
        userCompanyFollowQueryWrapper.eq("user_id", userId);
        userCompanyFollowQueryWrapper.eq("delete_time", 0L);
        UserCompanyFollow userAppFollow = userCompanyFollowMapper.selectOne(userCompanyFollowQueryWrapper);
        if (Objects.isNull(userAppFollow)) {
            return commonPageInfo;
        }
        Page<FocusChangeRecordVO> page = new Page<>(userCompanyFollowChangeDTO.getPage(), userCompanyFollowChangeDTO.getRows());
        IPage<FocusChangeRecordVO> companyIndexChangeRecordVOIPage = userCompanyFollowIndexChangeRecordMapper.queryListByFollowId(page, userCompanyFollowChangeDTO.getUserCompanyFollowId());
        PageTable<FocusChangeRecordVO> followQueryVoPageTable = new PageTable<>();
        PageList<FocusChangeRecordVO> focusChangeRecordVOPageList = new PageList<>();
        focusChangeRecordVOPageList.setPageNum((int) companyIndexChangeRecordVOIPage.getCurrent());
        focusChangeRecordVOPageList.setPageSize((int) companyIndexChangeRecordVOIPage.getSize());
        focusChangeRecordVOPageList.setTotal((int) companyIndexChangeRecordVOIPage.getTotal());
        focusChangeRecordVOPageList.setTotalPage((int) companyIndexChangeRecordVOIPage.getPages());
        focusChangeRecordVOPageList.setList(companyIndexChangeRecordVOIPage.getRecords());
        followQueryVoPageTable.setTotalCount(companyIndexChangeRecordVOIPage.getTotal());
        followQueryVoPageTable.setPageData(focusChangeRecordVOPageList);
        commonPageInfo.setData(followQueryVoPageTable);

        //查询未读记录 进行全部更新20260507
        QueryWrapper<UserCompanyFollowIndexChangeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("read_status", 0);
        queryWrapper.eq("user_company_follow_id", userCompanyFollowChangeDTO.getUserCompanyFollowId());
        List<UserCompanyFollowIndexChangeRecord> userCompanyFollowIndexChangeRecordList = userCompanyFollowIndexChangeRecordMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(userCompanyFollowIndexChangeRecordList)) {
            return commonPageInfo;
        }
        //阅读
        List<Long> recordIds = userCompanyFollowIndexChangeRecordList.stream().map(UserCompanyFollowIndexChangeRecord::getId).collect(Collectors.toList());
        readCompanyIndexChangeRecord(recordIds);
        return commonPageInfo;
    }

    @Transactional
    @Override
    public BaseResponse focusCompany(UserCompanyFollowAddDTO userCompanyFollowAddDTO) {
        Long userId = UserContextHolder.getUserId();
//        Long userId = 1L;
        if (!userVipService.checkUserVip(userId).getData()) {
            return BaseResponse.FAIL(FocusConstant.USER_NOT_VIP);
        }
        //关注
        UserCompanyFollow userCompanyFollow = new UserCompanyFollow();
        userCompanyFollow.setUserId(userId);
        userCompanyFollow.setCompanyId(userCompanyFollowAddDTO.getCompanyId());
        userCompanyFollow.setFocusTime(LocalDateTime.now());
        userCompanyFollow.setChangeNumber(0);
        userCompanyFollow.setUnreadChangeNumber(0);
        userCompanyFollow.setCreatedTime(LocalDateTime.now());
        //查询企业名称
        try {
            CompanyDetail companyDetail = iCompanySearchService.findCompanyInfo(userCompanyFollowAddDTO.getCompanyId());
            if (Objects.nonNull(companyDetail)) {
                userCompanyFollow.setCompanyName(companyDetail.getName());
            }
            userCompanyFollowMapper.insert(userCompanyFollow);
        } catch (DuplicateKeyException duplicateKeyException) {
            log.error("用户重复关注");
            return BaseResponse.OK();
        } catch (Exception e) {
            log.error("用户关注公司异常userId:{}--userCompanyFollowAddDTO={}--", userId, JSONObject.toJSONString(userCompanyFollowAddDTO), e);
            return BaseResponse.FAIL(FocusConstant.FOCUS_FAIL);
        }
        //计算应用
        //重新计算公司数字运营分
        QueryWrapper<CompanyIndexRelation> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("company_id", userCompanyFollowAddDTO.getCompanyId());
        CompanyIndexRelation companyIndexRelationQuery = companyIndexRelationMapper.selectOne(queryWrapper);
        LocalDateTime twoHoursAgo = LocalDateTime.now().minusHours(2);
        UserCompanyFollowServiceImpl userCompanyFollowService = SpringContextUtil.getBean(UserCompanyFollowServiceImpl.class);
        if (Objects.nonNull(companyIndexRelationQuery) && (companyIndexRelationQuery.getUpdateTime()).isAfter(twoHoursAgo)) {
            //todo 是否需要时间限制
            //若该数据2小时内已更新 则不进行更新
            CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO = new CompanyDigitalOperationsDivisionVO();
            BeanUtils.copyProperties(companyIndexRelationQuery, companyDigitalOperationsDivisionVO);
            userCompanyFollowService.adduserCompanyFollowIndex(companyDigitalOperationsDivisionVO, userId, userCompanyFollow.getId());
            return BaseResponse.OK();
        }
        CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO = queryCompanyDigitalOperationsDivision(userCompanyFollow.getCompanyId(), userCompanyFollow.getCompanyName());
        if (Objects.isNull(companyDigitalOperationsDivisionVO)) {
            //获取数字运营分为空
            return BaseResponse.OK();
        }
        if (Objects.nonNull(companyIndexRelationQuery)) {
            //更新
            companyIndexRelationQuery.setUpdateTime(LocalDateTime.now());
            companyIndexRelationQuery.setDigitalOperationsDivisionScore(companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionScore());
            companyIndexRelationQuery.setDigitalOperationsDivisionLevel(companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionLevel());
            companyIndexRelationQuery.setInfluenceIndex(companyDigitalOperationsDivisionVO.getInfluenceIndex());
            companyIndexRelationQuery.setCompetitivenessIndex(companyDigitalOperationsDivisionVO.getCompetitivenessIndex());
            companyIndexRelationQuery.setRiskIndex(companyDigitalOperationsDivisionVO.getRiskIndex());
            companyIndexRelationQuery.setVitalityIndex(companyDigitalOperationsDivisionVO.getVitalityIndex());
            companyIndexRelationQuery.setExpansionForceIndex(companyDigitalOperationsDivisionVO.getExpansionForceIndex());
            companyIndexRelationMapper.updateById(companyIndexRelationQuery);
            userCompanyFollowService.adduserCompanyFollowIndex(companyDigitalOperationsDivisionVO, userId, userCompanyFollow.getId());
            return BaseResponse.OK();
        }

        //存数字运营分
        CompanyIndexRelation companyIndexRelation = new CompanyIndexRelation();
        companyIndexRelation.setCompanyId(userCompanyFollowAddDTO.getCompanyId());
        BeanUtils.copyProperties(companyDigitalOperationsDivisionVO, companyIndexRelation);
        companyIndexRelation.setCreateTime(LocalDateTime.now());
        companyIndexRelation.setUpdateTime(LocalDateTime.now());
        companyIndexRelationMapper.insert(companyIndexRelation);
        userCompanyFollowService.adduserCompanyFollowIndex(companyDigitalOperationsDivisionVO, userId, userCompanyFollow.getId());
        return BaseResponse.OK();
    }

    @Override
    public BaseResponse<UserCompanyFollowQueryStatusVo> focusCompanyStatus(UserCompanyFollowAddDTO userCompanyFollowAddDTO) {
        UserCompanyFollowQueryStatusVo userCompanyFollowQueryStatusVo = new UserCompanyFollowQueryStatusVo();
        userCompanyFollowQueryStatusVo.setFocus(false);
        Long userId = UserContextHolder.getUserId();
        QueryWrapper<UserCompanyFollow> userCompanyFollowQueryWrapper = new QueryWrapper<>();
        userCompanyFollowQueryWrapper.eq("company_id", userCompanyFollowAddDTO.getCompanyId());
        userCompanyFollowQueryWrapper.eq("user_id", userId);
        userCompanyFollowQueryWrapper.eq("delete_time", 0L);
        UserCompanyFollow userCompanyFollow = userCompanyFollowMapper.selectOne(userCompanyFollowQueryWrapper);
        if (Objects.isNull(userCompanyFollow)) {
            return BaseResponse.SUCCESS(userCompanyFollowQueryStatusVo);
        }
        userCompanyFollowQueryStatusVo.setFocus(true);
        BeanUtils.copyProperties(userCompanyFollow, userCompanyFollowQueryStatusVo);
        return BaseResponse.SUCCESS(userCompanyFollowQueryStatusVo);
    }

    @Override
    public BaseResponse cancelCompany(UserCompanyFollowCancelDTO userCompanyFollowCancelDTO) {
        Long userId = UserContextHolder.getUserId();
        //查询公司是否存在
//        Long userId = 1L;
        if (Objects.isNull(userCompanyFollowCancelDTO)) {
            return BaseResponse.OK();
        }
        if (CollectionUtils.isEmpty(userCompanyFollowCancelDTO.getCompanyIds())) {
            return BaseResponse.OK();
        }
        userCompanyFollowCancelDTO.getCompanyIds().forEach(companyId -> {
            QueryWrapper<UserCompanyFollow> userCompanyFollowQueryWrapper = new QueryWrapper<>();
            userCompanyFollowQueryWrapper.eq("company_id", companyId);
            userCompanyFollowQueryWrapper.eq("user_id", userId);
            userCompanyFollowQueryWrapper.eq("delete_time", 0L);
            UserCompanyFollow userCompanyFollow = userCompanyFollowMapper.selectOne(userCompanyFollowQueryWrapper);
            if (Objects.isNull(userCompanyFollow)) {
                return;
            }
            userCompanyFollow.setDeleteTime(System.currentTimeMillis());
            userCompanyFollowMapper.updateById(userCompanyFollow);
            LambdaUpdateWrapper<UserCompanyFollowIndex> wrapper = new LambdaUpdateWrapper<>();
            wrapper.in(UserCompanyFollowIndex::getUserCompanyFollowId, userCompanyFollow.getId()).eq(UserCompanyFollowIndex::getDeleteTime, 0L).set(UserCompanyFollowIndex::getDeleteTime, System.currentTimeMillis()).set(UserCompanyFollowIndex::getUpdatedTime, LocalDateTime.now());
            userCompanyFollowIndexMapper.update(null, wrapper);
        });

        return BaseResponse.OK();
    }


    private void readCompanyIndexChangeRecord(List<Long> recordIds) {
        //批量查询阅读记录
        QueryWrapper<UserCompanyFollowIndexChangeRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("id", recordIds);
        queryWrapper.eq("read_status", 0);
        List<UserCompanyFollowIndexChangeRecord> userCompanyFollowIndexChangeRecords = userCompanyFollowIndexChangeRecordMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(userCompanyFollowIndexChangeRecords)) {
            log.info("记录已阅读{}", JSONObject.toJSONString(recordIds));
            return;
        }
        //分组
        Map<Long, List<UserCompanyFollowIndexChangeRecord>> userCompanyFollowIndexChangeRecordsMap = userCompanyFollowIndexChangeRecords.stream().collect(Collectors.groupingBy(UserCompanyFollowIndexChangeRecord::getUserCompanyFollowId));
        userCompanyFollowIndexChangeRecordsMap.forEach((k, v) -> {
            //更新未读数量
            userCompanyFollowMapper.reduceUnChangeNum(k, v.size());
        });
        LambdaUpdateWrapper<UserCompanyFollowIndexChangeRecord> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(UserCompanyFollowIndexChangeRecord::getId, recordIds).eq(UserCompanyFollowIndexChangeRecord::getReadStatus, 0).set(UserCompanyFollowIndexChangeRecord::getReadStatus, 1).set(UserCompanyFollowIndexChangeRecord::getReadTime, LocalDateTime.now());
        userCompanyFollowIndexChangeRecordMapper.update(null, wrapper);
    }



    @Override
    public void companyTaskTest(Long userId,Boolean push) {
        //开始设置定时任务
        log.info("companyTask:测试开始设置定时任务");
        String companyChangeTaskStatusValue = redisTemplate.opsForValue().get(COMPANY_CHANGE_TASK_STATUS);
        if (StringUtils.isNotBlank(companyChangeTaskStatusValue)) {
            log.info("companyTask:定时任务已存在{}", companyChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(COMPANY_CHANGE_TASK_STATUS, new DateTime().toString("yyyy-MM-dd HH:mm:ss"));
        //查询当前已关注企业 去重复
        List<String> companyIds = userCompanyFollowMapper.focusCompanyIds(userId);
        if (CollectionUtils.isEmpty(companyIds)) {
            log.info("当前无正关注企业");
            //删除rediskey
            redisTemplate.delete(COMPANY_CHANGE_TASK_STATUS);
            return;
        }
        //查询企业当前的指数
        companyIds.forEach(companyId -> {
            try {
                //查询企业信息
                CompanyDetail companyDetail = iCompanySearchService.findCompanyInfo(companyId);
                if (Objects.isNull(companyDetail)) {
                    log.error("companyTask:查询企业信息不存在companyId:{}", companyId);
                    return;
                }
                CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO = queryCompanyDigitalOperationsDivision(companyId, companyDetail.getName());
                if (Objects.isNull(companyDigitalOperationsDivisionVO)) {
                    log.error("companyTask:组装指数信息不存在:companyId{},companyName={}", companyId, companyDetail.getName());
                    return;
                }
                //更新指数
                LambdaUpdateWrapper<CompanyIndexRelation> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(CompanyIndexRelation::getCompanyId, companyId).set(CompanyIndexRelation::getUpdateTime, LocalDateTime.now()).set(CompanyIndexRelation::getDigitalOperationsDivisionLevel, companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionLevel()).set(CompanyIndexRelation::getDigitalOperationsDivisionScore, companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionScore()).set(CompanyIndexRelation::getCompetitivenessIndex, companyDigitalOperationsDivisionVO.getCompetitivenessIndex()).set(CompanyIndexRelation::getRiskIndex, companyDigitalOperationsDivisionVO.getRiskIndex()).set(CompanyIndexRelation::getExpansionForceIndex, companyDigitalOperationsDivisionVO.getExpansionForceIndex()).set(CompanyIndexRelation::getVitalityIndex, companyDigitalOperationsDivisionVO.getVitalityIndex()).set(CompanyIndexRelation::getInfluenceIndex, companyDigitalOperationsDivisionVO.getInfluenceIndex());
                companyIndexRelationMapper.update(null, wrapper);
                //查询关注了该公司的用户记录
                //todo 后续看是否能一次性查出来
                List<UserCompanyFollowIndex> userCompanyFollowIndices = userCompanyFollowIndexMapper.queryUserCompanyFollowIndexByCompanyId(companyId);
                userCompanyFollowIndices.forEach(userCompanyFollowIndex -> {
                    Boolean changeStatus = false;
                    StringBuffer stringBuffer = new StringBuffer();
                    log.info("开始对比公司异动信息,companyId{},userCompanyFollowIndexId={}", companyId, userCompanyFollowIndex.getId());
                    //对比是否有变化 若有则增加异动记录
                    //比较竞争力指数
                    String competitivenessIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getCompetitivenessIndex(), companyDigitalOperationsDivisionVO.getCompetitivenessIndex());
                    if (StringUtils.isNotBlank(competitivenessIndexResult)) {
                        stringBuffer.append("竞争力指数" + competitivenessIndexResult).append("；");
                        changeStatus = true;
                    }
                    String influenceIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getInfluenceIndex(), companyDigitalOperationsDivisionVO.getInfluenceIndex());
                    if (StringUtils.isNotBlank(influenceIndexResult)) {
                        stringBuffer.append("影响力指数" + influenceIndexResult).append("；");
                        changeStatus = true;
                    }
                    String riskIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getRiskIndex(), companyDigitalOperationsDivisionVO.getRiskIndex());
                    if (StringUtils.isNotBlank(riskIndexResult)) {
                        stringBuffer.append("风险指数" + riskIndexResult).append("；");
                        changeStatus = true;
                    }
                    String expansionForceIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getExpansionForceIndex(), companyDigitalOperationsDivisionVO.getExpansionForceIndex());
                    if (StringUtils.isNotBlank(expansionForceIndexResult)) {
                        stringBuffer.append("扩张力指数" + expansionForceIndexResult).append("；");
                        changeStatus = true;
                    }
                    String vitalityIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getVitalityIndex(), companyDigitalOperationsDivisionVO.getVitalityIndex());
                    if (StringUtils.isNotBlank(vitalityIndexResult)) {
                        stringBuffer.append("生命力指数" + vitalityIndexResult).append("；");
                        changeStatus = true;
                    }

                    String indexBeforeSnapshot = JSONObject.toJSONString(userCompanyFollowIndex);
                    //更新用户的指数
                    userCompanyFollowIndex.setInfluenceIndex(companyDigitalOperationsDivisionVO.getInfluenceIndex());
                    userCompanyFollowIndex.setRiskIndex(companyDigitalOperationsDivisionVO.getRiskIndex());
                    userCompanyFollowIndex.setVitalityIndex(companyDigitalOperationsDivisionVO.getVitalityIndex());
                    userCompanyFollowIndex.setCompetitivenessIndex(companyDigitalOperationsDivisionVO.getCompetitivenessIndex());
                    userCompanyFollowIndex.setExpansionForceIndex(companyDigitalOperationsDivisionVO.getExpansionForceIndex());
                    userCompanyFollowIndex.setUpdatedTime(LocalDateTime.now());
                    userCompanyFollowIndexMapper.updateById(userCompanyFollowIndex);
                    String indexAfterSnapshot = JSONObject.toJSONString(userCompanyFollowIndex);
                    if (changeStatus) {
                        stringBuffer.replace(stringBuffer.length() - 1, stringBuffer.length(), "。");
                        //增加异动记录
                        //todo 先不考虑重复情况
                        UserCompanyFollowIndexChangeRecord userCompanyFollowIndexChangeRecord = new UserCompanyFollowIndexChangeRecord();
                        userCompanyFollowIndexChangeRecord.setUserCompanyFollowId(userCompanyFollowIndex.getUserCompanyFollowId());
                        userCompanyFollowIndexChangeRecord.setIndexBeforeSnapshot(indexBeforeSnapshot);
                        userCompanyFollowIndexChangeRecord.setIndexAfterSnapshot(indexAfterSnapshot);
                        userCompanyFollowIndexChangeRecord.setNotice(stringBuffer.toString());
                        userCompanyFollowIndexChangeRecord.setUserCompanyFollowIndexId(userCompanyFollowIndex.getId());
                        userCompanyFollowIndexChangeRecord.setCreateTime(LocalDateTime.now());
                        userCompanyFollowIndexChangeRecord.setReadStatus(0);
                        userCompanyFollowIndexChangeRecordMapper.insert(userCompanyFollowIndexChangeRecord);
                        userCompanyFollowMapper.addChangeNum(userCompanyFollowIndex.getUserCompanyFollowId());
                        //推入redis中
                        redisTemplate.opsForList().leftPush(COMPANY_CHANGE_PUSH_KEY, String.valueOf(userCompanyFollowIndexChangeRecord.getId()));
                    }
                });


            } catch (Exception e) {
                log.error("处理企业指数异常companyId:{},e:", companyId, e);
            }

        });
        if (Boolean.TRUE.equals(push)){
            appUniAppCompanyPush();
        }
        redisTemplate.delete(COMPANY_CHANGE_TASK_STATUS);
    }

    @Scheduled(cron = "59 59 23 * * ?")
    public void companyTask() {
        //开始设置定时任务
        log.info("companyTask:开始设置定时任务");
        String companyChangeTaskStatusValue = redisTemplate.opsForValue().get(COMPANY_CHANGE_TASK_STATUS);
        if (StringUtils.isNotBlank(companyChangeTaskStatusValue)) {
            log.info("companyTask:定时任务已存在{}", companyChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(COMPANY_CHANGE_TASK_STATUS, new DateTime().toString("yyyy-MM-dd HH:mm:ss"));
        //查询当前已关注企业 去重复
        List<String> companyIds = userCompanyFollowMapper.focusCompanyIds(null);
        if (CollectionUtils.isEmpty(companyIds)) {
            log.info("当前无正关注企业");
            //删除rediskey
            redisTemplate.delete(COMPANY_CHANGE_TASK_STATUS);
            return;
        }
        //查询企业当前的指数
        companyIds.forEach(companyId -> {
            try {
                //查询企业信息
                CompanyDetail companyDetail = iCompanySearchService.findCompanyInfo(companyId);
                if (Objects.isNull(companyDetail)) {
                    log.error("companyTask:查询企业信息不存在companyId:{}", companyId);
                    return;
                }
                CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO = queryCompanyDigitalOperationsDivision(companyId, companyDetail.getName());
                if (Objects.isNull(companyDigitalOperationsDivisionVO)) {
                    log.error("companyTask:组装指数信息不存在:companyId{},companyName={}", companyId, companyDetail.getName());
                    return;
                }
                //更新指数
                LambdaUpdateWrapper<CompanyIndexRelation> wrapper = new LambdaUpdateWrapper<>();
                wrapper.eq(CompanyIndexRelation::getCompanyId, companyId).set(CompanyIndexRelation::getUpdateTime, LocalDateTime.now()).set(CompanyIndexRelation::getDigitalOperationsDivisionLevel, companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionLevel()).set(CompanyIndexRelation::getDigitalOperationsDivisionScore, companyDigitalOperationsDivisionVO.getDigitalOperationsDivisionScore()).set(CompanyIndexRelation::getCompetitivenessIndex, companyDigitalOperationsDivisionVO.getCompetitivenessIndex()).set(CompanyIndexRelation::getRiskIndex, companyDigitalOperationsDivisionVO.getRiskIndex()).set(CompanyIndexRelation::getExpansionForceIndex, companyDigitalOperationsDivisionVO.getExpansionForceIndex()).set(CompanyIndexRelation::getVitalityIndex, companyDigitalOperationsDivisionVO.getVitalityIndex()).set(CompanyIndexRelation::getInfluenceIndex, companyDigitalOperationsDivisionVO.getInfluenceIndex());
                companyIndexRelationMapper.update(null, wrapper);
                //查询关注了该公司的用户记录
                //todo 后续看是否能一次性查出来
                List<UserCompanyFollowIndex> userCompanyFollowIndices = userCompanyFollowIndexMapper.queryUserCompanyFollowIndexByCompanyId(companyId);
                userCompanyFollowIndices.forEach(userCompanyFollowIndex -> {
                    Boolean changeStatus = false;
                    StringBuffer stringBuffer = new StringBuffer();
                    stringBuffer.append(companyDetail.getName()).append("-");
                    log.info("开始对比公司异动信息,companyId{},userCompanyFollowIndexId={}", companyId, userCompanyFollowIndex.getId());
                    //对比是否有变化 若有则增加异动记录
                    //比较竞争力指数
                    String competitivenessIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getCompetitivenessIndex(), companyDigitalOperationsDivisionVO.getCompetitivenessIndex());
                    if (StringUtils.isNotBlank(competitivenessIndexResult)) {
                        stringBuffer.append("竞争力指数" + competitivenessIndexResult).append(";");
                        changeStatus = true;
                    }
                    String influenceIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getInfluenceIndex(), companyDigitalOperationsDivisionVO.getInfluenceIndex());
                    if (StringUtils.isNotBlank(influenceIndexResult)) {
                        stringBuffer.append("影响力指数" + influenceIndexResult).append(";");
                        changeStatus = true;
                    }
                    String riskIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getRiskIndex(), companyDigitalOperationsDivisionVO.getRiskIndex());
                    if (StringUtils.isNotBlank(riskIndexResult)) {
                        stringBuffer.append("风险指数" + riskIndexResult).append(";");
                        changeStatus = true;
                    }
                    String expansionForceIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getExpansionForceIndex(), companyDigitalOperationsDivisionVO.getExpansionForceIndex());
                    if (StringUtils.isNotBlank(expansionForceIndexResult)) {
                        stringBuffer.append("扩张力指数" + expansionForceIndexResult).append(";");
                        changeStatus = true;
                    }
                    String vitalityIndexResult = compareUpDownOver5Percent(userCompanyFollowIndex.getVitalityIndex(), companyDigitalOperationsDivisionVO.getVitalityIndex());
                    if (StringUtils.isNotBlank(vitalityIndexResult)) {
                        stringBuffer.append("生命力指数" + vitalityIndexResult).append(";");
                        changeStatus = true;
                    }

                    String indexBeforeSnapshot = JSONObject.toJSONString(userCompanyFollowIndex);
                    //更新用户的指数
                    userCompanyFollowIndex.setInfluenceIndex(companyDigitalOperationsDivisionVO.getInfluenceIndex());
                    userCompanyFollowIndex.setRiskIndex(companyDigitalOperationsDivisionVO.getRiskIndex());
                    userCompanyFollowIndex.setVitalityIndex(companyDigitalOperationsDivisionVO.getVitalityIndex());
                    userCompanyFollowIndex.setCompetitivenessIndex(companyDigitalOperationsDivisionVO.getCompetitivenessIndex());
                    userCompanyFollowIndex.setExpansionForceIndex(companyDigitalOperationsDivisionVO.getExpansionForceIndex());
                    userCompanyFollowIndex.setUpdatedTime(LocalDateTime.now());
                    userCompanyFollowIndexMapper.updateById(userCompanyFollowIndex);
                    String indexAfterSnapshot = JSONObject.toJSONString(userCompanyFollowIndex);
                    if (changeStatus) {
                        stringBuffer.replace(stringBuffer.length() - 1, stringBuffer.length(), ".");
                        //增加异动记录
                        //todo 先不考虑重复情况
                        UserCompanyFollowIndexChangeRecord userCompanyFollowIndexChangeRecord = new UserCompanyFollowIndexChangeRecord();
                        userCompanyFollowIndexChangeRecord.setUserCompanyFollowId(userCompanyFollowIndex.getUserCompanyFollowId());
                        userCompanyFollowIndexChangeRecord.setIndexBeforeSnapshot(indexBeforeSnapshot);
                        userCompanyFollowIndexChangeRecord.setIndexAfterSnapshot(indexAfterSnapshot);
                        userCompanyFollowIndexChangeRecord.setNotice(stringBuffer.toString());
                        userCompanyFollowIndexChangeRecord.setUserCompanyFollowIndexId(userCompanyFollowIndex.getId());
                        userCompanyFollowIndexChangeRecord.setCreateTime(LocalDateTime.now());
                        userCompanyFollowIndexChangeRecord.setReadStatus(0);
                        userCompanyFollowIndexChangeRecordMapper.insert(userCompanyFollowIndexChangeRecord);
                        userCompanyFollowMapper.addChangeNum(userCompanyFollowIndex.getUserCompanyFollowId());
                        //推入redis中
                        redisTemplate.opsForList().leftPush(COMPANY_CHANGE_PUSH_KEY, String.valueOf(userCompanyFollowIndexChangeRecord.getId()));
                    }
                });


            } catch (Exception e) {
                log.error("处理企业指数异常companyId:{},e:", companyId, e);
            }

        });
        redisTemplate.delete(COMPANY_CHANGE_TASK_STATUS);
    }


    public CompanyDigitalOperationsDivisionVO queryCompanyDigitalOperationsDivision(String companyId, String companyName) {
        CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO = new CompanyDigitalOperationsDivisionVO();
        companyDigitalOperationsDivisionVO.setCompanyId(companyId);
        //查询企业生命力指数图表
        try {
            CompanyDetailDto companyDetailDto = new CompanyDetailDto();
            companyDetailDto.setCompanyInfoId(companyId);
            CompanyEdviRadarSetVo companyEdviRadarSetVo = iEdviRadarChartService.getEdviAccountInfo(companyDetailDto);
            TensionIndexDto tensionIndexDto = new TensionIndexDto();
            tensionIndexDto.setCompanyId(companyId);
            tensionIndexDto.setCompanyName(companyName);
            TensionIndexsVo tensionIndexsVo = companyLifeIndexService.getTensionIndexNew(tensionIndexDto);
            Map<String, Object> calculateCompanyMetricsMap = entDigRiskService.calculateCompanyMetrics(companyId);
            InfluenceDto influenceDto = new InfluenceDto();
            influenceDto.setCompanyId(companyId);
            influenceDto.setCompanyName(companyName);
            InfluenceInfoVo influenceInfoVo = companyLifeIndexService.getInfluenceIndex(influenceDto);
            CompetitivenessDto competitivenessDto = new CompetitivenessDto();
            competitivenessDto.setCompanyId(companyId);
            List<CompanyCompetitivenessVo> companyCompetitivenessVos = competitivenessService.companyChart(competitivenessDto);
            AtomicReference<Double> index = new AtomicReference<>(0d);
            if (!CollectionUtils.isEmpty(companyCompetitivenessVos)) {
                companyCompetitivenessVos.stream().filter(companyCompetitivenessVo -> companyCompetitivenessVo.getIndexType().equals("4") && Objects.nonNull(companyCompetitivenessVo.getIndex())).findFirst().ifPresent(companyCompetitivenessVo -> {
                    index.set(companyCompetitivenessVo.getIndex());
                });
            }
            if (Objects.isNull(companyEdviRadarSetVo)) {
                log.error("企业生命力指数图表 获取异常companyId:{},companyName:{}", companyId, companyName);
                companyEdviRadarSetVo = new CompanyEdviRadarSetVo();
                CompanyEdviRadarChartVo companyEdviRadarChartVo = new CompanyEdviRadarChartVo();
                companyEdviRadarChartVo.setRadarScore(0);
                companyEdviRadarSetVo.setCompanyEdviRadarChartVo(companyEdviRadarChartVo);
            }
            if (Objects.isNull(tensionIndexsVo)) {
                log.error("企业数字扩张力指数 获取异常companyId:{},companyName:{}", companyId, companyName);
                tensionIndexsVo = new TensionIndexsVo();
                tensionIndexsVo.setTensionIndexDivide(new BigDecimal(0));
            }
            if (Objects.isNull(influenceInfoVo)) {
                log.error("企业影响力指数图表 获取异常companyId:{},companyName:{}", companyId, companyName);
                influenceInfoVo = new InfluenceInfoVo();
                influenceInfoVo.setInfluenceIndexDivide(new BigDecimal(0));
            }
            //统计总和
            BigDecimal scoreTotal = new BigDecimal(companyEdviRadarSetVo.getCompanyEdviRadarChartVo().getRadarScore()).add(tensionIndexsVo.getTensionIndexDivide()).add(new BigDecimal(calculateCompanyMetricsMap.getOrDefault("totalScore", "0").toString())).add(influenceInfoVo.getInfluenceIndexDivide()).add(new BigDecimal(index.get()));
            BigDecimal avg = scoreTotal.divide(new BigDecimal(5), 2, RoundingMode.HALF_UP);

            companyDigitalOperationsDivisionVO.setVitalityIndex(new BigDecimal(companyEdviRadarSetVo.getCompanyEdviRadarChartVo().getRadarScore()));
            companyDigitalOperationsDivisionVO.setExpansionForceIndex(tensionIndexsVo.getTensionIndexDivide());
            companyDigitalOperationsDivisionVO.setRiskIndex(new BigDecimal(calculateCompanyMetricsMap.getOrDefault("totalScore", "0").toString()));
            companyDigitalOperationsDivisionVO.setInfluenceIndex(influenceInfoVo.getInfluenceIndexDivide());
            companyDigitalOperationsDivisionVO.setCompetitivenessIndex(new BigDecimal(index.get()));
            companyDigitalOperationsDivisionVO.setDigitalOperationsDivisionScore(avg);
            companyDigitalOperationsDivisionVO.setDigitalOperationsDivisionLevel(ScoreUtil.transScore(avg.setScale(0, RoundingMode.HALF_UP).intValue()));
        } catch (Exception e) {
            log.error("数字运营分计算异常companyId={},companyName={},e", companyId, companyName, e);
            return null;
        }
        return companyDigitalOperationsDivisionVO;
    }


    /**
     * 保存用户关注公司指数表
     *
     * @param companyDigitalOperationsDivisionVO
     */
    @Transactional
    public void adduserCompanyFollowIndex(CompanyDigitalOperationsDivisionVO companyDigitalOperationsDivisionVO, Long userId, Long userCompanyFollowId) {
        UserCompanyFollowIndex userCompanyFollowIndex = new UserCompanyFollowIndex();
        BeanUtils.copyProperties(companyDigitalOperationsDivisionVO, userCompanyFollowIndex);
        userCompanyFollowIndex.setUserId(userId);
        userCompanyFollowIndex.setUserCompanyFollowId(userCompanyFollowId);
        userCompanyFollowIndex.setCreatedTime(LocalDateTime.now());
        userCompanyFollowIndex.setUpdatedTime(LocalDateTime.now());
        userCompanyFollowIndexMapper.insert(userCompanyFollowIndex);
    }

    public static String compareUpDownOver5Percent(BigDecimal oldNum, BigDecimal newNum) {
        BigDecimal diff = newNum.subtract(oldNum);
        if (oldNum.compareTo(BigDecimal.ZERO) == 0) {
            log.error("历史数据为0,无法计算幅度");
            return null;
        }
        BigDecimal percent = diff.divide(oldNum.abs(), 4, RoundingMode.HALF_UP);
        BigDecimal p5 = new BigDecimal("0.05");
        BigDecimal n5 = new BigDecimal("-0.05");

        String format = "%s至%s分，%s%s";
        if (percent.compareTo(p5) >= 0) {
            //上涨
//            return "上涨幅度达到" + percent.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP) + "%";
            return String.format(format, "上涨", newNum, "上涨幅度达到", percent.multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP) + "%");
        } else if (percent.compareTo(n5) <= 0) {
            //下跌
//            return "下跌幅度达到" + percent.abs().multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP) + "%";
            return String.format(format, "下跌", newNum, "下跌幅度", percent.abs().multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP) + "%");

        } else {
            //正常
            return null;
        }
    }

    @Scheduled(cron = "0 0 9 * * ?", zone = "Asia/Shanghai")
    public void appUniAppCompanyPush() {
        log.info("appUniAppCompanyPush:开始设置定时任务");
        String companyChangeTaskStatusValue = redisTemplate.opsForValue().get(COMPANY_CHANGE_PUSH_TASK_KEY);
        if (StringUtils.isNotBlank(companyChangeTaskStatusValue)) {
            log.info("appUniAppCompanyPush:任务已运行中,请勿重复运行{}",companyChangeTaskStatusValue);
            return;
        }
        redisTemplate.opsForValue().set(COMPANY_CHANGE_PUSH_TASK_KEY, new DateTime().toString("yyyyMMddHHMMss"));
        while (true) {
            String companyChangeIdValue = redisTemplate.opsForList().leftPop(COMPANY_CHANGE_PUSH_KEY);
            if (StringUtils.isBlank(companyChangeIdValue)) {
                break;
            }
            Long companyChangeId = Long.valueOf(companyChangeIdValue);
            UserCompanyFollowIndexChangeRecord userCompanyFollowIndexChangeRecord = userCompanyFollowIndexChangeRecordMapper.selectById(companyChangeId);
            if (Objects.isNull(userCompanyFollowIndexChangeRecord)) {
                log.error("推送企业指数消息异常--{}", companyChangeId);
                continue;
            }
            if (userCompanyFollowIndexChangeRecord.getPushTime().compareTo(0L) > 0) {
                log.error("消息已推送--{}", companyChangeId);
                continue;
            }
            UserCompanyFollow userCompanyFollow = userCompanyFollowMapper.selectById(userCompanyFollowIndexChangeRecord.getUserCompanyFollowId());
            if (Objects.isNull(userCompanyFollow)) {
                continue;
            }
            UniAppPushDTO uniAppPushDTO = buildUniAppPushDTO(userCompanyFollow, userCompanyFollowIndexChangeRecord);
            iUniAppPushService.pushMessage(uniAppPushDTO);
            userCompanyFollowIndexChangeRecord.setPushTime(System.currentTimeMillis());
            userCompanyFollowIndexChangeRecordMapper.updateById(userCompanyFollowIndexChangeRecord);
        }
        redisTemplate.delete(COMPANY_CHANGE_PUSH_TASK_KEY);

    }


    UniAppPushDTO buildUniAppPushDTO(UserCompanyFollow userCompanyFollow, UserCompanyFollowIndexChangeRecord userCompanyFollowIndexChangeRecord) {
        UniAppPushDTO uniAppPushDTO = new UniAppPushDTO();
        uniAppPushDTO.setUserId(userCompanyFollow.getUserId());
        uniAppPushDTO.setBusinessId(String.valueOf(userCompanyFollow.getId()));
        uniAppPushDTO.setRelationId(String.valueOf(userCompanyFollowIndexChangeRecord.getId()));
        uniAppPushDTO.setMessageTitle("关注的企业指数异动");
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("source", MessageSourceEnum.COMPANY.getCode());
        jsonObject.put("id", userCompanyFollow.getId());
        uniAppPushDTO.setMessageVariable(jsonObject.toJSONString());
        uniAppPushDTO.setMessageSourceEnum(MessageSourceEnum.COMPANY);
        uniAppPushDTO.setMessageType(MessageTypeEnum.SUBSCRIBE);
        String messageNote = String.format("【%s】指数异动", userCompanyFollow.getCompanyName());
        uniAppPushDTO.setMessageNote(messageNote);
        return uniAppPushDTO;
    }

    /**
     * payload: {
     *   page: "/pages/order/detail", // 详情页路径
     *   id: "123456"                 // 详情ID
     * }
     */
}
