package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.RedisStrConstant;
import cn.ijiami.appcha.data.ai.*;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.ijiami.appcha.entity.doris.AppDownloadMonthDetail;
import cn.ijiami.appcha.entity.CompanyEntity;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.EsCompanyInfo;
import cn.ijiami.appcha.entity.doris.IndustryMonthNumberAssets;
import cn.ijiami.appcha.entity.statistics.*;
import cn.ijiami.appcha.mapper.doris.AppDownloadMonthDetailMapper;
import cn.ijiami.appcha.mapper.doris.IndustryMonthNumberAssetsMapper;
import cn.ijiami.appcha.service.*;
import cn.ijiami.appcha.service.edvi.IEdviRadarChartService;
import cn.ijiami.appcha.util.EsUtil;
import cn.ijiami.appcha.util.ExceptionMessage;
import cn.ijiami.appcha.util.MonthUtil;
import cn.ijiami.common.dto.*;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.enums.AiIndex;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.*;
import cn.ijiami.common.vo.company.detail.CompanyVariousIndicatorsVo;
import cn.ijiami.common.vo.company.detail.UnifiedMetricResponseVo;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviTableVo;
import cn.ijiami.common.vo.enums.IndexType;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.ijiami.common.vo.influence.InfluenceVo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert1;

/*** @ClassName EsAppLifeAiIndexServ  iceImpl
 * @Description TODO
 * @Author dds
 * @Date 2025/8/12 17:38
 */
@Slf4j
@Service
public class EsAppLifeAiIndexServiceImpl extends EsBaseServiceImpl<EsAppLifeAiIndex> implements EsAppLifeAiIndexService {

    @Autowired
    private EsCommonQueryService esCommonQueryService;

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;

    @Autowired
    private IEntDigRiskService entDigRiskService;

    @Autowired
    private IEdviRadarChartService iEdviRadarChartService;

    @Autowired
    private ICompetitivenessService competitivenessService;

    @Autowired
    private IAppLifeIndexService iAppLifeIndexService;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private IndustryMonthNumberAssetsMapper industryMonthNumberAssetsMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private ICompanySearchService companySearchService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private IAppSearchService appSearchService;

    @Autowired
    private EsUtil esUtil;

    @Value("${ai.report.company.url:https://appcha.cn/companyDetail/}")
    private String companyUrl;

    @Value("${ai.report.app.url:https://appcha.cn/app/}")
    private String appUrl;

