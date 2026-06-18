package cn.ijiami.job.service.offline;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.framework.common.enums.YesNoEnum;
import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.constant.StrConstant;
import cn.ijiami.job.entity.doris.*;
import cn.ijiami.job.entity.es.*;
import cn.ijiami.job.entity.statistics.*;
import cn.ijiami.job.mapper.*;
import cn.ijiami.job.mapper.armp.category.CategoryMapper;
import cn.ijiami.job.reflect.GlobalChannelCacheData;
import cn.ijiami.job.util.CalculateUtils;
import cn.ijiami.job.util.DateTimeUtils;
import cn.ijiami.job.writer.DorisJdbcWriter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * @author syf
 * @date 2025-8-26 17:47
 *
 * 依赖大数据基础数据计算指数实现类
 */

@Service
public class RelyOnBasicDataIndexCalculationService  {

    private static final Logger logger = LoggerFactory.getLogger(CompanyOfflineService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private DrciService drciService;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private CompanyDownloadMonthDetailMapper companyDownloadMonthDetailMapper;

    @Autowired
    private CompanyMonthSearchIndexMapper companyMonthSearchIndexMapper;

    @Autowired
    private CompanyIndustryMonthAssetsMapper companyIndustryMonthAssetsMapper;

    @Autowired
    private AppMonthMarketShareMapper appMonthMarketShareMapper;

    @Autowired
    private AppMonthUserAddSpeedMapper appMonthUserAddSpeedMapper;

    @Autowired
    private CompanyRepresentativeAppMapper companyRepresentativeAppMapper;

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final List<String> channelList = Arrays.asList("36", "63", "4", "647", "65", "60", "26", "1", "14", "355", "3");

    private static final String ANDROID = "1";

    private static final String IOS = "2";

    /**
     * 应用基于大数据基础数据计算APP指数
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     * @throws Exception
     */
    public void appRelyOnBasicDataIndexCalculationStart(EsAppInfo esAppInfo,EsAppLifeIndex esAppLifeIndex) throws Exception {
        //生命力指数计算
        searchAppLifetimeIndex(esAppInfo, esAppLifeIndex);
        //安全风险指数计算
        drciService.calculateAppDrci(esAppLifeIndex);
        //渠道覆盖率计算
        searchAppChannelCoverRatio(esAppInfo, esAppLifeIndex);
        //赋值6个月AppEveMonthIndexInfo集合
        searchAppEveMonthIndexInfo(esAppLifeIndex);
        //竞争力指数计算
        searchDigitalCompetitiveness(esAppInfo,esAppLifeIndex);
    }

    /**
     * 企业基于大数据基础数据计算指数
     * @param companyId
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
     * @return
     * @throws Exception
     */
    public void companyRelyOnBasicDataIndexCalculationStart(String companyId, EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList,List<EsAppInfo> esAppInfoList) {
        //=========================================企业APP寿命开始=========================================
        logger.info("基于大数据基础数据企业下app寿命开始，企业id:{}", companyId);
        searchAppLifetimeIndexByCompany(esCompanyLifeIndex, esAppLifeIndexList,esAppInfoList);
        //=========================================企业安全风险开始=========================================
        logger.info("基于大数据基础数据企业下app安全风险开始，企业id:{}", companyId);
        // 计算企业的DRCI字段
        drciService.calculateCompanyDrci(esCompanyLifeIndex, esAppLifeIndexList, esAppInfoList);
        //=========================================企业数字扩张能力开始=========================================
        logger.info("基于大数据基础数据企业下app数字扩张能力开始，企业id:{}", companyId);
        searchAppCoverIndexByCompany(esCompanyLifeIndex, esAppLifeIndexList);
        //=========================================企业数字竞争力指数开始======================================
        logger.info("基于大数据基础数据企业下app数字竞争力指数开始，企业id:{}", companyId);
        searchDigitalCompetitivenessByCompany(esCompanyLifeIndex, esAppLifeIndexList);
    }



    public void searchAppLifetimeIndex(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        //数字资产寿命
        String appType = esAppInfo.getAppType();
        if (ANDROID.equals(appType)) {
            selectAndroidAppLife(esAppInfo, esAppLifeIndex);
        } else if (IOS.equals(appType)) {
            selectIosAppLife(esAppInfo, esAppLifeIndex);
        }
        //数字资产更新间隔
        selectAppUpdateInterval(esAppInfo, esAppLifeIndex);
        //数字资产生态依赖度
        commonQueryService.selectDetectionImplantSdk(esAppInfo, esAppLifeIndex);
        //数字资产半年更新频率
        commonQueryService.selectHalfYearUpdateFrequency(esAppInfo, esAppLifeIndex);
        //数字资产存活率
        int yes = 1;
        Integer isOffShelf = esAppInfo.getIsOffShelf();
        if (isOffShelf != null && yes != isOffShelf) {
            esAppLifeIndex.setNumberAssetsSurvivalRate(1.0);
        } else {
            esAppLifeIndex.setNumberAssetsSurvivalRate((double) 0);
        }
    }

    /**
     * 查询app渠道覆盖率
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     */
    public void searchAppChannelCoverRatio(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        String appType = esAppInfo.getAppType();
        // 改造- 因为产品沟通,当应用下架,或者下架标识为空的时候,不影响渠道覆盖率计算
        if (ANDROID.equals(appType)) {
            List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
            if (!CollectionUtils.isEmpty(appChannelEntityList)) {
                List<AppChannelEntity> authChannelList = appChannelEntityList.stream().filter(appChannelEntity -> channelList.contains(appChannelEntity.getChannelId())).collect(Collectors.toList());
                int size = authChannelList == null ? 0 : authChannelList.size();
                BigDecimal authChannelResult = new BigDecimal(size).divide(new BigDecimal(11), 4, RoundingMode.HALF_UP);
                double authChannelRatio = authChannelResult.doubleValue();
                int otherChannelSize = appChannelEntityList.size() - size;
                BigDecimal otherChannelResult = new BigDecimal(otherChannelSize).divide(new BigDecimal(GlobalChannelCacheData.allChannelCount - 11), 4, RoundingMode.HALF_UP);
                double otherChannelRatio = otherChannelResult.doubleValue();
                esAppLifeIndex.setChannelCoverRatio(authChannelRatio * 0.5 + otherChannelRatio * 0.5);
                esAppLifeIndex.setCoverChannel(appChannelEntityList.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList()));
                //应用疑系标签
                esAppLifeIndex.setSuspectedToBe(CalculateUtils.containsAny(esAppLifeIndex.getCoverChannel(),channelList));
            } else {
                esAppLifeIndex.setChannelCoverRatio((double) 0);
                esAppLifeIndex.setSuspectedToBe(true);
            }
        } else if (IOS.equals(appType)){
            esAppLifeIndex.setChannelCoverRatio(1.0);
            List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
            if (!CollectionUtils.isEmpty(appChannelEntityList)) {
                List<String> channelIdList = appChannelEntityList.stream()
                        .map(AppChannelEntity::getChannelId)
                        .collect(Collectors.toList());
                //应用疑系标签
                esAppLifeIndex.setSuspectedToBe(CalculateUtils.containsAny(channelIdList, Collections.singletonList("422")));
            }else {
                esAppLifeIndex.setSuspectedToBe(true);
            }
        }else {
            esAppLifeIndex.setChannelCoverRatio(1.0);
        }
    }

