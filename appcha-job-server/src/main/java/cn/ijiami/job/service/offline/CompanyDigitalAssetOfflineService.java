package cn.ijiami.job.service.offline;

import cn.hutool.core.convert.Convert;
import cn.ijiami.job.constant.EsFieldConstant;
import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.entity.armp.category.Category;
import cn.ijiami.job.entity.doris.AppDownloadMonthDetail;
import cn.ijiami.job.entity.doris.AppMonthNumberAssetsLifetime;
import cn.ijiami.job.entity.doris.IndustryMonthNumberAssets;
import cn.ijiami.job.entity.doris.IndustryMonthSearchIndex;
import cn.ijiami.job.entity.statistics.AppEveMonthIndexInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import cn.ijiami.job.mapper.*;
import cn.ijiami.job.mapper.armp.category.CategoryMapper;
import cn.ijiami.job.util.CalculateUtils;
import cn.ijiami.job.util.DateTimeUtils;
import cn.ijiami.job.writer.DorisJdbcWriter;
import cn.ijiami.job.writer.EsWriter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.elasticsearch.search.aggregations.metrics.SumAggregationBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchScrollHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2025-8-26 15:55
 *
 * 企业数字资产离线任务
 */

@Service
public class CompanyDigitalAssetOfflineService {

