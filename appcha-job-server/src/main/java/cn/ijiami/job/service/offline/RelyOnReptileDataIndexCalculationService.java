package cn.ijiami.job.service.offline;

import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.doris.*;
import cn.ijiami.job.entity.es.AppChannelEntity;
import cn.ijiami.job.entity.es.CompanyEntity;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.statistics.*;
import cn.ijiami.job.mapper.*;
import cn.ijiami.job.util.DateTimeUtils;
import cn.ijiami.job.writer.EsWriter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2025-8-28 15:03
 *
 * 依赖爬虫数据计算指数实现类
 */


@Service
public class RelyOnReptileDataIndexCalculationService {

    private static final Logger logger = LoggerFactory.getLogger(RelyOnReptileDataIndexCalculationService.class);

    @Autowired
    private AppMonthSearchIndexMapper appMonthSearchIndexMapper;

    @Autowired
    private AppChannelOnlyCommentMapper appChannelOnlyCommentMapper;

    @Autowired
    private PullHookMonthEvaluateMapper pullHookMonthEvaluateMapper;

    @Autowired
    private CompanyMonthSearchIndexMapper companyMonthSearchIndexMapper;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private CompanyRepresentativeAppMapper companyRepresentativeAppMapper;

    @Autowired
    private CompanyBrandMonthSearchIndexMapper companyBrandMonthSearchIndexMapper;

    @Autowired
    private DrciService drciService;

    @Autowired
    private EsWriter esWriter;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final ExecutorService executorService;

    public RelyOnReptileDataIndexCalculationService(ExecutorService executorService) {
        this.executorService = executorService;
    }