    /**
     * 获取app的android寿命
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     * @return
     */
    private void selectAndroidAppLife(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        LocalDate startDate = commonQueryService.selectAppPublishTime(esAppInfo, true);
        if (ObjectUtils.isEmpty(startDate)) {
            return;
        }
        Integer isOffShelf = esAppInfo.getIsOffShelf();
        esAppLifeIndex.setAppType("1");
        int yes = 1;
        //在架
        Long daysDiff = 0L;
        if (isOffShelf != null && yes != isOffShelf) {
            // 获取当前日期（系统默认时区）
            LocalDate currentDate = LocalDate.now();
            daysDiff = DateTimeUtils.monthDifference(startDate, currentDate);
        } else {
            List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
            AppChannelEntity appChannelEntity = commonQueryService.downLoadMaxChannel(appChannelEntityList);
            if (appChannelEntity == null) {
                //取所有渠道中发布时间最晚的
                LocalDate endDate = commonQueryService.selectAppPublishTime(esAppInfo, false);
                if (endDate != null) {
                    daysDiff = DateTimeUtils.monthDifference(startDate, endDate);
                }
            } else {
                //取该渠道的最早发版时间
                LocalDate startDate1 = commonQueryService.selectAppChannelPublishTime(esAppInfo, appChannelEntity.getChannelId(), true);
                if (startDate1 != null) {
                    //取该渠道的最晚发版时间
                    LocalDate channelEndDate = commonQueryService.selectAppChannelPublishTime(esAppInfo, appChannelEntity.getChannelId(), false);
                    daysDiff = DateTimeUtils.monthDifference(startDate1, channelEndDate);
                } else {
                    //取所有渠道中发布时间最晚的
                    LocalDate endDate = commonQueryService.selectAppPublishTime(esAppInfo, false);
                    if (endDate != null) {
                        daysDiff = DateTimeUtils.monthDifference(startDate, endDate);
                    }
                }
            }
        }
        esAppLifeIndex.setNumberAssetsLifetime(Integer.parseInt(String.valueOf(daysDiff)));
    }

    /**
     * 查询app的ios寿命
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     * @return
     */
    private Long selectIosAppLife(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        LocalDate startDate = commonQueryService.selectAppPublishTime(esAppInfo, true);
        if (StringUtils.isEmpty(startDate)) {
            //取所有渠道发布时间最早的
            esAppLifeIndex.setNumberAssetsLifetime(0);
            return 0L;
        }
        int yes = 1;
        Integer isOffShelf = esAppInfo.getIsOffShelf();
        Long daysDiff = 0L;
        //在架
        if (isOffShelf != null && yes != isOffShelf) {
            // 获取当前日期（系统默认时区）
            LocalDate currentDate = LocalDate.now();
            daysDiff = DateTimeUtils.monthDifference(startDate, currentDate);
        } else {
            //取所有渠道中发布时间最晚的
            LocalDate endDate = commonQueryService.selectAppPublishTime(esAppInfo, false);
            if (endDate != null) {
                daysDiff = DateTimeUtils.monthDifference(startDate, endDate);
            }
        }
        esAppLifeIndex.setNumberAssetsLifetime(Integer.parseInt(String.valueOf(daysDiff)));
        return daysDiff;
    }

    /**
     * 查询数字资产更新间隔
     *
     * @param esAppInfo
     * @return
     */
    private void selectAppUpdateInterval(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        Double eveUpdateInterval = 0.0;
        esAppLifeIndex.setNumberAssetsUpdateInterval(eveUpdateInterval);
        //发版次数
        Integer versionCount = esAppInfo.getVersionCount();
        if (null == versionCount || versionCount == 0) {
            return;
        }
        // 在架app, 单一app更新间隔= = （当前日期-最早发布日期）/Android发版次数；下架app，单一app更新间隔=（最后一次发版日期-发布日期）/Android发版次数
        //查询发布日期
        LocalDate startDate = commonQueryService.selectAppPublishTime(esAppInfo, true);
        LocalDate endDate = null;
        if (null == startDate) {
            //取入库时间最早
            startDate = commonQueryService.selectAppCreateTime(esAppInfo, SortOrder.ASC);
        }
        if (null == startDate) {
            return;
        }
        //下架
        if (null != esAppInfo.getIsOffShelf() && YesNoEnum.YES.getValue() == esAppInfo.getIsOffShelf()) {
            //取所有渠道中发布时间最晚的
            endDate = commonQueryService.selectAppPublishTime(esAppInfo, false);
            if (null == endDate) {
                endDate = commonQueryService.selectAppCreateTime(esAppInfo, SortOrder.DESC);
            }
        } else {
            //在架
            // 获取当前日期（系统默认时区）
            endDate = LocalDate.now();
        }
        if (null == endDate) {
            return;
        }
        Long dateCount = DateTimeUtils.daysDifference(startDate, endDate);
        logger.info("{}:更新频率发布时间最早" + startDate + "---" + "更新频率发布时间最晚" + endDate, esAppInfo.getName());
        BigDecimal result = new BigDecimal(dateCount).divide(new BigDecimal(versionCount), 2, RoundingMode.HALF_UP);
        eveUpdateInterval = result.doubleValue();

        esAppLifeIndex.setNumberAssetsUpdateInterval(eveUpdateInterval);
    }

    /**
     * 赋值6个月AppEveMonthIndexInfo集合，方便后续使用
     */
    public void searchAppEveMonthIndexInfo(EsAppLifeIndex esAppLifeIndex) {
        List<AppEveMonthIndexInfo> originList = esAppLifeIndex.getAppEveMonthIndexInfo() != null
                        ? esAppLifeIndex.getAppEveMonthIndexInfo() : new ArrayList<>();

        // 获取当前月之前的 6 个月
        List<Integer> monthList = DateTimeUtils.getCurrentMonthList();
        // 原数据转 Map（只读）
        Map<Integer, AppEveMonthIndexInfo> monthMap = originList.stream()
                .collect(Collectors.toMap(
                        AppEveMonthIndexInfo::getMonth,
                        Function.identity(),
                        (a, b) -> a));
        // 最终结果集合（全新）
        List<AppEveMonthIndexInfo> resultList = new ArrayList<>(6);
        for (Integer month : monthList) {
            AppEveMonthIndexInfo info = monthMap.get(month);
            if (info != null) {
                resultList.add(info);
            } else {
                AppEveMonthIndexInfo newInfo = new AppEveMonthIndexInfo();
                newInfo.setMonth(month);
                resultList.add(newInfo);
            }
        }
        //赋值
        esAppLifeIndex.setAppEveMonthIndexInfo(resultList);
    }