    private static final Logger logger = LoggerFactory.getLogger(CompanyDigitalAssetOfflineService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private EsWriter esWriter;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    @Autowired
    private  CommonQueryService commonQueryService;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private IndustryMonthSearchIndexMapper industryMonthSearchIndexMapper;

    @Autowired
    private IndustryMonthNumberAssetsMapper industryMonthNumberAssetsMapper;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private AppMonthSearchIndexMapper appMonthSearchIndexMapper;

    @Autowired
    private AppMonthNumberAssetsLifetimeMapper appMonthNumberAssetsLifetimeMapper;

    private final ExecutorService executorService;

    public CompanyDigitalAssetOfflineService(ExecutorService executorService) {
        this.executorService = executorService;
    }


    /**
     * 离线计算行业下资产数   对应企业数字资产模块
     */
    public void industryNumberAssetsCount(List<String> industryIdList) throws Exception {
        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();
        int year = localDate.getYear();
        QueryWrapper<Category> queryWrapper = new QueryWrapper<Category>();
        if (!CollectionUtils.isEmpty(industryIdList)){
            queryWrapper.in("id",industryIdList);
        }
        List<Category> industryInfoList = categoryMapper.selectList(queryWrapper);
        if(CollectionUtils.isEmpty(industryInfoList)){
            return;
        }
        logger.info("查询出来功能数" + industryInfoList.size());
        List<IndustryMonthNumberAssets> industryMonthNumberAssetsList = new ArrayList<>();
        for (Category industryInfo : industryInfoList) {
            Long androidCount = commonQueryService.selectIndustryAppCount(industryInfo.getId(), "1");
            Long iosCount = commonQueryService.selectIndustryAppCount(industryInfo.getId(), "2");
            Long pubCount = commonQueryService.selectIndustryAppCount(industryInfo.getId(), "3");
            Long miniCount = commonQueryService.selectIndustryAppCount(industryInfo.getId(), "4");

            QueryWrapper<IndustryMonthSearchIndex> qw = new QueryWrapper<IndustryMonthSearchIndex>();
            qw.eq("armp_industry_id", industryInfo.getId());
            qw.eq("platform_type", 2);
            if (month > 1) {
                qw.eq("month", month - 1);
                qw.eq("year", year);
            } else {
                qw.eq("month", 12);
                qw.eq("year", year - 1);
            }
            IndustryMonthSearchIndex industryMonthSearchIndex = industryMonthSearchIndexMapper.selectOne(qw);
            QueryWrapper<IndustryMonthNumberAssets> monthNumberAssetsQueryWrapper = new QueryWrapper<>();
            monthNumberAssetsQueryWrapper.eq("industry_id",industryInfo.getId());
            if (month > 1) {
                monthNumberAssetsQueryWrapper.eq("month", month - 1);
                monthNumberAssetsQueryWrapper.eq("year", year);
            } else {
                monthNumberAssetsQueryWrapper.eq("month", 12);
                monthNumberAssetsQueryWrapper.eq("year", year - 1);
            }
            List<IndustryMonthNumberAssets> monthNumberAssetsList = industryMonthNumberAssetsMapper.selectList(monthNumberAssetsQueryWrapper);
            for (int i = 1; i < 5; i++) {
                IndustryMonthNumberAssets industryMonthNumberAssets = new IndustryMonthNumberAssets();
                industryMonthNumberAssets.setAppType(String.valueOf(i));
                industryMonthNumberAssets.setIndustryId(industryInfo.getId());
                industryMonthNumberAssets.setIndustryName(industryInfo.getName());
                if(!CollectionUtils.isEmpty(monthNumberAssetsList)){
                    for(IndustryMonthNumberAssets monthNumberAssets : monthNumberAssetsList){
                        if(monthNumberAssets.getAppType().equals(String.valueOf(i))){
                            industryMonthNumberAssets.setIsIndustrySuccess(monthNumberAssets.getIsIndustrySuccess());
                            break;
                        }
                    }
                }else{
                    industryMonthNumberAssets.setIsIndustrySuccess(0);
                }
                if (i == 1) {
                    industryMonthNumberAssets.setIndustryAssetsCount(Integer.parseInt(String.valueOf(androidCount)));
                } else if (i == 2) {
                    industryMonthNumberAssets.setIndustryAssetsCount(Integer.parseInt(String.valueOf(iosCount)));
                } else if (i == 3) {
                    industryMonthNumberAssets.setIndustryAssetsCount(Integer.parseInt(String.valueOf(pubCount)));
                } else if (i == 4) {
                    industryMonthNumberAssets.setIndustryAssetsCount(Integer.parseInt(String.valueOf(miniCount)));
                }

                if (industryMonthSearchIndex != null) {
                    industryMonthNumberAssets.setIndustrySearchCount(industryMonthSearchIndex.getValue());
                } else {
                    QueryWrapper<IndustryMonthSearchIndex> queryWrapper3 = new QueryWrapper<IndustryMonthSearchIndex>();
                    queryWrapper3.eq("armp_industry_id", industryInfo.getId());
                    queryWrapper3.eq("platform_type", 2);
                    queryWrapper3.orderByDesc("year").orderByDesc("month");
                    queryWrapper3.last("limit 1");
                    IndustryMonthSearchIndex monthSearchIndex = industryMonthSearchIndexMapper.selectOne(queryWrapper3);
                    //行业完全没有搜索指数,则上月搜索指数标准得分=0
                    if(null != monthSearchIndex) {
                        industryMonthNumberAssets.setIndustrySearchCount(monthSearchIndex.getValue());
                    }else {
                        industryMonthNumberAssets.setIndustrySearchCount(0L);
                    }
                }

                BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
                // 新增应用在架的条件
                boolQuery.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
                SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
                boolQuery.must(QueryBuilders.nestedQuery(
                        "category_list", QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, industryInfo.getId()), ScoreMode.None));
                boolQuery.must(QueryBuilders.termQuery("app_type", i));
                searchRequest.source().query(boolQuery);
                SumAggregationBuilder aggregationBuilder = AggregationBuilders.sum("sum_download").field("all_channel_down_total");
                searchRequest.source().aggregation(aggregationBuilder);
                SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                Aggregations aggregations = searchResponse.getAggregations();
                Sum sumAggregation = aggregations.get("sum_download");
                if (sumAggregation != null) {
                    industryMonthNumberAssets.setIndustryDownloadCount(Convert.toLong(sumAggregation.getValue()));
                } else {
                    industryMonthNumberAssets.setIndustryDownloadCount(0L);
                }
                industryMonthNumberAssets.setMonth(month > 1 ? month - 1 : 12);
                industryMonthNumberAssets.setYear(month > 1 ? year : year - 1);
                industryMonthNumberAssetsList.add(industryMonthNumberAssets);
            }
        }
        logger.info("---" + industryMonthNumberAssetsList);
        logger.info("行业基础数据遍历完成，开始行业搜索指数遍历");
        //行业搜索指数上月的最小值
        Long minIndustrySearchCount = 0L;
        try {
            minIndustrySearchCount = industryMonthNumberAssetsList.stream().min(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustrySearchCount))
                    .get().getIndustrySearchCount();
        } catch (Exception e) {
            logger.error("无最小值");
        }
        //行业搜索指数上月的最大值
        Long maxIndustrySearchCount = 0L;
        try {
            maxIndustrySearchCount = industryMonthNumberAssetsList.stream().max(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustrySearchCount))
                    .get().getIndustrySearchCount();
        } catch (Exception e) {
        }
        Map<String, List<IndustryMonthNumberAssets>> groupingByMap = industryMonthNumberAssetsList.stream().collect(Collectors.groupingBy(temp -> temp.getAppType()));
        for (Map.Entry<String, List<IndustryMonthNumberAssets>> groupAssets : groupingByMap.entrySet()) {
            List<IndustryMonthNumberAssets> industryNumberAssets = groupAssets.getValue();
            //行业数字资产最小值
            Integer minIndustryAssetsCount = 0;
            Long minIndustryAssetsDownload = 0L;
            try {
                minIndustryAssetsCount = industryNumberAssets.stream().min(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustryAssetsCount))
                        .get().getIndustryAssetsCount();
                minIndustryAssetsDownload = industryNumberAssets.stream().min(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustryDownloadCount))
                        .get().getIndustryDownloadCount();
            } catch (Exception e) {
            }
            //行业数字资产最大值
            Integer maxIndustryAssetsCount = 0;
            Long maxIndustryAssetsDownload = 0L;
            try {
                maxIndustryAssetsCount = industryNumberAssets.stream().max(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustryAssetsCount))
                        .get().getIndustryAssetsCount();
                maxIndustryAssetsDownload = industryNumberAssets.stream().max(Comparator.comparingLong(IndustryMonthNumberAssets::getIndustryDownloadCount))
                        .get().getIndustryDownloadCount();
            } catch (Exception e) {
            }
            for (IndustryMonthNumberAssets industryMonthNumberAssets : industryNumberAssets) {
                //计算行业热度
                Double industrySearchScore = 0.0;
                if (maxIndustrySearchCount - minIndustrySearchCount > 0) {
                    BigDecimal industrySearchScoreResult = new BigDecimal(industryMonthNumberAssets.getIndustrySearchCount() - minIndustrySearchCount).divide(new BigDecimal(maxIndustrySearchCount - minIndustrySearchCount), 4, RoundingMode.HALF_UP);
                    industrySearchScore = industrySearchScoreResult.doubleValue() * 100;
                }
                Double industryAssetsScore = 0.0;
                if (maxIndustryAssetsCount - minIndustryAssetsCount > 0) {
                    BigDecimal industryAssetsScoreResult = new BigDecimal(industryMonthNumberAssets.getIndustryAssetsCount() - minIndustryAssetsCount).divide(new BigDecimal(maxIndustryAssetsCount - minIndustryAssetsCount), 4, RoundingMode.HALF_UP);
                    industryAssetsScore = industryAssetsScoreResult.doubleValue() * 100;
                }
                Double industryDownloadScore = 0.0;
                if (maxIndustryAssetsDownload - minIndustryAssetsDownload > 0) {
                    BigDecimal industryAssetsScoreResult = new BigDecimal(industryMonthNumberAssets.getIndustryDownloadCount() - minIndustryAssetsDownload).divide(new BigDecimal(maxIndustryAssetsDownload - minIndustryAssetsDownload), 4, RoundingMode.HALF_UP);
                    industryDownloadScore = industryAssetsScoreResult.doubleValue() * 100;
                }
                Double industryHotScore = industrySearchScore * 0.3 + industryAssetsScore * 0.3 + industryDownloadScore * 0.4;
                logger.info("行业id" + industryMonthNumberAssets.getIndustryId() + "行业热度" + industryHotScore);
                industryMonthNumberAssets.setIndustryHotScore(industryHotScore);
            }
            //行业热度排名
            industryNumberAssets = industryNumberAssets.stream().sorted(
                    Comparator.comparing(IndustryMonthNumberAssets::getIndustryHotScore).reversed()
                            .thenComparing(Comparator.comparing(IndustryMonthNumberAssets::getIndustryDownloadCount).reversed())).collect(Collectors.toList());

            for (int i = 0; i < industryNumberAssets.size(); i++) {
                IndustryMonthNumberAssets industryMonthNumberAssets = industryNumberAssets.get(i);
                if(industryMonthNumberAssets.getIndustryHotScore() != 0){
                    industryMonthNumberAssets.setIndustryHotRanking(i + 1);
                }
            }
            dorisJdbcWriter.batchInsert(industryNumberAssets);
        }
        industryMonthNumberAssetsList.clear();
    }


    /**
     * 离线计算行业下数字资产生命力
     * 如果传行业id，为增量任务
     * 不传行业id，为全量任务
     * @param categoryIdList 新行业二级行业id
     */
    public void industryNumberAssetsLifetimeStart(List<String> categoryIdList){
        int[] dateArray = getYearLastMonth();
        if (!CollectionUtils.isEmpty(categoryIdList)){
            industryNumberAssetsLifetime(categoryIdList, dateArray[0], dateArray[1],false);
        }else {
            QueryWrapper<Category> queryWrapper = new QueryWrapper<Category>();
            List<Category> industryInfoList = categoryMapper.selectList(queryWrapper);
            categoryIdList = industryInfoList.stream().map(category -> category.getId()).collect(Collectors.toList());
            logger.info("--------行业下数字资产生命力计算开始");
            industryNumberAssetsLifetime(categoryIdList, dateArray[0], dateArray[1],true);
            logger.info("--------行业下数字资产生命力计算结束");
        }
    }


    /**
     * 离线计算行业下数字资产生命力
     *
     * @param categoryIdList 新行业二级行业id
     * @param lastMonth        上个月的月份
     * @param year             年份
     * @param flag             是否更改 是否行业应用生命力已轮询完
     */
    private void industryNumberAssetsLifetime(List<String> categoryIdList, int lastMonth, int year,boolean flag) {
        for (int i = 1; i < 5; i++) {
            Integer appType = i;
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
            // 新增应用在架的条件
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
            boolQueryBuilder.must(QueryBuilders.termsQuery(
                    EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, categoryIdList));
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", i));
            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).withPageable(PageRequest.of(0, 50))
                    .build();
            try {
                SearchScrollHits<EsAppLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsAppLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX));
                int j = 0;
                while (scroll.hasSearchHits()) {
                    j++;
                    if (j % 10 == 0) {
                        logger.info("开始遍历第{}页", i);
                    }
                    // 获取当前页app的所有id
                    List<EsAppLifeIndex> collect = scroll.getSearchHits().stream()
                            .map(searchHit -> searchHit.getContent())
                            .collect(Collectors.toList());
                    //已经入库的id不再处理
                    for (EsAppLifeIndex esAppLifeIndex : collect) {
                        executorService.submit(() -> {
                            try {
                                // 触发任务
                                processAppId(esAppLifeIndex, appType, lastMonth, year);
                            } catch (Exception e) {
                                logger.error("", e);
                            }
                        });
                    }
                    //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                    scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(), 1000000, EsAppLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX));
                }
                List<String> scrollIdList = new ArrayList<>();
                scrollIdList.add(scroll.getScrollId());
                //及时释放es服务器资源
                elasticsearchRestTemplate.searchScrollClear(scrollIdList);
            } catch (Exception e) {
                e.printStackTrace();
            }
            if (flag){
                QueryWrapper queryWrapper1 = new QueryWrapper();
                queryWrapper1.in("industry_id", categoryIdList);
                queryWrapper1.eq("app_type", appType);
                queryWrapper1.eq("year", year);
                queryWrapper1.eq("month", lastMonth);
                List<IndustryMonthNumberAssets> industryMonthNumberAssetsList = industryMonthNumberAssetsMapper.selectList(queryWrapper1);
                if (!CollectionUtils.isEmpty(industryMonthNumberAssetsList)) {
                    for(IndustryMonthNumberAssets industryMonthNumberAssets : industryMonthNumberAssetsList){
                        industryMonthNumberAssets.setIsIndustrySuccess(1);
                    }
                    dorisJdbcWriter.batchInsert(industryMonthNumberAssetsList);
                }
            }
        }
    }

    /**
     * 应用生存力
     *
     * @param esAppLifeIndex
     * @param appType
     * @param month
     * @param year
     * @throws Exception
     */
    public void processAppId(EsAppLifeIndex esAppLifeIndex,Integer appType, Integer month, Integer year) throws Exception {
        String industryId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 生存力组成分数
        BigDecimal downloadScore = BigDecimal.ZERO;
        BigDecimal lifetimeScore = BigDecimal.ZERO;
        BigDecimal searchIndexScore = BigDecimal.ZERO;

        QueryWrapper<AppDownloadMonthDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", esAppLifeIndex.getId());
        queryWrapper.eq("industry_id",esAppLifeIndex.getEconomyIndustryInfo().getId());
        queryWrapper.eq("year", year);
        queryWrapper.eq("month", month);
        AppDownloadMonthDetail appDownloadMonthDetail = appDownloadMonthDetailMapper.selectOne(queryWrapper);
        if (null != appDownloadMonthDetail && 0 != appDownloadMonthDetail.getTotalDownloadCount()) {
            //根据行业查询app下载量最大值和最小值
            Map<String, Long> map = appDownloadMonthDetailMapper.findMaxAndMinByIndustryId(esAppLifeIndex.getEconomyIndustryInfo().getId(), year, month);
            downloadScore = BigDecimal.valueOf(CalculateUtils.calculateScore(appDownloadMonthDetail.getTotalDownloadCount(), map));
        }

        //2.获取存活时间并计算存活时间标准得分
        if (esAppLifeIndex.getNumberAssetsLifetime() != null) {
            Map<String, Long> numberAssetsLifetimMap = commonQueryService.getMaxAndMin1(esAppLifeIndex.getEconomyIndustryInfo().getId(), appType, "number_assets_lifetime");
            lifetimeScore = BigDecimal.valueOf(CalculateUtils.calculateScore(esAppLifeIndex.getNumberAssetsLifetime().longValue(), numberAssetsLifetimMap));
        }

        //3.获取搜索指数并计算搜索指数标准得分
        if (esAppLifeIndex.getAppSearchIndex() != null) {
            Map<String, Long> searchIndexMap = commonQueryService.getMaxAndMin1(esAppLifeIndex.getEconomyIndustryInfo().getId(), appType, "app_search_index");
            searchIndexScore = BigDecimal.valueOf(CalculateUtils.calculateScore(esAppLifeIndex.getAppSearchIndex(), searchIndexMap));
        }

        //4.计算生存力  单月生存力=下载量标准得分*95%+存活时间标准得分*0.05%+上月搜索指数标准得分*0.05%
        BigDecimal totalScore = downloadScore.multiply(BigDecimal.valueOf(0.9))
                .add(lifetimeScore.multiply(BigDecimal.valueOf(0.05)))
                .add(searchIndexScore.multiply(BigDecimal.valueOf(0.05)))
                .setScale(4, RoundingMode.HALF_UP);
        List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
        for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
            if (appEveMonthIndexInfo.getMonth().equals(month)) {
                appEveMonthIndexInfo.setEveMonthNumberAssetsLifetime(totalScore.doubleValue());
            }
        }
        //查询其余5个月doris数据写入app每月指标信息
        // 上上月往前 5 个月
        List<Integer> yearMonthList =  DateTimeUtils.getLastNMonths(-2, 5);
        //查询月数字资产生存力表
        QueryWrapper<AppMonthNumberAssetsLifetime> appMonthNumberAssetsLifetimeQueryWrapper = new QueryWrapper<>();
        appMonthNumberAssetsLifetimeQueryWrapper.eq("id", esAppLifeIndex.getId());
        appMonthNumberAssetsLifetimeQueryWrapper.inSql("year * 100 + month",
                yearMonthList.stream().map(String::valueOf).collect(Collectors.joining(",", "", "")));
        List<AppMonthNumberAssetsLifetime> appMonthNumberAssetsLifetimeList = appMonthNumberAssetsLifetimeMapper.selectList(appMonthNumberAssetsLifetimeQueryWrapper);
        //转map
        Map<Integer, AppMonthNumberAssetsLifetime> assetsLifetimeMap = new HashMap<>();
        if (appMonthNumberAssetsLifetimeList != null && !appMonthNumberAssetsLifetimeList.isEmpty()) {
            assetsLifetimeMap = appMonthNumberAssetsLifetimeList.stream()
                    .collect(Collectors.toMap(
                            AppMonthNumberAssetsLifetime::getMonth,
                            Function.identity(),
                            (existing, replacement) -> {
                                // 相同 month 时，随机取一条
                                return Math.random() < 0.5 ? existing : replacement;
                            }
                    ));
        }
        for (AppEveMonthIndexInfo info : appEveMonthIndexInfoList) {
            Integer month1 = info.getMonth();
            // 写入数字资产生存力表（如果存在）
            AppMonthNumberAssetsLifetime appMonthNumberAssetsLifetime = assetsLifetimeMap.get(month1);
            if (appMonthNumberAssetsLifetime != null) {
                info.setEveMonthNumberAssetsLifetime(appMonthNumberAssetsLifetime.getNumberAssetsLifetime().doubleValue());
            }
        }
        EsAppLifeIndex updateResult = new EsAppLifeIndex();
        updateResult.setId(esAppLifeIndex.getId());
        updateResult.setAppEveMonthIndexInfo(appEveMonthIndexInfoList);
        esWriter.modify(updateResult, EsInfoConstant.FILED_APP_LIFE_INDEX);
        //写入应用数字资产生存力月份汇总表
        addAppMonthNumberAssetsLifetime(esAppLifeIndex.getId(),esAppLifeIndex.getAppType(),industryId, month, year, totalScore);
    }



    private int[] getYearLastMonth() {
        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();

        int lastMonth = month > 1 ? month - 1 : 12;
        int year = month > 1 ? localDate.getYear() : localDate.getYear() - 1;
        return new int[]{lastMonth, year};
    }

    /**
     * 写入应用数字资产生存力月份汇总表
     */
    private void addAppMonthNumberAssetsLifetime(String appId,String appType, String industryId, Integer month, Integer year, BigDecimal numberAssetsLifetime) {
        AppMonthNumberAssetsLifetime appMonthNumberAssetsLifetime = new AppMonthNumberAssetsLifetime();
        appMonthNumberAssetsLifetime.setId(appId);
        appMonthNumberAssetsLifetime.setIndustryId(industryId);
        appMonthNumberAssetsLifetime.setYear(year);
        appMonthNumberAssetsLifetime.setMonth(month);
        appMonthNumberAssetsLifetime.setNumberAssetsLifetime(numberAssetsLifetime);
        appMonthNumberAssetsLifetime.setAppType(appType);
        dorisJdbcWriter.batchInsert(Collections.singletonList(appMonthNumberAssetsLifetime));
    }

}