    /**
     * 应用基于爬虫数据计算指数----->全量
     *
     * @param esAppLifeIndex
     */
    public void appRelyOnReptileDataIndexCalculationStart(EsAppLifeIndex esAppLifeIndex) {
        //当前年月
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        int year = today.getYear();
        List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
        for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
            //计算app每月负面评价占比
            calculateEveMonthNegativeEvaluationRatio(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
            //计算app每月数字资产影响力
            calculateEveMonthBrandExposure(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
            //计算app每月用户口碑
            calculateEveMonthUserEvaluateScore(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
        }
        //负面评价占比数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO);
        //数字资产影响力数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.BRAND_EXPOSURE);
        //用户口碑数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.USER_FEELING);
        int lastMonth = currentMonth > 1 ? currentMonth - 1 : 12;
        int oldYear = currentMonth > 1 ? year : year - 1;
        //查询应用搜索指数并写入es
        QueryWrapper<AppMonthSearchIndex> queryWrapper = new QueryWrapper<AppMonthSearchIndex>();
        queryWrapper.eq("armp_app_id", esAppLifeIndex.getId());
        queryWrapper.eq("year", oldYear);
        queryWrapper.eq("month", lastMonth);
        queryWrapper.eq("platform_type", 2);
        List<AppMonthSearchIndex> appMonthSearchIndexList = appMonthSearchIndexMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(appEveMonthIndexInfoList)) {
            esAppLifeIndex.setAppSearchIndex(appMonthSearchIndexList.stream().mapToLong(AppMonthSearchIndex::getValue).sum());
        } else {
            QueryWrapper<AppMonthSearchIndex> queryWrapper3 = new QueryWrapper<AppMonthSearchIndex>();
            queryWrapper3.eq("armp_app_id", esAppLifeIndex.getId());
            queryWrapper3.eq("platform_type", 2);
            queryWrapper3.orderByDesc("year").orderByDesc("month");
            queryWrapper3.last("limit 1");
            AppMonthSearchIndex monthSearchIndex = appMonthSearchIndexMapper.selectOne(queryWrapper3);
            //应用完全没有搜索指数,则上月搜索指数标准得分=0
            if(null != monthSearchIndex) {
                esAppLifeIndex.setAppSearchIndex(monthSearchIndex.getValue());
            }else {
                esAppLifeIndex.setAppSearchIndex(0L);
            }
        }
    }

    /***
     * 企业基于爬虫数据指数计算----->全量
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
     */
    public void companyRelyOnReptileDataIndexCalculationStart(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList) {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        int year = today.getYear();
        int oldYear = year - 1;
        //计算企业负面评价占比
        calculateCompanyNegativeEvaluationRatio(esCompanyLifeIndex,esAppLifeIndexList);
        //计算企业用户口碑
        calculateCompanyUserGoodFeeling(esCompanyLifeIndex,esAppLifeIndexList);
        //计算企业数字资产影响力
        calculateBrandExposureCount(esCompanyLifeIndex,esAppLifeIndexList);
        //计算企业口碑  V1.6.3版本注释
        //calculateCompanyReputationScore(esCompanyLifeIndex,year,oldYear,currentMonth,latestMonth);
        //计算品牌影响力
        calculateCompanyExposureCount(esCompanyLifeIndex,year,oldYear,currentMonth);
    }


    /**
     * 应用爬虫增量任务
     */
    public void runAppIncrementReptileOfflineTask() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String dateStr = yesterday.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        //每次取100条
        List<String> appTasks = redisTemplate.opsForSet().pop(RedisStrConstant.STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, 100L);
        if (appTasks != null) {
            for (String appInfo : appTasks) {
                executorService.submit(() -> {
                    try {
                        String[] parts = appInfo.split("\\|");
                        String appId = parts[0];
                        String type = parts[1];

                        LocalDate today = LocalDate.now();
                        int currentMonth = today.getMonth().getValue();
                        int year = today.getYear();
                        int lastMonth = currentMonth > 1 ? currentMonth - 1 : 12;
                        int oldYear = currentMonth > 1 ? year : year - 1;

                        EsAppLifeIndex esAppLifeIndex = commonQueryService.findAppchaAppById(appId);
                        if (esAppLifeIndex != null){
                            if ("1".equals(type)){
                                //计算app负面评价占比详情、app用户口碑  以及企业负面评价占比、用户口碑
                                calculateIncrementIndex1(esAppLifeIndex,currentMonth,year);
                            }else if("2".equals(type)){
                                QueryWrapper<AppMonthSearchIndex> queryWrapper = new QueryWrapper<AppMonthSearchIndex>();
                                queryWrapper.eq("armp_app_id", esAppLifeIndex.getId());
                                queryWrapper.eq("year", oldYear);
                                queryWrapper.eq("month", lastMonth);
                                queryWrapper.eq("platform_type", 2);
                                List<AppMonthSearchIndex> appMonthSearchIndexList = appMonthSearchIndexMapper.selectList(queryWrapper);
                                if (!CollectionUtils.isEmpty(appMonthSearchIndexList)) {
                                    esAppLifeIndex.setAppSearchIndex(appMonthSearchIndexList.stream().mapToLong(AppMonthSearchIndex::getValue).sum());
                                } else {
                                    QueryWrapper<AppMonthSearchIndex> queryWrapper3 = new QueryWrapper<AppMonthSearchIndex>();
                                    queryWrapper3.eq("armp_app_id", esAppLifeIndex.getId());
                                    queryWrapper3.eq("platform_type", 2);
                                    queryWrapper3.orderByDesc("year").orderByDesc("month");
                                    queryWrapper3.last("limit 1");
                                    AppMonthSearchIndex monthSearchIndex = appMonthSearchIndexMapper.selectOne(queryWrapper3);
                                    //应用完全没有搜索指数,则上月搜索指数标准得分=0
                                    if(null != monthSearchIndex) {
                                        esAppLifeIndex.setAppSearchIndex(monthSearchIndex.getValue());
                                    }else {
                                        esAppLifeIndex.setAppSearchIndex(0L);
                                    }
                                }
                                //计算app数字资产影响力  企业数字资产影响力
                                calculateIncrementIndex2(esAppLifeIndex,currentMonth,year);
                            }
                            esWriter.modify(esAppLifeIndex, EsInfoConstant.FILED_APP_LIFE_INDEX);
                        }
                    } catch (Exception e) {
                        logger.error("应用爬虫增量任务异常：",e);
                    }
                });
            }
        }
    }