    /**
     * 计算应用竞争力指数并写入doris
     *
     * @param esAppInfo
     */
    private void searchDigitalCompetitiveness(EsAppInfo esAppInfo,EsAppLifeIndex esAppLifeIndex) {
        try {
            String industryId = null;
            if (esAppLifeIndex.getEconomyIndustryInfo() != null){
                industryId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
            }
            int[] dateArray = CalculateUtils.getLastYearLastMonth();
            int lastYear = dateArray[0];
            int lastMonth = dateArray[1];
            List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
            for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
                //如果是最后一个月  计算用户增长速度以及市场份额
                if (appEveMonthIndexInfo.getMonth().equals(lastMonth)){
                    //获取上上月的年月
                    YearMonth last = YearMonth.now().minusMonths(2);
                    //查询上上月应用下载量
                    QueryWrapper<AppDownloadMonthDetail> downloadQueryWrapper = new QueryWrapper<>();
                    downloadQueryWrapper.eq("id", esAppInfo.getId());
                    downloadQueryWrapper.eq("year", last.getYear());
                    downloadQueryWrapper.eq("month", last.getMonthValue());
                    AppDownloadMonthDetail appDownloadMonthDetail = appDownloadMonthDetailMapper.selectOne(downloadQueryWrapper);
                    if (null != appDownloadMonthDetail && appDownloadMonthDetail.getTotalDownloadCount() != 0L &&
                            null != esAppInfo.getAllChannelDownTotal() && esAppInfo.getAllChannelDownTotal() != 0L) {
                        //新增应用上月增长下载量
                        esAppLifeIndex.setIncreaseDownloadCount(esAppInfo.getAllChannelDownTotal() - appDownloadMonthDetail.getTotalDownloadCount());
                        //满足计算条件，开始计算app用户增长速度 （(上月下载量 - 上上月下载量) / 上上月下载量）*100%
                        BigDecimal currentVal = BigDecimal.valueOf(esAppInfo.getAllChannelDownTotal());
                        BigDecimal previousVal = BigDecimal.valueOf(appDownloadMonthDetail.getTotalDownloadCount());
                        BigDecimal eveMonthUserAddSpeed = currentVal.subtract(previousVal) // 差值
                                .divide(previousVal, 6, RoundingMode.HALF_UP) // 除法，保留 6 位防止误差
                                .multiply(BigDecimal.valueOf(100))            // 转换成百分比
                                .setScale(6, RoundingMode.HALF_UP);
                        //写入用户增长速度月份汇总表
                        addAppMonthUserAddSpeed(esAppInfo.getId(), industryId, lastMonth, lastYear,eveMonthUserAddSpeed);
                        appEveMonthIndexInfo.setEveMonthUserAddSpeed(eveMonthUserAddSpeed.doubleValue());
                    }
                    //如果上月下载量为0，则直接赋值为0
                    if (esAppInfo.getAllChannelDownTotal() != null && esAppInfo.getAllChannelDownTotal() != 0L && industryId != null) {
                        //根据行业查询应用行业总下载量
                        Long downTotal = commonQueryService.getSumIndustryIdAllChannelDownTotal(industryId);
                        if (null != downTotal && downTotal != 0L){
                            //（应用下载量/行业总下载量）*100%  保留4位小数
                            BigDecimal numerator = BigDecimal.valueOf(esAppInfo.getAllChannelDownTotal());
                            BigDecimal denominator = new BigDecimal(downTotal);
                            BigDecimal marketShare = numerator.divide(denominator, 20, RoundingMode.HALF_UP)
                                    .multiply(BigDecimal.valueOf(100))
                                    .setScale(4, RoundingMode.HALF_UP);
                            //写入应用市场份额月份汇总表
                            addAppMarketShare(esAppInfo.getId(),industryId, lastMonth, lastYear, marketShare);
                            appEveMonthIndexInfo.setEveMonthMarketShare(marketShare.doubleValue());
                        }
                    }
                }
            }
            //查询其余5个月doris数据写入app每月指标信息
            // 上上月往前 5 个月
            List<Integer> yearMonthList =  DateTimeUtils.getLastNMonths(-2, 5);
            //查询月用户增长速度表
            QueryWrapper<AppMonthUserAddSpeed> appMonthUserAddSpeedQueryWrapper = new QueryWrapper<>();
            appMonthUserAddSpeedQueryWrapper.eq("id", esAppInfo.getId());
            appMonthUserAddSpeedQueryWrapper.inSql("year * 100 + month",
                    yearMonthList.stream().map(String::valueOf).collect(Collectors.joining(",", "", "")));
            List<AppMonthUserAddSpeed> appMonthUserAddSpeedList = appMonthUserAddSpeedMapper.selectList(appMonthUserAddSpeedQueryWrapper);
            //转map
            Map<Integer, AppMonthUserAddSpeed> userAddSpeedMap = new HashMap<>();
            if (appMonthUserAddSpeedList != null && !appMonthUserAddSpeedList.isEmpty()) {
                userAddSpeedMap = appMonthUserAddSpeedList.stream()
                        .collect(Collectors.toMap(
                                AppMonthUserAddSpeed::getMonth,
                                Function.identity(),
                                (existing, replacement) -> {
                                    // 相同 month 时，随机取一条
                                    return Math.random() < 0.5 ? existing : replacement;
                                }
                        ));
            }
            //查询月应用市场份额表
            QueryWrapper<AppMonthMarketShare> appMonthMarketShareQueryWrapper = new QueryWrapper<>();
            appMonthMarketShareQueryWrapper.eq("id", esAppInfo.getId());
            appMonthMarketShareQueryWrapper.inSql("year * 100 + month",
                    yearMonthList.stream().map(String::valueOf).collect(Collectors.joining(",", "", "")));
            List<AppMonthMarketShare> appMonthMarketShareList = appMonthMarketShareMapper.selectList(appMonthMarketShareQueryWrapper);
            //转map
            Map<Integer, AppMonthMarketShare> marketShareMap = new HashMap<>();
            if (appMonthMarketShareList != null && !appMonthMarketShareList.isEmpty()) {
                marketShareMap = appMonthMarketShareList.stream()
                        .collect(Collectors.toMap(
                                AppMonthMarketShare::getMonth,
                                Function.identity(),
                                (existing, replacement) -> {
                                    // 相同 month 时，随机取一条
                                    return Math.random() < 0.5 ? existing : replacement;
                                }
                        ));
            }
            for (AppEveMonthIndexInfo info : appEveMonthIndexInfoList) {
                Integer month = info.getMonth();
                // 写入用户新增速度（如果存在）
                AppMonthUserAddSpeed userSpeed = userAddSpeedMap.get(month);
                if (userSpeed != null) {
                    info.setEveMonthUserAddSpeed(userSpeed.getUserAddSpeed().doubleValue());
                }
                // 写入市场份额（如果存在）
                AppMonthMarketShare marketShare = marketShareMap.get(month);
                if (marketShare != null) {
                    info.setEveMonthMarketShare(marketShare.getMarketShare().doubleValue());
                }
            }
            //用户增长速度数据填充
            commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.COMPANY_USER_ADD_SPEED);
            //市场份额数据填充
            commonQueryService.dataFilling(appEveMonthIndexInfoList,CompanyIndexTypeEnum.COMPANY_MARKET_SHARE);
            //写入应用下载量月份汇总表
            if (null != esAppInfo.getAllChannelDownTotal() && industryId != null) {
                addAppDownloadMonthDetail(esAppInfo.getId(), industryId, lastMonth, lastYear, esAppInfo.getAllChannelDownTotal());
            }
        }catch (Exception e) {
            logger.error("应用市场份额or用户增长速度指数计算失败, appId={}", esAppInfo.getId(), e);
        }
    }

    /**
     * 查询企业生命力指数
     *
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
     */
    public void searchAppLifetimeIndexByCompany(EsCompanyLifeIndex esCompanyLifeIndex, List<EsAppLifeIndex> esAppLifeIndexList,List<EsAppInfo> esAppInfoList) {
        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();
        int year = localDate.getYear();
        if (!CollectionUtils.isEmpty(esAppLifeIndexList)) {
            Map<String, List<EsAppLifeIndex>> groupingByMap = esAppLifeIndexList.stream().collect(Collectors.groupingBy(EsAppLifeIndex::getAppType));
            List<AppMonthLifetime> appMonthLifetimeList = new ArrayList<>();
            for (Map.Entry<String, List<EsAppLifeIndex>> entry : groupingByMap.entrySet()) {
                String appType = entry.getKey();
                List<EsAppLifeIndex> esAppLifeIndexListByType = entry.getValue();
                for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexListByType) {
                    if (null != esAppLifeIndex.getEconomyIndustryInfo()){
                        AppMonthLifetime appMonthLifetime = new AppMonthLifetime();
                        appMonthLifetime.setId(esAppLifeIndex.getId());
                        appMonthLifetime.setAppType(appType);
                        appMonthLifetime.setIndustryId(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                        appMonthLifetime.setNumberAssetsLifetime(esAppLifeIndex.getNumberAssetsLifetime());
                        appMonthLifetime.setMonth(month > 1 ? month - 1 : 12);
                        appMonthLifetime.setYear(month > 1 ? year : year - 1);
                        appMonthLifetimeList.add(appMonthLifetime);
                    }
                }
            }

            //计算企业半年更新频数
            calculateNumberAssetsHalfYearUpdateFrequency(esCompanyLifeIndex,esAppLifeIndexList,esAppInfoList);
            //计算企业更新间隔
            calculateCompanyNumberAssetsUpdateInterval(esCompanyLifeIndex,localDate,esAppInfoList);
            //计算数字资产存活率
            calculateNumberAssetsSurvivalRate(esCompanyLifeIndex);
            //计算企业寿命
            calculateCompanyNumberAssetsLifetime(esCompanyLifeIndex,esAppInfoList);
            //企业生态依赖度
            companyNumberAssetsImplantSdkApi(esCompanyLifeIndex,esAppInfoList);
            if (appMonthLifetimeList.size() > 0){
                dorisJdbcWriter.batchInsert(appMonthLifetimeList);
                appMonthLifetimeList.clear();
            }
        }
    }

    /**
     * 查询企业数字扩张力
     */
    public void searchAppCoverIndexByCompany(EsCompanyLifeIndex esCompanyLifeIndex, List<EsAppLifeIndex> esAppLifeIndexList) {
        if (CollectionUtils.isEmpty(esAppLifeIndexList)) {
            esCompanyLifeIndex.setPlatformPenetrateRatio((double) 0);
            esCompanyLifeIndex.setChannelCoverRatio((double) 0);
            esCompanyLifeIndex.setIndustryMultiple((double) 0);
            esCompanyLifeIndex.setNumberAssetsMatrixSize(0);
        } else {
            Map<String, List<EsAppLifeIndex>> groupingByMap = esAppLifeIndexList.stream().collect(Collectors.groupingBy(EsAppLifeIndex::getAppType));
            //根据企业ID获取应用类型统计
            int platformCount = commonQueryService.getAppTypeCount(esCompanyLifeIndex.getId());
            BigDecimal result = new BigDecimal(platformCount).divide(new BigDecimal(4), 4, RoundingMode.HALF_UP);
            esCompanyLifeIndex.setPlatformPenetrateRatio(result.doubleValue());
            List<EsAppLifeIndex> androidEsAppLife = groupingByMap.get(ANDROID);
            Double androidChannelCoverRatio = Double.valueOf(0);
            Double iosChannelCoverRatio = Double.valueOf(0);
            if (!CollectionUtils.isEmpty(androidEsAppLife)) {
                Set<String> authChannel = new HashSet<>();
                List<EsAppLifeIndex> channelAppLife = androidEsAppLife.stream().filter(esAppLifeIndex -> esAppLifeIndex.getIsOffShelf() == 2 && !CollectionUtils.isEmpty(esAppLifeIndex.getCoverChannel())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(channelAppLife)) {
                    for (EsAppLifeIndex esAppLifeIndex : channelAppLife) {
                        List<String> coverChannel = esAppLifeIndex.getCoverChannel();
                        List<String> appAuthChannel = coverChannel.stream().filter(a -> channelList.contains(a)).collect(Collectors.toList());
                        if (!CollectionUtils.isEmpty(appAuthChannel)) {
                            authChannel.addAll(appAuthChannel);
                        }
                    }
                }
                BigDecimal authChannelResult = new BigDecimal(authChannel.size()).divide(new BigDecimal(11), 4, RoundingMode.HALF_UP);
                Double authChannelRatio = authChannelResult.doubleValue();
                androidChannelCoverRatio = authChannelRatio;
            }
            List<EsAppLifeIndex> iosEsAppLife = groupingByMap.get(IOS);
            if (!CollectionUtils.isEmpty(iosEsAppLife)) {
                List<EsAppLifeIndex> channelAppLife = iosEsAppLife.stream().filter(esAppLifeIndex -> esAppLifeIndex.getIsOffShelf() == 2).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(channelAppLife)) {
                    iosChannelCoverRatio = Double.valueOf(1);
                }
            }
            if(androidChannelCoverRatio != 0 || iosChannelCoverRatio != 0) {
                esCompanyLifeIndex.setChannelCoverRatio(androidChannelCoverRatio * 0.5 + iosChannelCoverRatio * 0.5);
            }

            //Set<String> appIndustryIdSet = esAppLifeIndexList.stream().map(temp -> temp.getEconomyIndustryInfo().getIndustrySecondId()).collect(Collectors.toSet());
            Set<String> appIndustryIdSet = esAppLifeIndexList.stream()
                    .filter(temp -> temp.getEconomyIndustryInfo() != null)
                    .map(temp -> temp.getEconomyIndustryInfo().getIndustrySecondId())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            if (appIndustryIdSet.size() > 0) {
                if(esCompanyLifeIndex.getEconomyIndustryInfo() != null){
                    appIndustryIdSet.add(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                }
                BigDecimal industryResult = NumberUtil.round(NumberUtil.div(appIndustryIdSet.size(), categoryMapper.selectCount()), 4);
                esCompanyLifeIndex.setIndustryMultiple(industryResult.doubleValue());
            }
            //TODO 资产资产规模的统计采用应用名称合并后的数量统计
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + esCompanyLifeIndex.getId());
            if(CollectionUtils.isEmpty(members)) {
                esCompanyLifeIndex.setNumberAssetsMatrixSize(0);
            }else {
                List<EsAppLifeIndex> distinctAppNameList = esAppLifeIndexList.stream()
                        .filter(temp -> members.contains(temp.getId()))
                        .collect(Collectors.toMap(EsAppLifeIndex::getName, Function.identity(),
                                (existing, replacement) -> existing)).values().stream().collect(Collectors.toList());
                esCompanyLifeIndex.setNumberAssetsMatrixSize(distinctAppNameList.size());
            }

            Map<String, List<EsAppLifeIndex>> groupingByIndustryTypeMap =
                    esAppLifeIndexList.stream()
                            .filter(temp -> temp.getEconomyIndustryInfo() != null)
                            .collect(Collectors.groupingBy(temp ->
                                    temp.getAppType() + "-"
                                            + temp.getEconomyIndustryInfo().getIndustrySecondId() + "-"
                                            + temp.getEconomyIndustryInfo().getIndustrySecondName()
                            ));
            //Map<String, List<EsAppLifeIndex>> groupingByIndustryTypeMap = esAppLifeIndexList.stream().collect(Collectors.groupingBy(temp -> temp.getAppType() + "-" + temp.getEconomyIndustryInfo().getIndustrySecondId() + "-" + temp.getEconomyIndustryInfo().getIndustrySecondName()));
            selectNumberAssetSize(esCompanyLifeIndex, groupingByIndustryTypeMap);
        }
    }

    /**
     * 查询5个月数字资产规模
     *
     * @param esCompanyLifeIndex
     * @param groupingByIndustryTypeMap
     */
    private void selectNumberAssetSize(EsCompanyLifeIndex esCompanyLifeIndex, Map<String, List<EsAppLifeIndex>> groupingByIndustryTypeMap) {
        List<CompanyAppIndustryEntity> companyAppIndustryEntityList = new ArrayList<>();
        //当前年月
        List<Integer> monthList = DateTimeUtils.getCurrentMonthList();
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        int year = today.getYear();
        monthList = monthList.subList(0, monthList.size() - 1);
        List<Integer> oldMonth = monthList.stream().filter(month -> month > currentMonth).collect(Collectors.toList());
        List<CompanyIndustryMonthAssets> companyIndustryMonthAssetsList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(oldMonth)) {
            int oldYear = year - 1;
            QueryWrapper queryWrapper = new QueryWrapper();
            queryWrapper.eq("id", esCompanyLifeIndex.getId());
            queryWrapper.eq("year", oldYear);
            queryWrapper.in("month", oldMonth);
            List<CompanyIndustryMonthAssets> oldYearCompanyIndustryMonthAssets = companyIndustryMonthAssetsMapper.selectList(queryWrapper);
            if (!CollectionUtils.isEmpty(oldYearCompanyIndustryMonthAssets)) {
                companyIndustryMonthAssetsList.addAll(oldYearCompanyIndustryMonthAssets);
            }
        }
        if (currentMonth > 2) {
            List<Integer> otherMonth = monthList.stream().filter(month -> month < currentMonth - 1).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(otherMonth)) {
                QueryWrapper queryWrapper = new QueryWrapper();
                queryWrapper.eq("id", esCompanyLifeIndex.getId());
                queryWrapper.eq("year", year);
                queryWrapper.in("month", otherMonth);
                List<CompanyIndustryMonthAssets> yearCompanyIndustryMonthAssets = companyIndustryMonthAssetsMapper.selectList(queryWrapper);
                if (!CollectionUtils.isEmpty(yearCompanyIndustryMonthAssets)) {
                    companyIndustryMonthAssetsList.addAll(yearCompanyIndustryMonthAssets);
                }
            }
        }
        Set<Integer> setMonth = new HashSet<>();
        //其他月份数据
        if (!CollectionUtils.isEmpty(companyIndustryMonthAssetsList)) {
            for (CompanyIndustryMonthAssets companyIndustry : companyIndustryMonthAssetsList) {
                setMonth.add(companyIndustry.getMonth());
                CompanyAppIndustryEntity companyAppIndustry = new CompanyAppIndustryEntity();
                BeanUtils.copyProperties(companyIndustry, companyAppIndustry);
                companyAppIndustryEntityList.add(companyAppIndustry);
            }
        }
        List<CompanyIndustryMonthAssets> insertList = new ArrayList<>();
        for (Map.Entry<String, List<EsAppLifeIndex>> entry : groupingByIndustryTypeMap.entrySet()) {
            CompanyAppIndustryEntity companyAppIndustryEntity = new CompanyAppIndustryEntity();
            CompanyIndustryMonthAssets companyIndustryMonthAssets = new CompanyIndustryMonthAssets();
            String key = entry.getKey();
            List<EsAppLifeIndex> valueList = entry.getValue();
            companyAppIndustryEntity.setAppType(key.split("-")[0]);
            companyAppIndustryEntity.setIndustryId(key.split("-")[1]);
            companyAppIndustryEntity.setIndustryName(key.split("-")[2]);
            companyAppIndustryEntity.setAssetsCount(valueList.size());
            //TODO 资产资产规模的统计采用应用名称合并后的数量统计
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + esCompanyLifeIndex.getId());
            if(CollectionUtils.isEmpty(members)) {
                companyAppIndustryEntity.setDistinctNameAssetsCount(valueList.size());
            }else {
                List<EsAppLifeIndex> distinctAppNameList = valueList.stream()
                        .filter(temp -> members.contains(temp.getId()))
                        .collect(Collectors.toMap(EsAppLifeIndex::getName, Function.identity(),
                                (existing, replacement) -> existing)).values().stream().collect(Collectors.toList());
                companyAppIndustryEntity.setDistinctNameAssetsCount(distinctAppNameList.size());
            }
            for (Integer month : monthList) {
                if (setMonth.size() > 0 && setMonth.contains(month)) {
                    continue;
                }
                CompanyAppIndustryEntity companyAppIndustry = new CompanyAppIndustryEntity();
                BeanUtils.copyProperties(companyAppIndustryEntity, companyAppIndustry);
                companyAppIndustry.setMonth(month);
                companyAppIndustry.setAssetsCount(0);
                companyAppIndustry.setDistinctNameAssetsCount(0);
                companyAppIndustryEntityList.add(companyAppIndustry);
            }
            if (currentMonth == 1) {
                companyAppIndustryEntity.setMonth(12);
                companyIndustryMonthAssets.setYear(year - 1);
            } else {
                companyAppIndustryEntity.setMonth(currentMonth - 1);
                companyIndustryMonthAssets.setYear(year);
            }
            companyAppIndustryEntityList.add(companyAppIndustryEntity);
            BeanUtils.copyProperties(companyAppIndustryEntity, companyIndustryMonthAssets);
            companyIndustryMonthAssets.setId(esCompanyLifeIndex.getId());
            insertList.add(companyIndustryMonthAssets);
        }
        dorisJdbcWriter.batchInsert(insertList);
        esCompanyLifeIndex.setCompanyAppIndustry(companyAppIndustryEntityList);
    }

    /**
     * 企业数字竞争力指数
     * 用户增长速度【企业指数】=代表性应用增长速度=（(代表性应用上月下载量 - 代表性应用上上月下载量) /代表性应用上上月下载量）*100%
     * 市场份额-企业数值=代表性应用市场份额=（代表性应用下载量/同类应用总下载量）*100%
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
     */
    public void searchDigitalCompetitivenessByCompany(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList) {
        try {
            // 获取当前日期
            LocalDate today = LocalDate.now();
            // 计算上月的年份和月份
            LocalDate localDate = today.minusMonths(1);
            int lastMonth = localDate.getMonth().getValue();
            int lastYear = localDate.getYear();
            //查询企业代表性应用
            QueryWrapper<CompanyRepresentativeApp> companyRepresentativeAppQueryWrapper = new QueryWrapper<>();
            companyRepresentativeAppQueryWrapper.eq("id",esCompanyLifeIndex.getId());
            companyRepresentativeAppQueryWrapper.orderByDesc("create_time");
            companyRepresentativeAppQueryWrapper.last("limit 1");
            CompanyRepresentativeApp companyRepresentativeApp = companyRepresentativeAppMapper.selectOne(companyRepresentativeAppQueryWrapper);
            if (null != companyRepresentativeApp) {
                //对比得到代表应用信息
                EsAppLifeIndex esAppLifeIndex = esAppLifeIndexList.stream().filter(e -> companyRepresentativeApp.getAppId().equals(e.getId()))
                        .findFirst().orElse(null);
                if (null != esAppLifeIndex && null != esAppLifeIndex.getAppEveMonthIndexInfo()){
                    List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
                    AppEveMonthIndexInfo appEveMonthIndexInfo = appEveMonthIndexInfoList.stream().filter(e -> lastMonth == e.getMonth())
                            .findFirst().orElse(null);
                    //用户增长速度
                    if (null != appEveMonthIndexInfo && null != appEveMonthIndexInfo.getEveMonthUserAddSpeed()){
                        esCompanyLifeIndex.setCompanyUserAddSpeed(appEveMonthIndexInfo.getEveMonthUserAddSpeed());
                        //存入此指数计算时用到的代表性应用
                        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                                commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.COMPANY_USER_ADD_SPEED.getValue());
                        esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    }
                    //市场份额
                    if (null != appEveMonthIndexInfo && null != appEveMonthIndexInfo.getEveMonthMarketShare()){
                        esCompanyLifeIndex.setCompanyMarketShare(appEveMonthIndexInfo.getEveMonthMarketShare());
                        //存入此指数计算时用到的代表性应用
                        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                                commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.COMPANY_MARKET_SHARE.getValue());
                        esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    }
                }
            }
            if (esCompanyLifeIndex.getEconomyIndustryInfo() != null) {
                //根据企业查询上月应用总下载量
                long totalDownload = commonQueryService.getSumAllChannelDownTotal(esCompanyLifeIndex.getId());
                if (totalDownload != 0){
                    //写入企业下载量月份汇总表
                    addCompanyDownloadMonthDetail(esCompanyLifeIndex.getId(), esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),
                            lastMonth,lastYear, totalDownload);
                }
            }
            //查询上月搜索指数
            QueryWrapper<CompanyMonthSearchIndex> queryWrapper = new QueryWrapper<CompanyMonthSearchIndex>();
            queryWrapper.eq("armp_company_id", esCompanyLifeIndex.getId());
            queryWrapper.eq("year", lastYear);
            queryWrapper.eq("month", lastMonth);
            queryWrapper.eq("platform_type", 2);
            CompanyMonthSearchIndex companyMonthSearchIndex = companyMonthSearchIndexMapper.selectOne(queryWrapper);
            if (companyMonthSearchIndex != null) {
                esCompanyLifeIndex.setCompanySearchIndex(companyMonthSearchIndex.getValue());
            } else {
                QueryWrapper<CompanyMonthSearchIndex> queryWrapper3 = new QueryWrapper<CompanyMonthSearchIndex>();
                queryWrapper3.eq("armp_company_id", esCompanyLifeIndex.getId());
                queryWrapper3.eq("platform_type", 2);
                queryWrapper3.orderByDesc("year").orderByDesc("month");
                queryWrapper3.last("limit 1");
                CompanyMonthSearchIndex monthSearchIndex = companyMonthSearchIndexMapper.selectOne(queryWrapper3);
                //企业完全没有搜索指数,则上月搜索指数标准得分=0
                if(null != monthSearchIndex) {
                    esCompanyLifeIndex.setCompanySearchIndex(monthSearchIndex.getValue());
                }else {
                    esCompanyLifeIndex.setCompanySearchIndex(0L);
                }
            }
        } catch (Exception e) {
            logger.error("企业数字竞争力指数计算失败, companyId={}", esCompanyLifeIndex.getId(), e);
        }

    }

    /**
     * 计算企业寿命
     * @param esCompanyLifeIndex
     */
    public void calculateCompanyNumberAssetsLifetime(EsCompanyLifeIndex esCompanyLifeIndex, List<EsAppInfo> esAppInfoList){
        if (!esAppInfoList.isEmpty()) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                //新增逻辑：如果代表性应用近一年没有更新，则企业数值=最新发版日期-最早上架日期
                LocalDate localDate = LocalDate.now();
                String publishTimeStr = esAppInfo.getLatestVersionLastPublishTime();
                if (org.apache.commons.lang3.StringUtils.isNotBlank(publishTimeStr)) {
                    if (!CalculateUtils.isWithinOneYear(publishTimeStr)) {
                        localDate = LocalDateTime.parse(publishTimeStr,
                                        DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")).toLocalDate();}
                }

                List<AppChannelEntity> channelEntityList = esAppInfo.getChannelList();
                if (channelEntityList == null || channelEntityList.isEmpty()) {
                    continue;
                }
                //判断是否存在主流渠道
                boolean hasAuthChannel = channelEntityList.stream()
                        .anyMatch(c -> StrConstant.AUTH_CHANNEL_ID_LIST.contains(c.getChannelId()));
                if (hasAuthChannel) {
                    LocalDate minDate = commonQueryService.selectAppPublishTimeLord(esAppInfo,true);
                    if (minDate != null){
                        long months = ChronoUnit.MONTHS.between(minDate, localDate);
                        esCompanyLifeIndex.setNumberAssetsLifetime(Math.toIntExact(months));
                        //存入此指数计算时用到的代表性应用
                        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                                commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppInfo.getId(),esAppInfo.getAppType(), CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue());
                        esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                        break;
                    }
                }
                //如果主流渠道未找到最早发布日期  查询全部渠道
                LocalDate minDate = commonQueryService.selectAppPublishTime(esAppInfo,true);
                if (minDate != null){
                    long months = ChronoUnit.MONTHS.between(minDate, localDate);
                    esCompanyLifeIndex.setNumberAssetsLifetime(Math.toIntExact(months));
                    //存入此指数计算时用到的代表性应用
                    List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                            commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppInfo.getId(),esAppInfo.getAppType(), CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue());
                    esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                    break;
                }
            }
        }
    }

    /**
     * 计算企业半年更新频数
     * @param esCompanyLifeIndex
     * @param esAppInfoList
     */
    public void calculateNumberAssetsHalfYearUpdateFrequency(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppLifeIndex> esAppLifeIndexList, List<EsAppInfo> esAppInfoList){
        if (!esAppInfoList.isEmpty()) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                //选取代表性应用计算
                //数字资产半年更新频率(天/次)-企业数值=最近半年日期/最近半年发版次数
                LocalDate firstPublishTime = DateTimeUtils.dateFormatConvert(esAppInfo.getFirstPublishTime());
                LocalDate now = LocalDate.now();
                //计算上架至今的天数
                long daysFromPublish = ChronoUnit.DAYS.between(firstPublishTime, now);
                //最近半年天数
                long recentHalfYearDays;
                if (daysFromPublish >= 180) {
                    recentHalfYearDays = 180;
                } else {
                    recentHalfYearDays = daysFromPublish;
                }

                EsAppLifeIndex lifeIndex = esAppLifeIndexList.stream()
                        .filter(e -> e.getId().equals(esAppInfo.getId()))
                        .findFirst()
                        .orElse(null);
                if (lifeIndex == null) {
                    continue;
                }

                //获取代表性应用半年更新频率集合
                List<EveryMonthUpdateFrequency> everyMonthUpdateFrequencyList = lifeIndex.getNumberAssetsUpdateFrequency().getEveryMonthUpdateFrequencyList();
                if (null == everyMonthUpdateFrequencyList || everyMonthUpdateFrequencyList.size() == 0){
                    continue;
                }
                //累加半年更新次数
                BigDecimal sum = everyMonthUpdateFrequencyList.stream()
                        .map(EveryMonthUpdateFrequency::getNumberAssetsEveryMonthUpdateFrequency)
                        .filter(Objects::nonNull) // 排除 null
                        .map(BigDecimal::valueOf) // Double 转 BigDecimal
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                if (sum.compareTo(BigDecimal.ZERO) == 0){
                    continue;
                }
                //最近半年日期/最近半年发版次数
                BigDecimal numberAssetsHalfYearUpdateFrequency = new BigDecimal(recentHalfYearDays).divide(sum, 2, RoundingMode.HALF_UP);
                esCompanyLifeIndex.setNumberAssetsHalfYearUpdateFrequency(numberAssetsHalfYearUpdateFrequency.doubleValue());
                //存入此指数计算时用到的代表性应用
                List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                        commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppInfo.getId(),esAppInfo.getAppType(), CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue());
                esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
                break;
            }
        }
    }
    
    /**
     * 计算企业更新间隔
     * 
     * @param esCompanyLifeIndex
     * @param localDate
     * @param esAppInfoList
     */
    private void calculateCompanyNumberAssetsUpdateInterval(EsCompanyLifeIndex esCompanyLifeIndex, LocalDate localDate,
                                                            List<EsAppInfo> esAppInfoList) {
        try {
            if (CollectionUtils.isEmpty(esAppInfoList)) {
                return;
            }
            LocalDate minDate = null;
            Integer versionCount = 1;
            EsAppInfo representativeApp = null;
            for (EsAppInfo esAppInfo : esAppInfoList) {
                List<AppChannelEntity> channelEntityList = esAppInfo.getChannelList();
                if(CollectionUtils.isEmpty(channelEntityList)){
                    continue;
                }
                //判断是否存在主流渠道
                boolean hasAuthChannel = channelEntityList.stream()
                        .anyMatch(c -> StrConstant.AUTH_CHANNEL_ID_LIST.contains(c.getChannelId()));
                if (hasAuthChannel) {
                    minDate = commonQueryService.selectAppPublishTimeLord(esAppInfo,true);
                    if (null != minDate){
                        //更新次数
                        Long selectAppAuthChannelVersionCount = commonQueryService.selectAppAuthChannelVersionCount(esAppInfo.getId());
                        if(null != selectAppAuthChannelVersionCount) {
                            versionCount = selectAppAuthChannelVersionCount.intValue();
                        }
                        representativeApp = esAppInfo;
                        break;
                    }
                }
                //如果主流渠道未找到最早发布日期  查询全部渠道
                minDate = commonQueryService.selectAppPublishTime(esAppInfo,true);
                if (null != minDate){
                    versionCount = esAppInfo.getVersionCount();
                    representativeApp = esAppInfo;
                    break;
                }
            }
            if (minDate != null){
                long months = ChronoUnit.DAYS.between(minDate, localDate);
                esCompanyLifeIndex.setNumberAssetsUpdateInterval(new BigDecimal(months).divide(new BigDecimal(versionCount), 2, RoundingMode.HALF_UP).doubleValue());
                //存入此指数计算时用到的代表性应用
                List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                        commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,representativeApp.getId(),representativeApp.getAppType(), CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue());
                esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
            }
        } catch (Exception e) {
            logger.error("企业数字资产更新间隔计算异常, companyId={}", esCompanyLifeIndex.getId(), e);
        }
    }

    /**
     * 计算企业存活率
     * @param esCompanyLifeIndex
     */
    private void calculateNumberAssetsSurvivalRate(EsCompanyLifeIndex esCompanyLifeIndex) {
        //1.寻找应用在架并且两年内有更新的应用总数
        Long survivalAppCount = commonQueryService.selectCompanyAppCount(esCompanyLifeIndex.getId(), true);
        //2.得到企业下数据合并后的应用总数，数据合并：同一企业下如果Android应用和iOS应用名称相同则认定为同一应用
        Long appCount = commonQueryService.selectCompanyAppCount(esCompanyLifeIndex.getId(), false);
        if (survivalAppCount != null && survivalAppCount > 0 && appCount != null && appCount > 0) {
            //在架数量除以总条数
            BigDecimal numberAssetsSurvivalRate = BigDecimal.valueOf(survivalAppCount)
                    .divide(BigDecimal.valueOf(appCount), 2, RoundingMode.HALF_UP);
            esCompanyLifeIndex.setNumberAssetsSurvivalRate(numberAssetsSurvivalRate.doubleValue());
        }
    }


    /**
     * 企业生态依赖度
     * @param esCompanyLifeIndex
     */
    public void companyNumberAssetsImplantSdkApi(EsCompanyLifeIndex esCompanyLifeIndex,List<EsAppInfo> esAppInfoList){
        Set<String> companySdk = new HashSet<>();
        EsAppInfo representativeApp = null;
        for(EsAppInfo esAppInfo : esAppInfoList){
            List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
            if(CollectionUtils.isEmpty(appChannelEntityList)){
                continue;
            }
            if (esAppInfo.getAppType().equals(ANDROID)) {
                List<AppChannelEntity> authChannelList = appChannelEntityList.stream().filter(appChannelEntity -> StrConstant.AUTH_CHANNEL_ID_LIST.contains(appChannelEntity.getChannelId())).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(authChannelList)) {
                    List<String> authChannelIdList = authChannelList.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList());
                    channelNumberImplantSdk(companySdk, esAppInfo, authChannelIdList);
                    if(companySdk.size() == 0){
                        List<AppChannelEntity> otherChannelList = appChannelEntityList.stream().filter(appChannelEntity -> !StrConstant.AUTH_CHANNEL_ID_LIST.contains(appChannelEntity.getChannelId())).collect(Collectors.toList());
                        if(!CollectionUtils.isEmpty(otherChannelList)){
                            List<String> otherChannelIdList = authChannelList.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList());
                            channelNumberImplantSdk(companySdk, esAppInfo, otherChannelIdList);
                        }
                    }
                }
                if(companySdk.size() > 0){
                    representativeApp = esAppInfo;
                    break;
                }
            } else if (esAppInfo.getAppType().equals(IOS)) {
                List<String> channelIdList = appChannelEntityList.stream().map(AppChannelEntity::getChannelId).collect(Collectors.toList());
                if(channelIdList.contains("422")){
                    channelNumberImplantSdk(companySdk, esAppInfo, Collections.singletonList("422"));
                    if(companySdk.size() > 0){
                        representativeApp = esAppInfo;
                        break;
                    }
                }
                channelNumberImplantSdk(companySdk, esAppInfo,channelIdList);
                if(companySdk.size() > 0){
                    representativeApp = esAppInfo;
                    break;
                }
            }
        }
        if(companySdk.size() > 0){
            esCompanyLifeIndex.setNumberAssetsImplantSdkApi(Long.parseLong(String.valueOf(companySdk.size())));
            //存入此指数计算时用到的代表性应用
            List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
                    commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,representativeApp.getId(),representativeApp.getAppType(), CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue());
            esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
        }
    }

    /**
     * 渠道最近数据依赖度
     * @param companySdk
     * @param esAppInfo
     * @param authChannelIdList
     */
    private void channelNumberImplantSdk(Set<String> companySdk, EsAppInfo esAppInfo, List<String> authChannelIdList) {
        BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
        packageBool.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termsQuery("channel_list.channel_id", authChannelIdList), ScoreMode.None));
        packageBool.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));
        SortBuilder safeBuilder = new FieldSortBuilder("detect_time");
        safeBuilder.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_list"}, null)).withPageable(PageRequest.of(0, 1)).withSort(safeBuilder).build();

        SearchHits<EsAppPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
        if (searchHits.hasSearchHits()) {
            EsAppPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
            companySdk.addAll(esAppPackageInfo.getSdkList().stream().map(sdkEntity -> sdkEntity.getPackageName()).collect(Collectors.toList()));

            BoolQueryBuilder privacyBool = QueryBuilders.boolQuery();
            privacyBool.must(QueryBuilders.termQuery("_id", esAppPackageInfo.getId()));
            privacyBool.must(QueryBuilders.nestedQuery("sdk_info", QueryBuilders.existsQuery("sdk_info.id"), ScoreMode.None));
            NativeSearchQuery privacyQuery = new NativeSearchQueryBuilder()
                    .withQuery(privacyBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_info.package_names"}, null)).build();

            SearchHits<EsPrivaryDetectionInfo> privacySearchHits = elasticsearchRestTemplate.search(privacyQuery, EsPrivaryDetectionInfo.class);
            if (privacySearchHits.hasSearchHits()) {
                EsPrivaryDetectionInfo esPrivaryDetectionInfo = privacySearchHits.getSearchHit(0).getContent();
                for (SdkInfo sdkInfo : esPrivaryDetectionInfo.getSdkInfo()) {
                    if (!StrConstant.STR_SUSPECTED_SDK_CN.equals(sdkInfo.getTypeName()) && !CollectionUtils.isEmpty(sdkInfo.getPackageNames())) {
                        companySdk.addAll(sdkInfo.getPackageNames());
                    }
                }
            }
        }
    }

    /**
     * 写入应用下载量月份汇总表
     *
     * @param appId
     * @param totalDownloadCount
     */
    private void addAppDownloadMonthDetail(String appId, String industryId, Integer month, Integer year, Long totalDownloadCount) {
        AppDownloadMonthDetail appDownloadMonthDetail = new AppDownloadMonthDetail();
        appDownloadMonthDetail.setId(appId);
        appDownloadMonthDetail.setIndustryId(industryId);
        appDownloadMonthDetail.setYear(year);
        appDownloadMonthDetail.setMonth(month);
        appDownloadMonthDetail.setTotalDownloadCount(totalDownloadCount);
        dorisJdbcWriter.batchInsert(Collections.singletonList(appDownloadMonthDetail));
    }

    /**
     * 写入用户增长速度月份汇总表
     */
    private void addAppMonthUserAddSpeed(String appId, String industryId, Integer month, Integer year, BigDecimal userAddSpeed) {
        AppMonthUserAddSpeed appMonthUserAddSpeed = new AppMonthUserAddSpeed();
        appMonthUserAddSpeed.setId(appId);
        appMonthUserAddSpeed.setIndustryId(industryId);
        appMonthUserAddSpeed.setYear(year);
        appMonthUserAddSpeed.setMonth(month);
        appMonthUserAddSpeed.setUserAddSpeed(userAddSpeed);
        dorisJdbcWriter.batchInsert(Collections.singletonList(appMonthUserAddSpeed));
    }

    /**
     * 写入企业下载量月份汇总表
     *
     * @param companyId
     * @param totalDownloadCount
     */
    private void addCompanyDownloadMonthDetail(String companyId, String industryId, Integer month, Integer year, Long totalDownloadCount) {
        CompanyDownloadMonthDetail companyDownloadMonthDetail = new CompanyDownloadMonthDetail();
        companyDownloadMonthDetail.setId(companyId);
        companyDownloadMonthDetail.setIndustryId(industryId);
        companyDownloadMonthDetail.setYear(year);
        companyDownloadMonthDetail.setMonth(month);
        companyDownloadMonthDetail.setTotalDownloadCount(totalDownloadCount);
        dorisJdbcWriter.batchInsert(Collections.singletonList(companyDownloadMonthDetail));
    }

    /**
     * 写入应用市场份额月份汇总表
     *
     * @param appId
     * @param
     */
    private void addAppMarketShare(String appId, String industryId, Integer month, Integer year, BigDecimal marketShare) {
        AppMonthMarketShare appMonthMarketShare = new AppMonthMarketShare();
        appMonthMarketShare.setId(appId);
        appMonthMarketShare.setIndustryId(industryId);
        appMonthMarketShare.setYear(year);
        appMonthMarketShare.setMonth(month);
        appMonthMarketShare.setMarketShare(marketShare);
        dorisJdbcWriter.batchInsert(Collections.singletonList(appMonthMarketShare));
    }

}