    @Override
    public AnalysisAppData startAiReport(String enterpriseId, List<String> appIds) {
        // 企业内的应用
        try {
            List<EsAppLifeAiIndex> esAppLifeAiIndexList = queryEsAppLifeAiIndex(enterpriseId, appIds);
            //当前生成AI报告数据 存入url集合
            List<DataUrl> dataUrlList = esAppLifeAiIndexList.stream().map(esAppLifeAiIndex ->
                    DataUrl.builder().name(esAppLifeAiIndex.getName()).appChaUrl(appUrl+esAppLifeAiIndex.getId()).build()).collect(Collectors.toList());

            //获取第一条数据作为本次报告的应用类型
            String appType = esAppLifeAiIndexList.get(0).getAppType();

            // 把 esAppLifeAiIndexList的数据转换成ai需要的数据 CompetitiveBaseData的数据
            // 基于行业分组
            Map<String, List<EsAppLifeAiIndex>> esAppLifeAiIndexMap = esAppLifeAiIndexList.stream()
                    .collect(Collectors.groupingBy(item -> item.getEconomyIndustryInfo().getIndustrySecondId()));
            //获取所有行业
            Set<String> industrySecondIds = esAppLifeAiIndexMap.keySet();
            //构建行业维度竞品
            List<CompetitiveBaseData> competitiveBaseDatas = new ArrayList<>();
            //只有安卓需要构建行业top3竞品数据
            if ("1".equals(appType)){
                for (String industrySecondId : industrySecondIds) {
                    List<EsAppLifeAiIndex> industryTopThreeApps = queryEsAppLifeAiIndexByIndustryTopThree(industrySecondId, enterpriseId,appType);
                    if (CollectionUtils.isEmpty(industryTopThreeApps)) {
                        continue;
                    }
                    //top3竞品数据存入url集合
                    dataUrlList.addAll(industryTopThreeApps.stream().map(esAppLifeAiIndex ->
                            DataUrl.builder().name(esAppLifeAiIndex.getName()).appChaUrl(appUrl+esAppLifeAiIndex.getId()).build()).collect(Collectors.toList()));
                    List<CompetitiveBaseData> competitiveBaseDataNew = industryTopThreeApps.stream().map(esAppLifeAiIndex -> CompetitiveBaseData.builder()
                            .appName(esAppLifeAiIndex.getName())
                            .appType(esAppLifeAiIndex.getAppType())
                            .classifyName(esAppLifeAiIndex.getEconomyIndustryInfo().getIndustrySecondName())
                            .userScale(Objects.isNull(esAppLifeAiIndex.getUserScale()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getUserScale()),false)+"次")
                            .competitiveness(Objects.isNull(esAppLifeAiIndex.getCompetitiveness()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getCompetitiveness()),false)+"分")
                            .popularity(Objects.isNull(esAppLifeAiIndex.getPopularity()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getPopularity()),false)+"次")
                            .appKouwei(Objects.isNull(esAppLifeAiIndex.getAppKouwei()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getAppKouwei()),false)+"分")
                            .marketShare(Objects.isNull(esAppLifeAiIndex.getMarketShare()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getMarketShare()),true))
                            .userGrowthSpeed(Objects.isNull(esAppLifeAiIndex.getUserGrowthSpeed()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(esAppLifeAiIndex.getUserGrowthSpeed()),true))
                            .build()).collect(Collectors.toList());
                    competitiveBaseDatas.addAll(competitiveBaseDataNew);
                }
            }

            // esAppLifeAiIndexList 的数据转换成ai要的数据
            List<CompetitiveLandscape> competitiveLandscapeDtoList = buildCompetitiveLandscapeDtoList(esAppLifeAiIndexList);
            // competitiveLandscapeDtoList 根据 行业名称转map
            Map<String, List<CompetitiveLandscape>> competitiveLandscapeDtoMap = competitiveLandscapeDtoList.stream()
                    .collect(Collectors.groupingBy(CompetitiveLandscape::getClassifyName));

            // competitiveBaseDataList 根据行业名字进行转map
            Map<String, List<CompetitiveBaseData>> competitiveBaseDataMap = competitiveBaseDatas.stream()
                    .collect(Collectors.groupingBy(CompetitiveBaseData::getClassifyName));

            //构建市场规模数据
            List<MarketSizeData> marketSizeDatas = buildMarketSizeData(esAppLifeAiIndexList,appType,enterpriseId);
            // marketSizeDatas 根据分类名称进行转map
            Map<String, List<MarketSizeData>> marketSizeDataMap = marketSizeDatas.stream()
                    .collect(Collectors.groupingBy(MarketSizeData::getClassifyName));

            List<CompetitiveLandscapeInfo> competitiveLandscapeInfos = new ArrayList<>();
            competitiveLandscapeDtoMap.forEach((key, value) -> {
                List<CompetitiveBaseData> competitiveBaseDataList = competitiveBaseDataMap.get(key);
                List<MarketSizeData> marketSizeDataList = marketSizeDataMap.get(key);
                CompetitiveLandscapeInfo competitiveLandscapeInfo = CompetitiveLandscapeInfo.builder()
                        .classifyName(key)
                        .analysisApps(value)
                        .marketSizeDatas(marketSizeDataList)
                        .competitorsTopThree(competitiveBaseDataList)
                        .build();
                competitiveLandscapeInfos.add(competitiveLandscapeInfo);
            });

            // 查询企业信息
            EsCompanyInfo companyInfo = new EsCompanyInfo();
            companyInfo.setId(enterpriseId);
            //查询企业下的行业
            EsCompanyInfo esCompanyInfo = companySearchService.getById(companyInfo, EsCompanyInfo.class);
            companyInfo.setName(esCompanyInfo.getName());

            dataUrlList.add(DataUrl.builder().name(esCompanyInfo.getName()).appChaUrl(companyUrl+esCompanyInfo.getId()).build());

            CompanyDetailDto companyDetailDto = CompanyDetailDto.builder().companyInfoId(enterpriseId).build();
            CompanyVariousIndicatorsVo companyVariousIndicatorsVo = companyLifeIndexService.getCompanyVariousIndicators(companyDetailDto);

            //扩张力获取
            CompanyEdviData expansionForce = buildExpansionForce(esCompanyInfo.getName(), companyVariousIndicatorsVo);

            // 风险指数获取- 合规性
            CompanyEdviData dataCompliance = buildCalculateAppRisk(enterpriseId, companyVariousIndicatorsVo);

            // 数字生命力获取
            CompanyEdviData digitalVitality = buildEnterpriseDigitalLife(enterpriseId, companyVariousIndicatorsVo);

            // 影响力
            CompanyEdviData digitalInfluence = buildInfluenceInfoVo(enterpriseId,esCompanyInfo.getName(),companyVariousIndicatorsVo);

            List<Integer> last6Months = MonthUtil.getLast6Months();
            // 获取技术审查technicalRiskReview相关数据

            List<EsAppLifeIndex> esAppLifeIndexList = queryEsAppLifeIndexByAppId(appIds);
            List<AppUpdateInfo> appUpdateInfoList = new ArrayList<>();
            for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
                NumberAssetsUpdateFrequency numberAssetsUpdateFrequency = esAppLifeIndex.getNumberAssetsUpdateFrequency();
                AppUpdateInfo appUpdateInfo = AppUpdateInfo.builder()
                        .appName(esAppLifeIndex.getName())
                        .operationStatus(buildOperatingStatus(numberAssetsUpdateFrequency, esAppLifeIndex.getName()))
                        .build();
                appUpdateInfoList.add(appUpdateInfo);
                if (Objects.isNull(appUpdateInfo.getOperationStatus()) || "数据不足".equals(appUpdateInfo.getOperationStatus())) {
                    log.info("数据不足需要跳出");
                    continue;
                }
                List<DownloadVolumeMonth> downloadVolumeMonthList = new ArrayList<>();
                for (int i = 0; i < 5; i++) {
                    // 获取当前月份
                    int month = last6Months.get(i);
                    // 获取当前年份 // 重新写方法
                    int year = MonthUtil.getYear(i);
                    QueryWrapper<AppDownloadMonthDetail> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("id", esAppLifeIndex.getId());
                    queryWrapper.eq("year", year);
                    queryWrapper.eq("month", month);
                    queryWrapper.orderByDesc("total_download_count");
                    queryWrapper.last(" limit 1");
                    AppDownloadMonthDetail appDownloadMonthDetail = appDownloadMonthDetailMapper.selectOne(queryWrapper);
                    DownloadVolumeMonth downloadVolumeMonth = DownloadVolumeMonth.builder()
                            .month(month)
                            .downloadVolume(Objects.isNull(appDownloadMonthDetail) ? "暂无数据" : appDownloadMonthDetail.getTotalDownloadCount().toString())
                            .build();
                    downloadVolumeMonthList.add(downloadVolumeMonth);
                }
                //计算应用每个月的下载量
                List<DownloadVolumeMonth> result = new ArrayList<>();
                for (int i = 0; i < 3; i++) {
                    DownloadVolumeMonth current = downloadVolumeMonthList.get(i);
                    DownloadVolumeMonth next = downloadVolumeMonthList.get(i + 1);
                    String currentValue = current.getDownloadVolume();
                    String nextValue = next.getDownloadVolume();
                    String downloadVolume;
                    if ("暂无数据".equals(currentValue) || "暂无数据".equals(nextValue)) {
                        downloadVolume = "暂无数据";
                    } else {
                        long volume = Long.parseLong(currentValue) - Long.parseLong(nextValue);
                        downloadVolume = String.valueOf(volume);
                    }
                    result.add(
                            DownloadVolumeMonth.builder()
                                    .month(next.getMonth())
                                    .downloadVolume(downloadVolume)
                                    .build()
                    );
                }
                appUpdateInfo.setDownloadVolumeMonthList(result);
            }
            // 获取行业维度的信息
            AnalysisAppData analysisAppData = AnalysisAppData.builder()
                    .classifyAppCompetitorData(competitiveLandscapeInfos)
                    .enterpriseBaseInfo(buildEnterpriseBaseInfo(esCompanyInfo))
                    .expansionForce(expansionForce)
                    .digitalInfluence(digitalInfluence)
                    .digitalVitality(digitalVitality)
                    .dataCompliance(dataCompliance)
                    .dataUrlList(dataUrlList)
                    .technicalRiskReview(AppUpdateInfoData.builder().appInfos(appUpdateInfoList).enterpriseName(companyInfo.getName()).build())
                    .build();
            log.info("需要分析的数据为 {}", JSON.toJSONString(analysisAppData));
            return analysisAppData;
        } catch (Exception e) {
            log.error("获取ai报告数据异常 {}", ExceptionMessage.getStackTrace(e));
            throw new RuntimeException(e);
        }
    }

    @Override
    public Set<String> queryCompetitorEnterprise(String enterpriseId, List<String> appIds) {
        Set<String> enterpriseIds = new HashSet<>();
        try {
            List<EsAppLifeAiIndex> esAppLifeAiIndexList = queryEsAppLifeAiIndex(enterpriseId, appIds);
            //获取第一条数据作为本次报告的应用类型
            String appType = esAppLifeAiIndexList.get(0).getAppType();
            if ("2".equals(appType)) {
                //如果是ios类型生成报告，则不要竞品数据插队
                return new HashSet<>();
            }

            // 把 esAppLifeAiIndexList的数据转换成ai需要的数据 CompetitiveBaseData的数据
            // 基于行业分组
            Map<String, List<EsAppLifeAiIndex>> esAppLifeAiIndexMap = esAppLifeAiIndexList.stream()
                    .collect(Collectors.groupingBy(item -> item.getEconomyIndustryInfo().getIndustrySecondId()));
            // 获取所有行业
            Set<String> industrySecondIds = esAppLifeAiIndexMap.keySet();
            for (String industrySecondId : industrySecondIds) {
                List<EsAppLifeAiIndex> industryTopThreeApps = queryEsAppLifeAiIndexByIndustryTopThree(industrySecondId, enterpriseId,appType);
                if (CollectionUtils.isEmpty(industryTopThreeApps)) {
                    continue;
                }
                for(EsAppLifeAiIndex esAppLifeAiIndex : industryTopThreeApps){
                    List<CompanyEntity> bussinessSubjectIds = esAppLifeAiIndex.getBussinessSubjectId();
                    if(!CollectionUtils.isEmpty(bussinessSubjectIds)){
                        Set<String> bussinessSubjectIdList = bussinessSubjectIds.stream().map(CompanyEntity :: getId).collect(Collectors.toSet());
                        enterpriseIds.addAll(bussinessSubjectIdList);
                    }
                    List<CompanyEntity> developSubjectIds = esAppLifeAiIndex.getDevelopSubjectId();
                    if(!CollectionUtils.isEmpty(developSubjectIds)){
                        Set<String> developSubjectIdList = developSubjectIds.stream().map(CompanyEntity :: getId).collect(Collectors.toSet());
                        enterpriseIds.addAll(developSubjectIdList);
                    }
                }
            }
        } catch (ServiceException e) {
            log.info("获取竞品的企业id失败 {}", ExceptionMessage.getStackTrace(e));
        }
        return enterpriseIds;
    }

    /**
     * 获取企业运营状态
     *
     * @param numberAssetsUpdateFrequency
     * @return
     */
    private String buildOperatingStatus(NumberAssetsUpdateFrequency numberAssetsUpdateFrequency,String appName) {
        if (Objects.isNull(numberAssetsUpdateFrequency) || CollectionUtils.isEmpty(numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList())) {
            log.info("数据不足 {} appName {}",JSON.toJSONString(numberAssetsUpdateFrequency),appName);
            return "数据不足";
        }

        List<Integer> monthList = numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList().stream()
                .map(EveryMonthUpdateFrequency::getMonth)
                .collect(Collectors.toList());
        //月份排序
        int currentMonth = LocalDate.now().getMonthValue();
        monthList = monthList.stream()
                .filter(Objects::nonNull)
                .sorted((a, b) -> {
                    int diffA = (currentMonth - a + 12) % 12;
                    int diffB = (currentMonth - b + 12) % 12;
                    return Integer.compare(diffA, diffB);
                })
                .collect(Collectors.toList());
        log.info("当前的6个月时间为{} appName {}",JSON.toJSONString(monthList),appName);

        // 把numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList()的数据按照Month进行转map
        Map<Integer, EveryMonthUpdateFrequency> everyMonthUpdateFrequencyMap = numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList().stream()
                .collect(Collectors.toMap(EveryMonthUpdateFrequency::getMonth, item -> item));

        // 计算高频活跃
        for (int i = 0; i < monthList.size(); i++) {
            if (!everyMonthUpdateFrequencyMap.containsKey(monthList.get(i))) {
                break;
            }
            // 判断 everyMonthUpdateFrequencyMap.get(last6Months.get(i)).getNumberAssetsEveryMonthUpdateFrequency() 是否 <= 0,前者是一个double类型
            if (Double.compare(everyMonthUpdateFrequencyMap.get(monthList.get(i)).getNumberAssetsEveryMonthUpdateFrequency(), 0.0) <= 0) {
                break;
            }
            return "高频活跃";
        }

        // 近期活跃
        Integer nowMonth = MonthUtil.getCurrentMonth();
        if (everyMonthUpdateFrequencyMap.containsKey(nowMonth)) {
            EveryMonthUpdateFrequency everyMonthUpdateFrequency = everyMonthUpdateFrequencyMap.get(nowMonth);
            if (Double.compare(everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0) {
                return "近期活跃";
            }
        }

        Integer last1Month = monthList.get(0);
        Integer last2Month = monthList.get(1);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency = everyMonthUpdateFrequencyMap.get(last1Month);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency1 = everyMonthUpdateFrequencyMap.get(last2Month);
        if (Double.compare(everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0 && Double.compare(everyMonthUpdateFrequency1.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0) {
            return "标准活跃";
        }

        Integer last3Month = monthList.get(2);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency2 = everyMonthUpdateFrequencyMap.get(last3Month);
        Double updateCount0 = everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency();

        Double updateCount1 = everyMonthUpdateFrequency1.getNumberAssetsEveryMonthUpdateFrequency();

        Double updateCount2 = everyMonthUpdateFrequency2.getNumberAssetsEveryMonthUpdateFrequency();
        if (Double.compare(updateCount0 + updateCount1 + updateCount2, 1) >= 0) {
            return "低频维护";
        }

        if ((Double.compare(updateCount0, 0.0) <= 0 && Double.compare(updateCount1, 0.0) <= 0) && Double.compare(updateCount2, 0.0) > 0) {
            return "可能停运";
        }

        if (Double.compare(updateCount0, 0.0) <= 0 && Double.compare(updateCount1, 0.0) <= 0 && Double.compare(updateCount2, 0.0) <= 0) {
            return "停运";
        }
        //
        return "低频维护";
    }


    private List<EsAppLifeIndex> queryEsAppLifeIndexByAppId(List<String> appIds) throws ServiceException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", appIds));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"name", "channel_cover_ratio", "economy_industry_info", "number_assets_update_frequency","suspected_to_be"}, null))
                .build();
        return iAppLifeIndexService.queryForList(searchQuery, EsAppLifeIndex.class);
    }

    private List<EsAppInfo> queryEsAppInfoByAppName(List<String> appIds) throws ServiceException {
        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", appIds));
        // 执行查询
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }

    private List<EsAppInfo> queryEsAppInfoByAppName(Set<String> names,String companyId) {
        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("name.keyword", names));
        // 设置在架的条件
        boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));

        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);

        // 执行查询
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                // 设置过滤条件只查询name,logpath
                .withSourceFilter(new FetchSourceFilter(new String[]{"name", "logo_path","latest_version_last_publish_time","first_publish_time","all_channel_down_total"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }

    /**
     * @param enterpriseId 企业id- bussinessSubjectId,与developSubjectId 中需要同时
     * @param ids        应用主键 id
     * @return
     */
    @Override
    public List<EsAppLifeAiIndex> queryEsAppLifeAiIndex(String enterpriseId, List<String> ids) throws ServiceException {
        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", enterpriseId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", enterpriseId), ScoreMode.None));
        boolQueryBuilder.must(should);
        if (!CollectionUtils.isEmpty(ids)) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", ids));
        }
        // 执行查询
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        return super.queryForListData(searchQuery, EsAppLifeAiIndex.class);
    }

    @Override
    public QueryAiReportVo queryAiReport(QueryAiReportDto queryAiReportDto) {
        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(queryAiReportDto.getPage() - 1);
        pageArgument.setRows(queryAiReportDto.getSize());
        return null;
    }

    @Override
    public QueryAiReportAppVo QueryAiReportApp(QueryAiReportAppDto queryAiReportAppDto) throws ServiceException {
        // 设置分页参数
        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(queryAiReportAppDto.getPage() - 1);
        pageArgument.setRows(queryAiReportAppDto.getSize());

        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", queryAiReportAppDto.getCompanyId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", queryAiReportAppDto.getCompanyId()), ScoreMode.None));
        boolQueryBuilder.must(should);

        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + queryAiReportAppDto.getCompanyId());
        if(CollectionUtils.isEmpty(members)) {
            appSearchService.aggsSameName(queryAiReportAppDto.getCompanyId());
            members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + queryAiReportAppDto.getCompanyId());
        }
        if(!CollectionUtils.isEmpty(members)) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }
        if (StringUtils.isNotEmpty(queryAiReportAppDto.getAppType())){
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", queryAiReportAppDto.getAppType()));
        }

        // 修复方式：使用 nestedQuery 查询 nested 字段中的任意内容
        boolQueryBuilder.must(QueryBuilders.nestedQuery("category_list",
                QueryBuilders.existsQuery("category_list.id"), ScoreMode.None));
        // 如果指定了行业名称，则添加行业筛选条件
        if (StringUtils.isNotEmpty(queryAiReportAppDto.getIndustryId())) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery("category_list",
                    QueryBuilders.termQuery("category_list.id", queryAiReportAppDto.getIndustryId()), ScoreMode.None));
        }

        if (StringUtils.isNotEmpty(queryAiReportAppDto.getAppName())) {
            boolQueryBuilder.must(QueryBuilders.wildcardQuery("name.keyword", "*" + queryAiReportAppDto.getAppName() + "*"));
        }
        // 查询中增加基于name进行去重的查询条件
        // 构建搜索查询
        NativeSearchQueryBuilder searchQueryBuilder = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(new org.elasticsearch.search.sort.FieldSortBuilder("all_channel_down_total")
                        .order(org.elasticsearch.search.sort.SortOrder.DESC))
                .withTrackTotalHits(true)
                .withCollapseField("name.keyword");

        // 执行查询
        NativeSearchQuery searchQuery = searchQueryBuilder.build();
        PageList pageList = appSearchService.pageQuery(searchQuery, pageArgument, EsAppInfo.class);

        // 处理查询结果
        List<EsAppInfo> appList = pageList.getList();
        if(CollectionUtils.isEmpty(appList)){
            log.info("查询生成ai报告应用的企业没有查询到数据{}", queryAiReportAppDto.getCompanyId());
            QueryAiReportAppVo result = new QueryAiReportAppVo();
            result.setTotal(pageList.getTotal());
            return result;
        }

        // 获取appList中的id
        Set<String> appIds = appList.stream().map(EsAppInfo::getId).collect(Collectors.toSet());


        List<EsAppLifeIndex> esAppLifeIndexList = queryEsAppInfoByAppIds(appIds);
        // 根据 esAppLifeIndexList 使用名称做转map
        Map<String, EsAppLifeIndex> esAppLifeIndexMap = CollectionUtils.isEmpty(esAppLifeIndexList) ? new HashMap<>() : esAppLifeIndexList.stream().collect(Collectors.toMap(EsAppLifeIndex::getName, v -> v, (k1, k2) -> k1));

        List<AIReportAppInfo> appInfoList = appList.stream().map(app ->
                AIReportAppInfo.builder()
                        .appId(app.getId())
                        .appName(app.getName())
                        .appType(app.getAppType())
                        .publishTime(dateFormatConvert1(app.getFirstPublishTime()))
                        .updateTime(dateFormatConvert1(app.getLatestVersionLastPublishTime()))
                        .download(Objects.isNull(app.getAllChannelDownTotal()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(app.getAllChannelDownTotal()),false))
                        .logoPath(app.getLogoPath())
                        .suspectedToBe(esAppLifeIndexMap.containsKey(app.getName()) ? esAppLifeIndexMap.get(app.getName()).getSuspectedToBe() : false)
                        .build()
        ).collect(Collectors.toList());
        // 构建返回结果
        QueryAiReportAppVo result = new QueryAiReportAppVo();
        result.setTotal(pageList.getTotal());
        result.setApps(appInfoList);

        return result;
    }

    private List<EsAppLifeIndex> queryEsAppInfoByAppIds(Set<String> ids) {
        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", ids));
        // 设置在架的条件
        boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));
        // 执行查询
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                // 设置过滤条件只查询name,logpath
                .withSourceFilter(new FetchSourceFilter(new String[]{"name", "logo_path","latest_version_last_publish_time","first_publish_time","all_channel_down_total","suspected_to_be"}, null))
                .build();
        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        List<SearchHit<EsAppLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }



    /**
     * 查询指定行业中排除特定企业后的用户规模前3的应用
     *
     * @param industryId   行业ID，用于筛选该行业的应用
     * @param enterpriseId 企业ID，排除该企业相关的应用（包括businessSubjectId或developSubjectId等于该值的应用）
     * @return 指定行业中用户规模前3且不属于指定企业ID的应用列表
     */
    private List<EsAppLifeAiIndex> queryEsAppLifeAiIndexByIndustryTopThree(String industryId, String enterpriseId,String appType) throws ServiceException {
        // 构建查询条件：匹配指定行业但排除指定企业ID的应用
        QueryBuilder queryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", appType))
                .must(QueryBuilders.termQuery("economy_industry_info.industry_second_id", industryId))
                .mustNot(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", enterpriseId), ScoreMode.None))
                .mustNot(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", enterpriseId), ScoreMode.None));

        // 执行查询并按 user_scale 降序排序，限制返回结果为前3条记录
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(queryBuilder)
                .withPageable(org.springframework.data.domain.PageRequest.of(0, 3))
                .withSort(new org.elasticsearch.search.sort.FieldSortBuilder("user_scale").order(org.elasticsearch.search.sort.SortOrder.DESC))
                .build();

        super.queryForListData(searchQuery, EsAppLifeAiIndex.class);

        return super.queryForListData(searchQuery, EsAppLifeAiIndex.class);
    }

    /**
     * 获取行业维度的信息
     *
     * @param esAppLifeAiIndexList
     * @return
     * @throws IOException
     */
    private List<CompetitiveLandscape> buildCompetitiveLandscapeDtoList(List<EsAppLifeAiIndex> esAppLifeAiIndexList) throws IOException {
        // 构建结果列表
        List<CompetitiveLandscape> competitiveLandscapeDtoList = new ArrayList<>();
        for (EsAppLifeAiIndex esAppLifeAiIndex : esAppLifeAiIndexList) {
            String industryId = esAppLifeAiIndex.getEconomyIndustryInfo().getIndustrySecondId();

            CompetitiveLandscape competitiveLandscapeDto = new CompetitiveLandscape();
            List<CompetitiveLandscapeIndex> competitorsApps = new ArrayList<>();
            // 构建应用下载量数据
            CompetitiveLandscapeIndex userScaleDto = buildCompetitiveLandscapeDto("user_scale",industryId , BigDecimal.valueOf(esAppLifeAiIndex.getUserScale()),false);
            // 市场占有率数据
            CompetitiveLandscapeIndex marketShareDto = buildCompetitiveLandscapeDto("market_share", industryId, BigDecimal.valueOf(esAppLifeAiIndex.getMarketShare()),true);
            // 竞争力数据
            CompetitiveLandscapeIndex competitivenessDto = buildCompetitiveLandscapeDto("competitiveness", industryId, BigDecimal.valueOf(esAppLifeAiIndex.getCompetitiveness()),false);
            // 曝光数据
            CompetitiveLandscapeIndex popularityDto = buildCompetitiveLandscapeDto("popularity", industryId, BigDecimal.valueOf(esAppLifeAiIndex.getPopularity()),false);
            // 应用口碑数据
            CompetitiveLandscapeIndex appKouweiDto = buildCompetitiveLandscapeDto("app_kouwei", industryId, BigDecimal.valueOf(esAppLifeAiIndex.getAppKouwei()),false);
            // 用户增长速度数据
            CompetitiveLandscapeIndex userGrowthSpeedDto = buildCompetitiveLandscapeDto("user_growth_speed", industryId, BigDecimal.valueOf(esAppLifeAiIndex.getUserGrowthSpeed()),true);
            competitorsApps.add(userScaleDto);
            competitorsApps.add(marketShareDto);
            competitorsApps.add(competitivenessDto);
            competitorsApps.add(popularityDto);
            competitorsApps.add(appKouweiDto);
            competitorsApps.add(userGrowthSpeedDto);
            competitiveLandscapeDto.setAnalysisApp(competitorsApps);
            competitiveLandscapeDto.setAppName(esAppLifeAiIndex.getName());
            competitiveLandscapeDto.setAppType(esAppLifeAiIndex.getAppType());
            competitiveLandscapeDto.setClassifyName(esAppLifeAiIndex.getEconomyIndustryInfo().getIndustrySecondName());
            competitiveLandscapeDtoList.add(competitiveLandscapeDto);
        }
        return competitiveLandscapeDtoList;
    }

    /**
     * 构建竞争性 landscape 数据
     *
     * @param registerKey
     * @param industryId
     * @param value
     * @return
     * @throws IOException
     */
    private CompetitiveLandscapeIndex buildCompetitiveLandscapeDto(String registerKey, String industryId, BigDecimal value,boolean multiplication) throws IOException {
        //判断值是否为0
        BigDecimal rank = BigDecimal.ZERO;
        if (!isZero(value)){
            //获取排名
            rank = esCommonQueryService.calculateRankSelectIndustry(industryId,
                    registerKey, value, registerKey, "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsAppInfoConstant.FILED_APP_AI_LIFE_INDEX, Boolean.TRUE);
        }
        //获取均值
        BigDecimal avg = esCommonQueryService.countIndustryAverage(industryId, EsAppInfoConstant.FILED_APP_AI_LIFE_INDEX, registerKey,6);

        String stringAvg;
        if ("user_scale".equals(registerKey)){
            //先去除小数点
            stringAvg = formatBigDecimalWithUnit(avg.setScale(0, RoundingMode.HALF_UP),multiplication);
        }else {
            stringAvg = formatBigDecimalWithUnit(avg,multiplication);
        }
        //保留两位小数
        rank = rank.setScale(2, RoundingMode.HALF_UP);
        String rankString = "优于" + rank + "%的同类";
        return CompetitiveLandscapeIndex.builder()
                .indexNum(formatBigDecimalWithUnit(value,multiplication))
                .indexName(Objects.requireNonNull(AiIndex.getByValue(registerKey)).getName())
                .industryAvg(stringAvg)
                .industryRank(rankString)
                .build();
    }


    /**
     * 构建市场规模数据
     *
     * @param esAppLifeAiIndexList
     * @return
     */
    public List<MarketSizeData> buildMarketSizeData(List<EsAppLifeAiIndex> esAppLifeAiIndexList,String appType,String enterpriseId) {
        //获取上上月的年份跟月份
        LocalDate date = LocalDate.now().minusMonths(2);
        int lastYear = date.getYear();
        int lastMonth = date.getMonthValue();
        //将行业转为map，保留行业唯一性
        Map<String, String> industryMap =
                esAppLifeAiIndexList.stream()
                        .map(EsAppLifeAiIndex::getEconomyIndustryInfo)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toMap(
                                EconomyIndustryEntity::getIndustrySecondId,
                                EconomyIndustryEntity::getIndustrySecondName,
                                (v1, v2) -> v1
                        ));
        List<MarketSizeData> marketSizeDataList = new ArrayList<>();
        for (Map.Entry<String, String> entry : industryMap.entrySet()) {
            String industryId = entry.getKey();
            String industryName = entry.getValue();
            MarketSizeData marketSizeData = new MarketSizeData();
            marketSizeData.setClassifyName(industryName);
            marketSizeData.setAppType(appType);
            //只有安卓应用存在下载量
            if ("1".equals(appType)){
                //获取行业内总下载量
                BigDecimal allIndustryTotalDownloadCount = esUtil.queryIndustryAggregation(industryId, "all_channel_down_total", false, null);
                marketSizeData.setIndustryAppTotalDownloadNum(Objects.isNull(allIndustryTotalDownloadCount) ? null : formatBigDecimalWithUnit(allIndustryTotalDownloadCount,false));
                // 行业内上上月总下载量
                Long lastAllIndustryTotalDownloadCount =  appDownloadMonthDetailMapper.getIndustryDownload(industryId,lastYear,lastMonth);
                // 设置行业月平均增长率  单月增长率=（上月总下载量-上上月下载量）/上上月下载量
                BigDecimal monthlyAverageGrowthRate = BigDecimal.ZERO;
                if (lastAllIndustryTotalDownloadCount != null && lastAllIndustryTotalDownloadCount != 0 ) {
                    BigDecimal last = BigDecimal.valueOf(lastAllIndustryTotalDownloadCount);
                    BigDecimal diff = allIndustryTotalDownloadCount.subtract(last);
                    monthlyAverageGrowthRate = diff.divide(last, 4, RoundingMode.HALF_UP);
                }
                marketSizeData.setMonthlyAverageGrowthRate(formatBigDecimalWithUnit(monthlyAverageGrowthRate,true));
            }

            LocalDate today = LocalDate.now();
            int currentMonth = today.getMonth().getValue();
            int year = today.getYear();
            int lastMonth1 = currentMonth > 1 ? currentMonth - 1 : 12;
            int oldYear1 = currentMonth > 1 ? year : year - 1;

            //行业内的企业数量  先查询应用查企业索引
            EsCompanyLifeIndex esCompanyLifeIndex = esUtil.queryCompany(enterpriseId);
            int dateMonth = lastMonth1;
            if (null != esCompanyLifeIndex.getDataMonth()){
                dateMonth = esCompanyLifeIndex.getDataMonth();
            }
            long industryCompanyNum = esUtil.countAppIndustryCompanyNum(industryId,appType,dateMonth);
            marketSizeData.setIndustryCompanyNum(formatBigDecimalWithUnit(BigDecimal.valueOf(industryCompanyNum),false));

            // 行业内应用的数量
            QueryWrapper<IndustryMonthNumberAssets> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda()
                    .eq(IndustryMonthNumberAssets::getIndustryId, industryId)
                    .eq(IndustryMonthNumberAssets::getAppType, appType)
                    .eq(IndustryMonthNumberAssets::getYear, oldYear1)
                    .eq(IndustryMonthNumberAssets::getMonth, lastMonth1)
                    .last("limit 1");
            IndustryMonthNumberAssets industryMonthNumberAssets = industryMonthNumberAssetsMapper.selectOne(queryWrapper);
            if (null != industryMonthNumberAssets && null != industryMonthNumberAssets.getIndustryAssetsCount()){
                marketSizeData.setIndustryAppNumber(formatBigDecimalWithUnit(BigDecimal.valueOf(industryMonthNumberAssets.getIndustryAssetsCount()),false));
            }else {
                marketSizeData.setIndustryAppNumber("0");
            }
            marketSizeDataList.add(marketSizeData);
        }
        return marketSizeDataList;
    }


    /***
     * 构建企业基础信息
     * @param esCompanyInfo
     * @return
     * @throws Exception
     */
    public EnterpriseBaseInfo buildEnterpriseBaseInfo(EsCompanyInfo esCompanyInfo) throws Exception {
        log.info("构建企业信息了 {}",JSON.toJSONString(esCompanyInfo));
        // 获取 esCompanyInfo.getRegistrationCapital() 在行业中的平均值
        /*BigDecimal userScaleAverage = null;
        if(Objects.nonNull(esCompanyInfo.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esCompanyInfo.getEconomyIndustryInfo().getIndustrySecondId())){
            userScaleAverage = esCommonAvgService.countIndustryAverage(esCompanyInfo.getEconomyIndustryInfo().getIndustrySecondId(),"zy_masp_company_index", "registration_capital");
        }*/

        return EnterpriseBaseInfo.builder()
                .legalPerson(esCompanyInfo.getLegalPerson())
                .registrationDate(esCompanyInfo.getRegistrationDate())
                .registrationCapital(esCompanyInfo.getRegistrationCapital())
                .enterpriseName(esCompanyInfo.getName())
                //.registrationCapitalAvg(esCompanyInfo.getRegistrationCapital())
                .enterpriseNature(convertEnterpriseNature(esCompanyInfo.getExistStatus()))
                .build();
    }


    /**
     * 构建数字扩张力
     *
     * @param companyName
     * @param companyName
     * @param companyVariousIndicatorsVo
     * @return
     * @throws Exception
     */
    public CompanyEdviData buildExpansionForce(String companyName, CompanyVariousIndicatorsVo companyVariousIndicatorsVo) throws Exception {
        TensionIndexDto tensionIndexDto = TensionIndexDto.builder()
                .companyName(companyName)
                .build();

        TensionIndexsVo tensionIndexsVo = companyLifeIndexService.getTensionIndexNew(tensionIndexDto);

        CompanyEdviData companyEdviData = CompanyEdviData.builder()
                // 设置扩张力
                .conclusion(companyVariousIndicatorsVo.getCompanyDigitalTensionConclusion())
                .radarScore(Objects.isNull(tensionIndexsVo.getTensionIndexAverage()) ? null :tensionIndexsVo.getTensionIndexAverage().intValue())
                .build();
        if (CollectionUtils.isEmpty(tensionIndexsVo.getTensionIndexVos())) {
            // 打印没有数据的日志
            log.error("扩张力数据为空：{}", companyName);
            tensionIndexsVo.setTensionIndexVos(new ArrayList<>());
        }
        List<CompanyEdviIndexData> companyEdviIndexDataList = new ArrayList<>();
        for (TensionIndexVo tensionIndexVo : tensionIndexsVo.getTensionIndexVos()) {

            String rankStatus = Objects.isNull(tensionIndexVo.getIndustryRank()) ? null : "优于" + tensionIndexVo.getIndustryRank().doubleValue() + "%的同行";
            Boolean multiplication = Boolean.TRUE;
            if (tensionIndexVo.getIndexType().equals(IndexType.NUMBER_ASSETS_MATRIX_SCALE)){
                multiplication = Boolean.FALSE;
            }
            String companyIndex = Objects.isNull(tensionIndexVo.getEnterpriseIndex()) ? null : formatBigDecimalWithUnit(tensionIndexVo.getEnterpriseIndex(), multiplication);
            String industryAvg = Objects.isNull(tensionIndexVo.getIndustryAverage()) ? null : formatBigDecimalWithUnit(tensionIndexVo.getIndustryAverage(), multiplication);
            CompanyEdviIndexData companyEdviIndexData = CompanyEdviIndexData.builder()
                    .indexName(tensionIndexVo.getIndexType().getName())
                    .companyIndex(companyIndex)
                    .industryAvg(industryAvg)
                    .industryRank(rankStatus)
                    .rankLevel(Objects.isNull(tensionIndexVo.getIndustryRank()) ? null :RankLevelEnum.evaluatePerformance(tensionIndexVo.getIndustryRank().doubleValue()).getName())
                    .build();
            companyEdviIndexDataList.add(companyEdviIndexData);
        }
        companyEdviData.setCompanyEdviIndexDataList(companyEdviIndexDataList);
        return companyEdviData;
    }

    /**
     * 计算 风险指数
     */
    public CompanyEdviData buildCalculateAppRisk(String enterpriseId, CompanyVariousIndicatorsVo companyVariousIndicatorsVo) throws ServiceException, ParseException {
        Map<String, Object> calculateAppRiskMap = entDigRiskService.calculateCompanyMetrics(enterpriseId);
        Object radarChartMetrics = calculateAppRiskMap.get("radarChartMetrics");
        JSONObject radarChartMetricsJson = JSON.parseObject(JSON.toJSONString(radarChartMetrics));
        BigDecimal radarScore = radarChartMetricsJson.getBigDecimal("totalScore");
        // 把radarChartMetrics转成map
        CompanyEdviData companyEdviData = CompanyEdviData.builder()
                // 设置扩张力
                .conclusion(companyVariousIndicatorsVo.getCompanyDigitalTensionConclusion())
                .radarScore(Objects.isNull(radarScore) ? null : radarScore.intValue())
                .build();

        List<UnifiedMetricResponseVo> metricList = JSON.parseArray(JSON.toJSONString(calculateAppRiskMap.get("list")), UnifiedMetricResponseVo.class);

        List<CompanyEdviIndexData> companyEdviIndexDataList = new ArrayList<>();
        if (CollectionUtils.isEmpty(metricList)) {
            // 打印没有数据的日志
            log.error("风险数据为空：{}", enterpriseId);
            metricList = new ArrayList<>();
        }
        for (UnifiedMetricResponseVo metric : metricList) {
            if ("负面评价占比".equals(metric.getName())){
                continue;
            }
            //保留两位小数
            String rankStatus = Objects.isNull(metric.getAttr3()) ? null : "优于" + BigDecimal.valueOf(metric.getAttr3()).setScale(2, RoundingMode.HALF_UP) + "%的同行";
            Boolean multiplication = Boolean.FALSE;
            if ("3".equals(metric.getId())){
                multiplication = Boolean.TRUE;
            }
            CompanyEdviIndexData companyEdviIndexData = CompanyEdviIndexData.builder()
                    .indexName(metric.getName())
                    .companyIndex(Objects.isNull(metric.getAttr1()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(metric.getAttr1()),multiplication))
                    .industryAvg(Objects.isNull(metric.getAttr2()) ? null : formatBigDecimalWithUnit(metric.getAttr2(),multiplication))
                    .industryRank(rankStatus)
                    .rankLevel(Objects.isNull(metric.getAttr3()) ? null : RankLevelEnum.evaluatePerformance(metric.getAttr3()).getName())
                    .build();
            companyEdviIndexDataList.add(companyEdviIndexData);
        }
        companyEdviData.setCompanyEdviIndexDataList(companyEdviIndexDataList);
        return companyEdviData;
    }

    /**
     * 企业数字生命力 指标的构建
     *
     * @param enterpriseId
     * @param companyVariousIndicatorsVo
     * @return
     * @throws Exception
     */
    public CompanyEdviData buildEnterpriseDigitalLife(String enterpriseId, CompanyVariousIndicatorsVo companyVariousIndicatorsVo) throws Exception {
        CompanyDetailDto companyDetailDto = CompanyDetailDto.builder()
                .companyInfoId(enterpriseId)
                .build();

        CompanyEdviRadarSetVo companyEdviRadarSetVo = iEdviRadarChartService.getEdviAccountInfo(companyDetailDto);

        // 把radarChartMetrics转成map
        CompanyEdviData companyEdviData = CompanyEdviData.builder()
                // 设置扩张力
                .conclusion(companyVariousIndicatorsVo.getCompanyDigitalTensionConclusion())
                .radarScore(Objects.isNull(companyEdviRadarSetVo.getCompanyEdviRadarChartVo()) ? null : companyEdviRadarSetVo.getCompanyEdviRadarChartVo().getRadarScore())
                .build();
        List<CompanyEdviTableVo> companyEdviTableVoList = companyEdviRadarSetVo.getCompanyEdviTableVoList();
        if (CollectionUtils.isEmpty(companyEdviTableVoList)) {
            // // 打印没有数据的日志
            log.error("企业数字生命力数据为空：{}", enterpriseId);
            companyEdviTableVoList = new ArrayList<>();
        }
        List<CompanyEdviIndexData> companyEdviIndexDataList = new ArrayList<>();
        for (CompanyEdviTableVo companyEdviTableVo : companyEdviTableVoList) {
            Boolean multiplication = Boolean.FALSE;
            if("数字资产存活率".equals(companyEdviTableVo.getIndexName())){
                multiplication = Boolean.TRUE;
            }
            if(Objects.isNull(companyEdviTableVo.getRankLevel())){
                companyEdviTableVo.setRankLevel(RankLevelEnum.NODATA);
            }
            CompanyEdviIndexData companyEdviIndexData = CompanyEdviIndexData.builder()
                    .indexName(companyEdviTableVo.getIndexName())
                    .companyIndex(Objects.isNull(companyEdviTableVo.getCompanyIndexValue()) ? null : formatBigDecimalWithUnit(BigDecimal.valueOf(companyEdviTableVo.getCompanyIndexValue()),multiplication))
                    .industryAvg(Objects.isNull(companyEdviTableVo.getIndustryAvg()) ? null : formatBigDecimalWithUnit(companyEdviTableVo.getIndustryAvg(),multiplication))
                    .industryRank(companyEdviTableVo.getIndustryRank())
                    .rankLevel(companyEdviTableVo.getRankLevel().getName())
                    .build();
            companyEdviIndexDataList.add(companyEdviIndexData);
        }
        companyEdviData.setCompanyEdviIndexDataList(companyEdviIndexDataList);
        return companyEdviData;
    }

    public CompanyEdviData buildInfluenceInfoVo(String enterpriseId, String companyName, CompanyVariousIndicatorsVo companyVariousIndicatorsVo) throws Exception {
        InfluenceDto influenceDto = InfluenceDto.builder()
                .companyId(enterpriseId)
                .companyName(companyName)
                .build();
        InfluenceInfoVo influenceInfoVo = companyLifeIndexService.getInfluenceIndex(influenceDto);
        CompanyEdviData companyEdviData = CompanyEdviData.builder()
                .conclusion(companyVariousIndicatorsVo.getCompanyDigitalTensionConclusion())
                .radarScore(Objects.isNull(influenceInfoVo.getInfluenceIndexDivide()) ? null :influenceInfoVo.getInfluenceIndexDivide().intValue())
                .build();
        List<InfluenceVo> influenceVos = influenceInfoVo.getInfluenceVos();
        if (CollectionUtils.isEmpty(influenceVos)) {
            influenceVos = new ArrayList<>();
        }
        List<CompanyEdviIndexData> companyEdviIndexDataList = new ArrayList<>();
        for (InfluenceVo influenceVo : influenceVos) {
            if(Objects.isNull(influenceVo.getIndustryRanking())){
                influenceVo.setIndustryRanking(BigDecimal.ZERO);
            }
            //保留两位小数
            String rankStatus = "优于" + influenceVo.getIndustryRanking().setScale(2, RoundingMode.HALF_UP) + "%的同行";
            // 把 influenceVo.getInfluenceIndex()是object 转成 BigDecimal
            BigDecimal influenceIndex = null;
            if (influenceVo.getInfluenceIndex() != null) {
                if (influenceVo.getInfluenceIndex() instanceof BigDecimal) {
                    influenceIndex = (BigDecimal) influenceVo.getInfluenceIndex();
                } else if (influenceVo.getInfluenceIndex() instanceof Number) {
                    influenceIndex = BigDecimal.valueOf(((Number) influenceVo.getInfluenceIndex()).doubleValue());
                } else {
                    influenceIndex = new BigDecimal(influenceVo.getInfluenceIndex().toString());
                }
            }

            CompanyEdviIndexData companyEdviIndexData = CompanyEdviIndexData.builder()
                    .indexName(influenceVo.getInfluenceType().getName())
                    .companyIndex(Objects.isNull(influenceIndex) ? null : formatBigDecimalWithUnit(influenceIndex,Boolean.FALSE))
                    .industryAvg(Objects.isNull(influenceVo.getIndustryAverage()) ? null : formatBigDecimalWithUnit(influenceVo.getIndustryAverage(),Boolean.FALSE))
                    .industryRank(rankStatus)
                    .rankLevel(Objects.isNull(influenceVo.getIndustryRanking()) ? null : RankLevelEnum.evaluatePerformance(influenceVo.getIndustryRanking().doubleValue()).getName()).build();
            companyEdviIndexDataList.add(companyEdviIndexData);
        }
        companyEdviData.setCompanyEdviIndexDataList(companyEdviIndexDataList);
        return companyEdviData;
    }

    public String convertEnterpriseNature(String nature){
        if(StringUtils.isEmpty( nature)){
            return null;
        }
        // 存续状态(1-存续,2-在业,3-吊销,4-注销,5-迁入,6-迁出,7-停业,8-清算,9-其他) 使用switch进行转换
        switch (nature) {
            case "1":
                return "存续";
            case "2":
                return "在业";
            case "3":
                return "吊销";
            case "4":
                return "注销";
            case "5":
                return "迁入";
            case "6":
                return "迁出";
            case "7":
                return "停业";
            case "8":
                return "清算";
            case "9":
                return "其他";
            default:
                return "未知";
        }
    }

    /**
     * 将BigDecimal数值转换为带单位的字符串表示
     * - 超过1万亿时，使用"万亿"单位
     * - 超过1亿时，使用"亿"单位
     * - 超过1万时，使用"万"单位
     *
     * @param value 需要转换的数值
     * @return 带单位的字符串表示
     */
    public String formatBigDecimalWithUnit(BigDecimal value,Boolean multiplication) {
        if (value == null) {
            return multiplication ? "0%": "0";
        }
        if (value.compareTo(BigDecimal.ZERO) > 0 && value.compareTo(new BigDecimal("0.01")) < 0) {
            return multiplication ? "0.01%": "0.01";
        }

        // 定义各个单位的阈值
        BigDecimal wan = new BigDecimal("10000");
        BigDecimal yi = new BigDecimal("100000000");
        BigDecimal trillion = new BigDecimal("1000000000000");

        // 使用绝对值进行比较
        BigDecimal absValue = value.abs();

        if (absValue.compareTo(trillion) >= 0) {
            // 超过1万亿，使用万亿单位
            BigDecimal result = absValue.divide(trillion, 2, RoundingMode.HALF_UP);
            return result.stripTrailingZeros().toPlainString() + "万亿";
        } else if (absValue.compareTo(yi) >= 0) {
            // 超过1亿，使用亿单位
            BigDecimal result = absValue.divide(yi, 2, RoundingMode.HALF_UP);
            return result.stripTrailingZeros().toPlainString() + "亿";
        } else if (absValue.compareTo(wan) >= 0) {
            // 超过1万，使用万单位
            BigDecimal result = absValue.divide(wan, 2, RoundingMode.HALF_UP);
            return result.stripTrailingZeros().toPlainString() + "万";
        } else {
            // 小于1万，直接返回原数值（去除末尾的0）
            if(multiplication){
                return absValue
                        .setScale(2, RoundingMode.HALF_UP)
                        .stripTrailingZeros()
                        .toPlainString() + "%";
            }
            // 有小数，保留2位小数返回
            if (value.stripTrailingZeros().scale() > 0) {
                return absValue
                        .setScale(2, RoundingMode.HALF_UP)
                        .stripTrailingZeros()
                        .toPlainString();
            }
            return absValue.stripTrailingZeros().toPlainString();
        }
    }

    private boolean isZero(Object value) {
        if (value == null) {
            return true;
        }

        if (value instanceof Number) {
            return new BigDecimal(value.toString()).compareTo(BigDecimal.ZERO) == 0;
        }

        if (value instanceof String) {
            try {
                return new BigDecimal((String) value).compareTo(BigDecimal.ZERO) == 0;
            } catch (Exception e) {
                return false;
            }
        }

        return false;
    }

}