    /**
     * 企业爬虫增量任务
     */
    public void runCompanyIncrementReptileOfflineTask() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        String dateStr = yesterday.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        //每次取100条
        List<String> companyTasks = redisTemplate.opsForSet().pop(RedisStrConstant.STR_APPCHA_COMPANY_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, 100L);
        if (companyTasks != null) {
            for (String companyInfo : companyTasks) {
                executorService.submit(() -> {
                    try {
                        String[] parts = companyInfo.split("\\|");
                        String companyId = parts[0];
                        String type = parts[1];
                        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
                        if (esCompanyLifeIndex != null){
                            LocalDate today = LocalDate.now();
                            int currentMonth = today.getMonth().getValue();
                            int year = today.getYear();
                            int latestMonth = currentMonth > 1 ? currentMonth - 1 : 12;
                            int oldYear = year - 1;
                            /*if ("3".equals(type)){
                                calculateCompanyReputationScore(esCompanyLifeIndex,year,oldYear,currentMonth,latestMonth);
                            }else*/
                            if ("4".equals(type)){
                                //计算品牌影响力
                                calculateCompanyExposureCount(esCompanyLifeIndex,year,oldYear,currentMonth);
                            }
                            esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                        }
                    } catch (Exception e) {
                        logger.error("爬虫增量任务-品牌影响力异常",e);
                    }
                });
            }
        }
    }

    /**
     * 计算app负面评价占比
     *
     * @param appId
     * @return
     */
    public void calculateEveMonthNegativeEvaluationRatio(String appId, int month, int currentMonth, int year, AppEveMonthIndexInfo appEveMonthIndexInfo) {
        int year1 = month > currentMonth ? year - 1 : year;
        //获取当月应用主流渠道评价总分平均分
        Double totalCommentAvgScore = appChannelOnlyCommentMapper.getTotalCommentAvgScore(appId,year1,month);
        //app当月负面评价数占比
        if (null != totalCommentAvgScore){
            //防止脏数据
            if (totalCommentAvgScore > 5){
                totalCommentAvgScore = 5D;
            }
            //  P= (5−S)/4  S是应用的总评分（主流渠道评价总分平均分），范围在1到5之间。 P是负面评价的占比，范围在0到1之间，可以转换为百分比。
            BigDecimal negativeRate = BigDecimal.valueOf(5)
                    .subtract(BigDecimal.valueOf(totalCommentAvgScore))
                    .divide(BigDecimal.valueOf(4), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            negativeRate = negativeRate.setScale(2, RoundingMode.HALF_UP);
            appEveMonthIndexInfo.setEveMonthNegativeEvaluationRatio(negativeRate.doubleValue());
        }
    }


    /**
     * 计算app数字资产影响力
     * @param appId
     * @param month
     * @param currentMonth
     * @param year
     * @param appEveMonthIndexInfo
     */
    private void calculateEveMonthBrandExposure(String appId, int month, int currentMonth, int year, AppEveMonthIndexInfo appEveMonthIndexInfo){
        QueryWrapper<AppMonthSearchIndex> queryWrapper = new QueryWrapper<AppMonthSearchIndex>();
        queryWrapper.eq("armp_app_id", appId);
        if (month > currentMonth) {
            int oldYear = year - 1;
            queryWrapper.eq("year", oldYear);
        } else {
            queryWrapper.eq("year", year);
        }
        queryWrapper.eq("month", month);
        queryWrapper.eq("platform_type", 2);
        List<AppMonthSearchIndex> appMonthSearchIndexList = appMonthSearchIndexMapper.selectList(queryWrapper);
        if (!CollectionUtils.isEmpty(appMonthSearchIndexList)) {
            appEveMonthIndexInfo.setEveMonthBrandExposure(appMonthSearchIndexList.stream().mapToLong(AppMonthSearchIndex::getValue).sum());
        }
    }

    /**
     * 计算app每月用户口碑
     * @param appId
     * @param month
     * @param currentMonth
     * @param year
     * @param appEveMonthIndexInfo
     */
    private void calculateEveMonthUserEvaluateScore(String appId, int month, int currentMonth, int year, AppEveMonthIndexInfo appEveMonthIndexInfo){
        int year1 = month > currentMonth ? year - 1 : year;
        //获取当月应用主流渠道评价总分平均分
        Double totalCommentAvgScore = appChannelOnlyCommentMapper.getTotalCommentAvgScore(appId,year1,month);
        if (null != totalCommentAvgScore){
            //防止脏数据
            if (totalCommentAvgScore > 5){
                totalCommentAvgScore = 5D;
            }
            //应用总评分*20
            BigDecimal result = BigDecimal.valueOf(totalCommentAvgScore)
                    .multiply(BigDecimal.valueOf(20))
                    .setScale(4, RoundingMode.HALF_UP);
            appEveMonthIndexInfo.setEveMonthUserEvaluateScore(result.doubleValue());
        }
    }

    /**
     * 计算企业数字资产影响力
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
     */
    private void calculateBrandExposureCount(EsCompanyLifeIndex esCompanyLifeIndex, List<EsAppLifeIndex> esAppLifeIndexList){
        //循环应用
        for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
            if (null != esAppLifeIndex.getAppEveMonthIndexInfo()  && esAppLifeIndex.getAppEveMonthIndexInfo().size() > 0){
                //按照月份排序（支持跨年），找到数字资产影响力不为空的数据
                AppEveMonthIndexInfo appEveMonthIndexInfo =
                        getFirstNotNullByMonthOrder(
                                esAppLifeIndex.getAppEveMonthIndexInfo(),
                                AppEveMonthIndexInfo::getEveMonthBrandExposure);
                if (null != appEveMonthIndexInfo){
                    //赋值
                    esCompanyLifeIndex.setBrandExposureCount(appEveMonthIndexInfo.getEveMonthBrandExposure());
                    //存入此指数计算时用到的代表性应用
                    List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                            commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.BRAND_EXPOSURE.getValue());
                    esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    return;
                }
            }
        }
    }

    /**
     * 计算品牌影响力   企业名称360曝光次数+代表性应用360曝光次数+企业名下品牌（天眼查）360曝光次数
     * @param esCompanyLifeIndex
     * @param year
     * @param oldYear
     * @param currentMonth
     */
    private void calculateCompanyExposureCount(EsCompanyLifeIndex esCompanyLifeIndex, int year,int oldYear,int currentMonth){
        try {
            Long companyExposureCount = null;
            String companyRepresentativeAppId = null;
            //1.企业名称360曝光次数 查找半年内 年-月最大的一条
            CompanyMonthSearchIndex companyMonthSearchIndex = companyMonthSearchIndexMapper.selectLatestHalfYear(esCompanyLifeIndex.getId(),1);
            if (companyMonthSearchIndex != null){
                companyExposureCount = companyMonthSearchIndex.getValue();
            }
            //2.代表性应用360曝光次数  AppMonthSearchIndex
            QueryWrapper<CompanyRepresentativeApp> companyRepresentativeAppQueryWrapper = new QueryWrapper<CompanyRepresentativeApp>();
            companyRepresentativeAppQueryWrapper.eq("id", esCompanyLifeIndex.getId());
            companyRepresentativeAppQueryWrapper.orderByDesc("create_time");
            companyRepresentativeAppQueryWrapper.last("limit 1");
            CompanyRepresentativeApp companyRepresentativeApp = companyRepresentativeAppMapper.selectOne(companyRepresentativeAppQueryWrapper);
            if (companyRepresentativeApp != null){
                companyRepresentativeAppId = companyRepresentativeApp.getAppId();
                //根据代表性应用找曝光次数 查找半年内 年-月最大的一条
                AppMonthSearchIndex appMonthSearchIndex =appMonthSearchIndexMapper.selectLatestHalfYear(companyRepresentativeApp.getAppId(),1);
                if (appMonthSearchIndex != null){
                    if (companyExposureCount == null) {
                        companyExposureCount = appMonthSearchIndex.getValue();
                    } else {
                        companyExposureCount += appMonthSearchIndex.getValue();
                    }
                }
            }
            //3.企业名下品牌（天眼查）360曝光次数 查找半年内 年-月最大的一条
            CompanyBrandMonthSearchIndex companyBrandMonthSearchIndex = companyBrandMonthSearchIndexMapper.selectLatestHalfYear(esCompanyLifeIndex.getId(),1);
            if (companyBrandMonthSearchIndex != null){
                if (companyExposureCount == null) {
                    companyExposureCount = companyBrandMonthSearchIndex.getValue();
                } else {
                    companyExposureCount += companyBrandMonthSearchIndex.getValue();
                }
            }
            if (null != companyExposureCount){
                esCompanyLifeIndex.setCompanyExposureCount(companyExposureCount);
            }

            //当前年月
            List<Integer> monthList = DateTimeUtils.getCurrentMonthList();
            List<CompanyEveMonthIndexInfo> companyEveMonthIndexInfoList = Optional.ofNullable(esCompanyLifeIndex.getCompanyEveMonthIndexInfo())
                    .orElse(Collections.emptyList());
            // 按月份转成 map
            Map<Integer, CompanyEveMonthIndexInfo> monthMap = companyEveMonthIndexInfoList.stream()
                    .collect(Collectors.toMap(CompanyEveMonthIndexInfo::getMonth, info -> info, (a, b) -> a));

            List<CompanyEveMonthIndexInfo> resultList = new ArrayList<>();
            for (Integer month : monthList) {
                CompanyEveMonthIndexInfo companyEveMonthIndexInfo = monthMap.get(month);
                if (companyEveMonthIndexInfo == null){
                    companyEveMonthIndexInfo = new CompanyEveMonthIndexInfo();
                }
                companyEveMonthIndexInfo.setMonth(month);
                //默认初始值
                Long eveMonthCompanyExposure = null;

                //1.企业名称360曝光次数
                QueryWrapper<CompanyMonthSearchIndex> eveMonthCompany = new QueryWrapper<>();
                eveMonthCompany.eq("armp_company_id", esCompanyLifeIndex.getId());
                eveMonthCompany.eq("month", month);
                eveMonthCompany.eq("year", month > currentMonth ? oldYear : year);
                eveMonthCompany.eq("platform_type", 1);
                eveMonthCompany.last("limit 1");
                CompanyMonthSearchIndex monthSearchIndex = companyMonthSearchIndexMapper.selectOne(eveMonthCompany);
                if (monthSearchIndex != null){
                    eveMonthCompanyExposure = monthSearchIndex.getValue();
                }
                //2.代表性应用360曝光次数
                if (null != companyRepresentativeAppId){
                    QueryWrapper<AppMonthSearchIndex> appMonthSearchIndexQueryWrapper = new QueryWrapper();
                    appMonthSearchIndexQueryWrapper.eq("armp_app_id", companyRepresentativeAppId);
                    appMonthSearchIndexQueryWrapper.eq("month", month);
                    appMonthSearchIndexQueryWrapper.eq("year", month > currentMonth ? oldYear : year);
                    appMonthSearchIndexQueryWrapper.eq("platform_type", 1);
                    appMonthSearchIndexQueryWrapper.last("limit 1");
                    AppMonthSearchIndex appMonthSearchIndex = appMonthSearchIndexMapper.selectOne(appMonthSearchIndexQueryWrapper);
                    if (appMonthSearchIndex != null){
                        eveMonthCompanyExposure =
                                eveMonthCompanyExposure == null
                                        ? appMonthSearchIndex.getValue()
                                        : eveMonthCompanyExposure + appMonthSearchIndex.getValue();
                    }
                }
                //3.企业名下品牌（天眼查）360曝光次数
                QueryWrapper<CompanyBrandMonthSearchIndex> companyBrandMonthSearchIndexQueryWrapper = new QueryWrapper();
                companyBrandMonthSearchIndexQueryWrapper.eq("armp_company_id", esCompanyLifeIndex.getId());
                companyBrandMonthSearchIndexQueryWrapper.eq("month", month);
                companyBrandMonthSearchIndexQueryWrapper.eq("year", month > currentMonth ? oldYear : year);
                companyBrandMonthSearchIndexQueryWrapper.eq("platform_type", 1);
                companyBrandMonthSearchIndexQueryWrapper.last("limit 1");
                CompanyBrandMonthSearchIndex companyBrandMonthSearchIndex1 = companyBrandMonthSearchIndexMapper.selectOne(companyBrandMonthSearchIndexQueryWrapper);
                if (companyBrandMonthSearchIndex1 != null){
                    eveMonthCompanyExposure =
                            eveMonthCompanyExposure == null
                                    ? companyBrandMonthSearchIndex1.getValue()
                                    : eveMonthCompanyExposure + companyBrandMonthSearchIndex1.getValue();
                }
                companyEveMonthIndexInfo.setEveMonthCompanyExposure(eveMonthCompanyExposure);
                resultList.add(companyEveMonthIndexInfo);
            }
            //企业品牌影响力数据填充
            commonQueryService.dataFillingCompanyExposureCount(resultList);
            esCompanyLifeIndex.setCompanyEveMonthIndexInfo(resultList);
        }catch (Exception e){
            logger.error("计算品牌影响力异常，企业id:{}", esCompanyLifeIndex.getId(), e);
        }
    }

    /**
     * 计算企业口碑
     * @param esCompanyLifeIndex
     * @param year
     * @param oldYear
     * @param currentMonth
     * @param latestMonth
     */
    private void calculateCompanyReputationScore(EsCompanyLifeIndex esCompanyLifeIndex, int year,int oldYear,int currentMonth,int latestMonth){
        try {
            //当前年月
            List<Integer> monthList = DateTimeUtils.getCurrentMonthList();
            //企业口碑
            List<CompanyEveMonthIndexInfo> companyEveMonthIndexInfoList = Optional.ofNullable(esCompanyLifeIndex.getCompanyEveMonthIndexInfo())
                    .orElse(Collections.emptyList());
            // 按月份转成 map
            Map<Integer, CompanyEveMonthIndexInfo> monthMap = companyEveMonthIndexInfoList.stream()
                    .collect(Collectors.toMap(CompanyEveMonthIndexInfo::getMonth, info -> info, (a, b) -> a));

            List<CompanyEveMonthIndexInfo> resultList = new ArrayList<>();
            Double eveMonthReputationScore = Double.valueOf(0);
            for (Integer month : monthList) {
                CompanyEveMonthIndexInfo companyEveMonthIndexInfo = monthMap.get(month);
                if (companyEveMonthIndexInfo == null){
                    companyEveMonthIndexInfo = new CompanyEveMonthIndexInfo();
                }
                companyEveMonthIndexInfo.setMonth(month);
                QueryWrapper<PullHookMonthEvaluate> companyEveMonthEvaluate = new QueryWrapper<PullHookMonthEvaluate>();
                companyEveMonthEvaluate.eq("company_id", esCompanyLifeIndex.getId());
                companyEveMonthEvaluate.eq("year", month > currentMonth ? oldYear : year);
                companyEveMonthEvaluate.eq("month", month);
                PullHookMonthEvaluate monthEvaluate = pullHookMonthEvaluateMapper.selectOne(companyEveMonthEvaluate);
                if (monthEvaluate != null) {
                    companyEveMonthIndexInfo.setEveMonthReputationScore(Double.valueOf(monthEvaluate.getInterviewEvaluateScore()) * 20);
                } else {
                    companyEveMonthIndexInfo.setEveMonthReputationScore(Double.valueOf(0));
                }
                if(companyEveMonthIndexInfo.getEveMonthReputationScore() != 0){
                    eveMonthReputationScore = companyEveMonthIndexInfo.getEveMonthReputationScore();
                }
                if(companyEveMonthIndexInfo.getEveMonthReputationScore() == 0 && eveMonthReputationScore != 0){
                    companyEveMonthIndexInfo.setEveMonthReputationScore(eveMonthReputationScore);
                }
                if(month == latestMonth && eveMonthReputationScore != 0){
                    esCompanyLifeIndex.setCompanyReputationScore(eveMonthReputationScore);
                }
                resultList.add(companyEveMonthIndexInfo);
            }
            esCompanyLifeIndex.setCompanyEveMonthIndexInfo(resultList);
        }catch (Exception e){
            logger.error("计算企业口碑异常，企业id:{}", esCompanyLifeIndex.getId(), e);
        }

    }

    /**
     * 计算企业负面评价占比
     * @param esAppLifeIndexList
     * @return
     */
    public void calculateCompanyNegativeEvaluationRatio(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList) {
        //循环应用
        for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
            if (null != esAppLifeIndex.getAppEveMonthIndexInfo()  && esAppLifeIndex.getAppEveMonthIndexInfo().size() > 0){
                //按照月份排序（支持跨年），找到负面评价占比不为空的数据
                AppEveMonthIndexInfo appEveMonthIndexInfo =
                        getFirstNotNullByMonthOrder(
                                esAppLifeIndex.getAppEveMonthIndexInfo(),
                                AppEveMonthIndexInfo::getEveMonthNegativeEvaluationRatio);
                if (null != appEveMonthIndexInfo){
                    //赋值
                    esCompanyLifeIndex.setNegativeEvaluationRatio(appEveMonthIndexInfo.getEveMonthNegativeEvaluationRatio());
                    //存入此指数计算时用到的代表性应用
                    List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                            commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO.getValue());
                    esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    return;
                }
            }
        }
    }

    /**
     * 计算企业用户口碑
     * @param esAppLifeIndexList
     * @param esCompanyLifeIndex
     */
    private void calculateCompanyUserGoodFeeling(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList) {
        for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
            if (null != esAppLifeIndex.getAppEveMonthIndexInfo()  && esAppLifeIndex.getAppEveMonthIndexInfo().size() > 0){
                //按照月份排序（支持跨年），找到用户口碑不为空的数据
                AppEveMonthIndexInfo appEveMonthIndexInfo =
                        getFirstNotNullByMonthOrder(
                                esAppLifeIndex.getAppEveMonthIndexInfo(),
                                AppEveMonthIndexInfo::getEveMonthUserEvaluateScore);
                if (null != appEveMonthIndexInfo){
                    //赋值
                    esCompanyLifeIndex.setCompanyUserEvaluateScore(appEveMonthIndexInfo.getEveMonthUserEvaluateScore());
                    //存入此指数计算时用到的代表性应用
                    List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                            commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.USER_FEELING.getValue());
                    esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    return;
                }
            }
        }
    }

    private void calculateIncrementIndex1(EsAppLifeIndex esAppLifeIndex,int currentMonth,int year){
        //获取6个月APP指标集合
        List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
        for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
            //计算app每月负面评价占比
            calculateEveMonthNegativeEvaluationRatio(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
            //计算app每月用户口碑
            calculateEveMonthUserEvaluateScore(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
        }
        //负面评价占比数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO);
        //用户口碑数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.USER_FEELING);
        Set<String> companyIds = new HashSet<>();
        List<CompanyEntity> companyEntityList = esAppLifeIndex.getBussinessSubjectId();
        for (CompanyEntity companyEntity : companyEntityList) {
            companyIds.add(companyEntity.getId());
        }
        List<CompanyEntity> companyEntityList1 = esAppLifeIndex.getDevelopSubjectId();
        for (CompanyEntity companyEntity : companyEntityList1) {
            companyIds.add(companyEntity.getId());
        }
        for (String companyId : companyIds) {
            try {
                EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
                if (esCompanyLifeIndex == null) {
                    continue;
                }
                //判断此企业的代表性应用是否是当前应用
                List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
                List<EsAppLifeIndex> appList = Collections.singletonList(esAppLifeIndex);

                boolean needUpdate = false;
                //如果此企业的代表性应用为空，则代表此企业未经过计算，需要进行计算
                if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
                    //计算企业负面评价占比
                    calculateCompanyNegativeEvaluationRatio(esCompanyLifeIndex,appList);
                    //计算企业用户口碑
                    calculateCompanyUserGoodFeeling(esCompanyLifeIndex,appList);
                    needUpdate = true;
                }else {
                    //转map
                    Map<String, CompanyIndexRepresentativeApp> repMap =
                            companyIndexRepresentativeAppList.stream().collect(Collectors.toMap(
                                    CompanyIndexRepresentativeApp::getIndexType, e -> e,
                                    (a, b) -> a));

                    CompanyIndexRepresentativeApp negApp = repMap.get(CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO.getValue());
                    if (negApp == null || isSameApp(negApp, esAppLifeIndex)) {
                        //如果企业代表性应用为空，或者代表性应用是本次计算的应用，则计算企业负面评价占比
                        calculateCompanyNegativeEvaluationRatio(esCompanyLifeIndex,appList);
                        needUpdate = true;
                    }

                    CompanyIndexRepresentativeApp expApp = repMap.get(CompanyIndexTypeEnum.USER_FEELING.getValue());
                    if (expApp == null || isSameApp(expApp, esAppLifeIndex)) {
                        //如果企业代表性应用为空，或者代表性应用是本次计算的应用，则计算企业用户口碑
                        calculateCompanyUserGoodFeeling(esCompanyLifeIndex, appList);
                        needUpdate = true;
                    }
                }
                //统一调用es更新
                if (needUpdate) {
                    esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                }
            }catch (Exception e){
                logger.error("爬虫增量任务-负面评价占比 OR 用户口碑异常,companyId={}, appId={}",companyId,esAppLifeIndex.getId(),e);
            }
        }

    }

    private void calculateIncrementIndex2(EsAppLifeIndex esAppLifeIndex,int currentMonth,int year){
        List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
        for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
            //计算app数字资产影响力
            calculateEveMonthBrandExposure(esAppLifeIndex.getId(), appEveMonthIndexInfo.getMonth(), currentMonth, year, appEveMonthIndexInfo);
        }
        //数字资产影响力数据填充
        commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.BRAND_EXPOSURE);
        Set<String> companyIds = new HashSet<>();
        List<CompanyEntity> companyEntityList = esAppLifeIndex.getBussinessSubjectId();
        for (CompanyEntity companyEntity : companyEntityList) {
            companyIds.add(companyEntity.getId());
        }
        List<CompanyEntity> companyEntityList1 = esAppLifeIndex.getDevelopSubjectId();
        for (CompanyEntity companyEntity : companyEntityList1) {
            companyIds.add(companyEntity.getId());
        }
        for (String companyId : companyIds) {
            try {
                EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
                if (esCompanyLifeIndex != null){
                    //判断此企业的代表性应用是否是当前应用
                    List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
                    List<EsAppLifeIndex> esAppLifeIndexList = new ArrayList<>();
                    esAppLifeIndexList.add(esAppLifeIndex);
                    //如果此企业的代表性应用为空，则代表此企业未经过计算，需要进行计算
                    if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
                        ;                        //计算企业数字资产影响力
                        calculateBrandExposureCount(esCompanyLifeIndex,esAppLifeIndexList);
                        esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                    }else {
                        //如果数字资产影响力的代表性应用为空或者为当前应用，企业指数重新计算
                        CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.BRAND_EXPOSURE.getValue().equals(e.getIndexType()))
                                .findFirst().orElse(null);
                        if (null == companyIndexRepresentativeApp || companyIndexRepresentativeApp.getAppId().equals(esAppLifeIndex.getId())){
                            //计算企业数字资产影响力
                            calculateBrandExposureCount(esCompanyLifeIndex,esAppLifeIndexList);
                            esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                        }
                    }
                }
            }catch (Exception e){
                logger.error("爬虫增量任务-数字资产影响力异常,companyId={}, appId={}",companyId,esAppLifeIndex.getId(),e);
            }
        }
    }


    /**
     * 应用爬虫增量任务
     */
    public void runAppIncrementReptileOfflineTaskTest(String dateStr) {
        while (true) {
            // 每次取100条
            List<String> appTasks = redisTemplate.opsForSet()
                    .pop(RedisStrConstant.STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK + ":" + dateStr, 100L);

            if (appTasks == null || appTasks.isEmpty()) {
                break;
            }
            // 本批任务计数器
            CountDownLatch latch = new CountDownLatch(appTasks.size());

            for (String appInfo : appTasks) {
                executorService.submit(() -> {
                    try {
                        String[] parts = appInfo.split("\\|");
                        String appId = parts[0];
                        String type = parts[1];

                        LocalDate today = LocalDate.now();
                        int currentMonth = today.getMonth().getValue();
                        int year = today.getYear();
                        int lastMonth = currentMonth > 1 ? currentMonth - 1 : 12;
                        int oldYear = currentMonth > 1 ? year : year - 1;

                        EsAppLifeIndex esAppLifeIndex = commonQueryService.findAppchaAppById(appId);
                        if (esAppLifeIndex != null) {
                            if ("1".equals(type)) {
                                calculateIncrementIndex1(esAppLifeIndex, currentMonth, year);
                            } else if ("2".equals(type)) {
                                QueryWrapper<AppMonthSearchIndex> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("armp_app_id", esAppLifeIndex.getId());
                                queryWrapper.eq("year", oldYear);
                                queryWrapper.eq("month", lastMonth);
                                queryWrapper.eq("platform_type", 2);
                                List<AppMonthSearchIndex> appMonthSearchIndexList = appMonthSearchIndexMapper.selectList(queryWrapper);
                                if (!CollectionUtils.isEmpty(appMonthSearchIndexList)) {
                                    esAppLifeIndex.setAppSearchIndex(appMonthSearchIndexList.stream().mapToLong(AppMonthSearchIndex::getValue).sum());
                                } else {
                                    QueryWrapper<AppMonthSearchIndex> queryWrapper3 = new QueryWrapper<AppMonthSearchIndex>();
                                    queryWrapper3.eq("armp_app_id", esAppLifeIndex.getId());
                                    queryWrapper3.eq("platform_type", 2);
                                    queryWrapper3.orderByDesc("year").orderByDesc("month");
                                    queryWrapper3.last("limit 1");
                                    //应用完全没有搜索指数,则上月搜索指数标准得分=0
                                    AppMonthSearchIndex monthSearchIndex = appMonthSearchIndexMapper.selectOne(queryWrapper3);
                                    if(monthSearchIndex != null){
                                        esAppLifeIndex.setAppSearchIndex(monthSearchIndex.getValue());
                                    }else {
                                        esAppLifeIndex.setAppSearchIndex(0L);
                                    }
                                }
                                calculateIncrementIndex2(esAppLifeIndex, currentMonth, year);
                            }
                            esWriter.modify(esAppLifeIndex, EsInfoConstant.FILED_APP_LIFE_INDEX);
                        }
                    } catch (Exception e) {
                        logger.error("应用爬虫增量任务异常：", e);
                    }finally {
                        latch.countDown();  //任务完成后计数减一
                    }
                });
            }
            try {
                //等待当前批次所有任务执行完再拉下一批，最多等30分钟
                latch.await(30, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("等待任务完成时被中断", e);
            }
        }
    }

    /**
     * 企业爬虫增量任务
     */
    public void runCompanyIncrementReptileOfflineTaskTest(String dateStr) {
        while (true) {
            //每次取100条
            List<String> companyTasks = redisTemplate.opsForSet().pop(RedisStrConstant.STR_APPCHA_COMPANY_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, 100L);
            if (companyTasks == null || companyTasks.isEmpty()) {
                break;
            }
            // 本批任务计数器
            CountDownLatch latch = new CountDownLatch(companyTasks.size());
            for (String companyInfo : companyTasks) {
                executorService.submit(() -> {
                    try {
                        String[] parts = companyInfo.split("\\|");
                        String companyId = parts[0];
                        String type = parts[1];
                        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
                        if (esCompanyLifeIndex != null){
                            LocalDate today = LocalDate.now();
                            int currentMonth = today.getMonth().getValue();
                            int year = today.getYear();
                            int latestMonth = currentMonth > 1 ? currentMonth - 1 : 12;
                            int oldYear = year - 1;
                            /*if ("3".equals(type)){
                                calculateCompanyReputationScore(esCompanyLifeIndex,year,oldYear,currentMonth,latestMonth);
                            }else*/ if ("4".equals(type)){
                                calculateCompanyExposureCount(esCompanyLifeIndex,year,oldYear,currentMonth);
                            }
                            esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                        }
                    } catch (Exception e) {
                        logger.error("企业爬虫增量任务异常：",e);
                    }finally {
                        latch.countDown();  //任务完成后计数减一
                    }
                });
            }
            try {
                //等待当前批次所有任务执行完再拉下一批，最多等30分钟
                latch.await(30, TimeUnit.MINUTES);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.error("等待任务完成时被中断", e);
            }
        }
    }

    public AppEveMonthIndexInfo getFirstNotNullByMonthOrder(List<AppEveMonthIndexInfo> list, java.util.function.Function<AppEveMonthIndexInfo, Object> fieldGetter) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        return list.stream()
                .filter(Objects::nonNull)
                .filter(e -> e.getMonth() != null)
                .filter(e -> fieldGetter.apply(e) != null)
                .min(Comparator.comparingInt(
                        e -> monthDistance(currentMonth, e.getMonth())
                ))
                .orElse(null);
    }

    private int monthDistance(int currentMonth, int targetMonth) {
        return (currentMonth - targetMonth + 12) % 12;
    }

    private boolean isSameApp(CompanyIndexRepresentativeApp app, EsAppLifeIndex current) {
        return app != null
                && app.getAppId() != null
                && app.getAppId().equals(current.getId());
    }

}
