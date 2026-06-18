package cn.ijiami.job.service.offline;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.ijiami.job.constant.*;
import cn.ijiami.job.entity.es.CategoryEntity;
import cn.ijiami.job.entity.es.EconomyIndustryEntity;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.util.DateTimeUtils;
import cn.ijiami.job.writer.EsWriter;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.CardinalityAggregation;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TopHitsAggregation;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.CardinalityAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.TopHitsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchScrollHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * @author syf
 * @date 2025-8-26 15:55
 *
 * 任务接口-全量数据初始化，指数计算入口
 *
 *
 *
 */


@Service
public class CompanyOfflineServiceNew extends EsBaseServiceImpl<EsAppInfo> {
    private static final Logger logger = LoggerFactory.getLogger(CompanyOfflineServiceNew.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private EsWriter esWriter;
    @Autowired
    private IElasticSearchDao elasticSearchDao;
    @Autowired
    private RelyOnBasicDataIndexCalculationService relyOnBasicDataIndexCalculationService;
    @Autowired
    private RelyOnReptileDataIndexCalculationService relyOnReptileDataIndexCalculationService;
    @Autowired
    private RelyOnIndustryIndexCalculationService relyOnIndustryIndexCalculationService;
    @Autowired
    private CommonQueryService commonQueryService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired
    private CompanyDigitalAssetOfflineService companyDigitalAssetOfflineService;

    private final ExecutorService executorService;

    public CompanyOfflineServiceNew(ExecutorService executorService) {
        this.executorService = executorService;
    }

    /**
     * 企业离线全量数据任务
     */
    public void offlineTask() throws Exception {
        companyOfflineTaskStart();
        logger.info("-------------1.基于大数据基础数据、爬虫采集数据进行指数计算任务结束------------");
        Thread.sleep(30000);

        companyDigitalAssetOfflineService.industryNumberAssetsLifetimeStart(null);
        logger.info("-------------2.基于行业进行数字资产生命力指数计算任务结束------------");
        Thread.sleep(30000);

        relyOnIndustryIndexCalculationService.competitivenessIndexStart();
        logger.info("-------------3.企业竞争力数字资产生存力指数计算结束------------");
        Thread.sleep(30000);

        relyOnIndustryIndexCalculationService.competitivenessStart();
        logger.info("-------------4.企业竞争力指数指数计算结束------------");
    }

    /**
     * 根据企业id列表进行离线任务计算
     * @throws Exception
     */
    public void offlineTaskByCompanyIds() throws Exception {
        while (true) {
            List<String> companyIds = redisTemplate.opsForList()
                    .leftPop(RedisStrConstant.STR_APPCHA_APP_OFFLINE_TASK_ALL, 100);
            if (companyIds == null || companyIds.isEmpty()) {
                // 队列空时阻塞等待 5 分钟
                logger.info("Redis 队列为空，等待 5 分钟再拉取任务");
                Thread.sleep(5 * 60 * 1000);
                continue;
            }
            logger.info("-------------开始基于大数据基础数据、爬虫采集数据进行指数计算任务，计算条数：{}------------",companyIds.size());
            CountDownLatch latch = new CountDownLatch(companyIds.size());
            for (String companyId : companyIds) {
                executorService.submit(() -> {
                    try {
                        EsCompanyInfo esCompanyInfo = commonQueryService.findCompanyById(companyId);
                        if (esCompanyInfo != null) {
                            processTask(esCompanyInfo,false);
                        }
                    } catch (Exception e) {
                        logger.error("企业离线任务异常,id:{}", companyId, e);
                    } finally {
                        latch.countDown();
                    }
                });
            }
            // 3. 等待当前批次全部执行完，再去 Redis 取下一批
            latch.await();
        }
    }

    public void searchCompanyId(String companyId) throws Exception{
        EsCompanyInfo esCompanyInfo = commonQueryService.findCompanyById(companyId);
        if (esCompanyInfo != null) {
            processTask(esCompanyInfo,false);
        }
    }

    /**
     * 根据企业id离线任务计算  增量
     * @throws Exception
     */
    public void incrementalOfflineCompany(String companyId) throws Exception {
        logger.info("收到基于大数据基础信息企业增量离线任务计算，企业ID：{}", companyId);
        EsCompanyInfo esCompanyInfo = commonQueryService.findCompanyById(companyId);
        if (esCompanyInfo == null){
            logger.info("未找到企业,企业id:{}", companyId);
            return;
        }
        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
        if (esCompanyLifeIndex == null){
            esCompanyLifeIndex = new EsCompanyLifeIndex();
            //基本属性设置
            companyLifeIndexFieldSet(esCompanyInfo, esCompanyLifeIndex,false);
        }
        //获取应用集合
        List<EsAppInfo> esAppInfoList = getEsAppList(companyId);
        List<EsAppLifeIndex> esAppLifeIndexList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                try {
                    EsAppLifeIndex esAppLifeIndex = commonQueryService.findAppchaAppById(esAppInfo.getId());
                    if (esAppLifeIndex == null){
                        esAppLifeIndex = new EsAppLifeIndex();
                        esAppLifeIndexFieldSet(esAppInfo, esAppLifeIndex);
                    }
                    logger.info("============================基于大数据基础数据企业下APP增量离线任务开始，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
                    relyOnBasicDataIndexCalculationService.appRelyOnBasicDataIndexCalculationStart(esAppInfo,esAppLifeIndex);
                    esAppLifeIndexList.add(esAppLifeIndex);
                } catch (Exception e) {
                    logger.error("企业下APP离线任务异常,企业id：{}, app_id:{}", companyId, esAppInfo.getId(), e);
                }
            }
            // 企业下相同应用名称简易合并，缓存合并后的appid
            aggsSameName(companyId);
            if (!CollectionUtils.isEmpty(esAppLifeIndexList)) {
                esWriter.write(esAppLifeIndexList, EsInfoConstant.FILED_APP_LIFE_INDEX);
                logger.info("依赖大数据基础数据增量离线任务企业下app完成，企业id:{}，app条数：{}", companyId, esAppLifeIndexList.size());
            }
            logger.info("============================企业基于大数据基础数据的增量离线任务开始,企业ID：{}============================",companyId);
            relyOnBasicDataIndexCalculationService.companyRelyOnBasicDataIndexCalculationStart(companyId,esCompanyLifeIndex,esAppLifeIndexList,esAppInfoList);
            esWriter.write(Collections.singletonList(esCompanyLifeIndex), EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
            logger.info("============================企业增量离线任务完成，{}:{}============================", esCompanyLifeIndex.getName(), esCompanyLifeIndex.getId());
            esAppLifeIndexList.clear();
        }

    }


    /**
     * 基于新行业的数据离线任务计算
     * @throws Exception
     */
    public void industryOfflineTask() throws Exception {
        companyDigitalAssetOfflineService.industryNumberAssetsLifetimeStart(null);
        logger.info("-------------1.基于行业进行数字资产生命力指数计算任务结束------------");
        Thread.sleep(30000);
        relyOnIndustryIndexCalculationService.competitivenessIndexStart();
        logger.info("-------------2.企业竞争力中市场份额以及数字资产生存力指数计算结束------------");
        Thread.sleep(30000);
        relyOnIndustryIndexCalculationService.competitivenessStart();
        logger.info("-------------3.企业竞争力指数指数计算结束------------");
    }


    public void companyOfflineTaskStart(){
        String[] fields = {"id", "name", "economy_industry_info", "registration_date"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyInfo> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsCompanyInfo.class, IndexCoordinates.of("zy_masp_company_index"));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    logger.info("开始遍历第{}页", i);
                }
                for (SearchHit<EsCompanyInfo> hit : scroll) {
                    executorService.submit(() -> {
                        try {
                            // 触发任务
                            processTask(hit.getContent(),false);
                        } catch (Exception e) {
                            logger.error("企业离线任务异常,id:{}", hit.getContent().getId());
                            logger.error("", e);
                        }
                    });
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(), 1000000, EsCompanyInfo.class, IndexCoordinates.of("zy_masp_company_index"));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 应用没有企业离线任务
     */
    public void appNoCompanyOfflineTask() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        boolQueryBuilder.mustNot(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.existsQuery("develop_subject_id.id"), ScoreMode.None));
        boolQueryBuilder.mustNot(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.existsQuery("bussiness_subject_id.id"), ScoreMode.None));
        String[] fields = {"id", "all_channel_down_total", "app_type", "name", "package_name", "cert_md5", "version_count", "latest_version_last_publish_time", "economy_industry_info", "category_list", "is_off_shelf", "channel_list"};
        //按照资产总览app默认顺序排序
        SortBuilder builder1 = new FieldSortBuilder(EsAppInfoConstant.FIELD_GENUINE_LOGO + EsAppInfoConstant.SUFFIX_KEYWORD);
        builder1.order(SortOrder.ASC);

        SortBuilder builder2 = new FieldSortBuilder(EsAppInfoConstant.FIELD_AUTH_CHANNEL_DOWN_TOTAL);
        builder2.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                .withSort(builder1)
                .withSort(builder2)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 50))
                .build();
        try {
            SearchScrollHits<EsAppInfo> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsAppInfo.class, IndexCoordinates.of("zy_masp_app_index"));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    logger.info("开始遍历第{}页", i);
                }
                List<EsAppInfo> collect = scroll.getSearchHits().stream()
                        .map(SearchHit::getContent)
                        .collect(Collectors.toList());
                for (EsAppInfo esAppInfo : collect) {
                    //已经入库的企业id不再处理
                    executorService.submit(() -> {
                        try {
                            // 触发任务
                            processTask(esAppInfo);
                        } catch (Exception e) {
                            logger.error("", e);
                        }
                    });
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(), 1000000, EsAppInfo.class, IndexCoordinates.of("zy_masp_app_index"));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }


    public void processTask(EsCompanyInfo esCompanyInfo,boolean flag) throws Exception {
        String companyId = esCompanyInfo.getId();
        EsCompanyLifeIndex esCompanyLifeIndex = new EsCompanyLifeIndex();
        //基本属性设置
        companyLifeIndexFieldSet(esCompanyInfo, esCompanyLifeIndex,flag);
        //获取应用集合
        List<EsAppInfo> esAppInfoList = getEsAppList(companyId);
        List<EsAppLifeIndex> esAppLifeIndexList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                try {
                    EsAppLifeIndex esAppLifeIndex = new EsAppLifeIndex();
                    esAppLifeIndexFieldSet(esAppInfo, esAppLifeIndex);
                    logger.info("============================基于大数据基础数据企业下APP离线任务开始，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
                    relyOnBasicDataIndexCalculationService.appRelyOnBasicDataIndexCalculationStart(esAppInfo,esAppLifeIndex);

                    logger.info("============================基于爬虫数据企业下APP离线任务开始，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
                    relyOnReptileDataIndexCalculationService.appRelyOnReptileDataIndexCalculationStart(esAppLifeIndex);
                    esAppLifeIndexList.add(esAppLifeIndex);
                } catch (Exception e) {
                    logger.error("企业下APP离线任务异常,企业id：{}, app_id:{}", companyId, esAppInfo.getId(), e);
                }
            }
            // 企业下相同应用名称简易合并，缓存合并后的appid
            aggsSameName(companyId);

            if (!CollectionUtils.isEmpty(esAppLifeIndexList)) {
                esWriter.write(esAppLifeIndexList, EsInfoConstant.FILED_APP_LIFE_INDEX);
                logger.info("依赖大数据基础数据离线任务企业下app完成，企业id:{}，app条数：{}", companyId, esAppLifeIndexList.size());
            }
            logger.info("============================企业基于大数据基础数据的离线任务开始,企业ID：{}============================",companyId);
            relyOnBasicDataIndexCalculationService.companyRelyOnBasicDataIndexCalculationStart(companyId,esCompanyLifeIndex,esAppLifeIndexList,esAppInfoList);
            logger.info("============================企业基于爬虫采集数据的离线任务开始,企业ID：{}============================",companyId);
            relyOnReptileDataIndexCalculationService.companyRelyOnReptileDataIndexCalculationStart(esCompanyLifeIndex,esAppLifeIndexList);
            esWriter.write(Collections.singletonList(esCompanyLifeIndex), EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
            logger.info("============================企业离线任务完成，{}:{}============================", esCompanyLifeIndex.getName(), esCompanyLifeIndex.getId());
            esAppLifeIndexList.clear();
        }

    }

    public void processTask(EsAppInfo esAppInfo) throws Exception {
        EsAppLifeIndex esAppLifeIndex = new EsAppLifeIndex();
        esAppLifeIndexFieldSet(esAppInfo, esAppLifeIndex);
        logger.info("============================无企业：基于大数据基础数据APP离线任务开始，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
        relyOnBasicDataIndexCalculationService.appRelyOnBasicDataIndexCalculationStart(esAppInfo,esAppLifeIndex);

        logger.info("============================无企业：基于爬虫数据企业下APP离线任务开始，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
        relyOnReptileDataIndexCalculationService.appRelyOnReptileDataIndexCalculationStart(esAppLifeIndex);

        List<EsAppLifeIndex> esAppLifeIndexList = new ArrayList<>();
        esAppLifeIndexList.add(esAppLifeIndex);
        esWriter.write(esAppLifeIndexList, EsInfoConstant.FILED_APP_LIFE_INDEX);
        logger.info("============================无企业：应用离线任务完成，{}:{}============================", esAppInfo.getName(), esAppInfo.getId());
        esAppLifeIndexList.clear();
    }


    /**
     * 企业寿命索引基本属性设置
     *
     * @param esCompanyInfo
     * @param esCompanyLifeIndex
     */
    private void companyLifeIndexFieldSet(EsCompanyInfo esCompanyInfo, EsCompanyLifeIndex esCompanyLifeIndex,boolean flag) {
        esCompanyLifeIndex.setId(esCompanyInfo.getId());
        esCompanyLifeIndex.setName(esCompanyInfo.getName());
        DateTime parse = DateUtil.parse(esCompanyInfo.getRegistrationDate());
        if (null != parse) {
            esCompanyLifeIndex.setRegisterTime(DateTimeUtils.formatEsDateTime(parse));
        }
        if (null != esCompanyInfo.getEconomyIndustryInfo()) {
            esCompanyLifeIndex.setEconomyIndustryInfo(esCompanyInfo.getEconomyIndustryInfo());
        }
        Date date = new Date();
        esCompanyLifeIndex.setModifyTime(DateTimeUtils.sdf8.format(date));

        if (!flag){
            LocalDate now = LocalDate.now();
            LocalDate lastMonthDate = now.minusMonths(1);
            esCompanyLifeIndex.setDataMonth(lastMonthDate.getMonthValue());
        }
    }

    /**
     * 基本属性设置
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     */
    private void esAppLifeIndexFieldSet(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        esAppLifeIndex.setId(esAppInfo.getId());
        esAppLifeIndex.setIsOffShelf(esAppInfo.getIsOffShelf() == null ? 2 : esAppInfo.getIsOffShelf());
        esAppLifeIndex.setBussinessSubjectId(esAppInfo.getBussinessSubjectId());
        esAppLifeIndex.setDevelopSubjectId(esAppInfo.getDevelopSubjectId());
        esAppLifeIndex.setName(esAppInfo.getName());
//        // 应用查相同企业下相同app名称，折线图显示会有问题，这里定制处理重复的企业名称，相同app名称后+阿拉伯数字
//        if (CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId()) && CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId())) {
//            esAppLifeIndex.setName(esAppInfo.getName());
//        } else {
//        	String redisNameCountKey = RedisStrConstant.STR_APPCHA_APPNAME_NUM_MAP + esAppInfo.getName();
//        	if(redisTemplate.opsForSet().isMember(redisNameCountKey, esAppInfo.getId())) {
//        		EsCompanyLifeIndex findAppchaCompanyById = commonQueryService.findAppchaCompanyById(esAppInfo.getId());
//        		if(null == findAppchaCompanyById) {
//        			esAppLifeIndex.setName(esAppInfo.getName());
//        		}else {
//        			esAppLifeIndex.setName(findAppchaCompanyById.getName());
//        		}
//        	}else {
//        		redisTemplate.opsForSet().add(redisNameCountKey, esAppInfo.getId());
//        		Long size = redisTemplate.opsForSet().size(redisNameCountKey) - 1;
//                if (size == 0) {
//                    esAppLifeIndex.setName(esAppInfo.getName());
//                } else {
//                    esAppLifeIndex.setName(esAppInfo.getName() + size);
//                }
//        	}
//        }
        LocalDate firstPublishTime = commonQueryService.selectAppPublishTime(esAppInfo, true);
        if (firstPublishTime != null) {
            esAppLifeIndex.setFirstPublishTime(firstPublishTime.atTime(LocalTime.MIDNIGHT).atZone(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")));
        }
        if (esAppInfo.getAllChannelDownTotal() != null) {
            esAppLifeIndex.setDownloadCount(esAppInfo.getAllChannelDownTotal());
        } else {
            esAppLifeIndex.setDownloadCount(0L);
        }
        List<CategoryEntity> categoryList = esAppInfo.getCategoryList();
        if(!CollectionUtils.isEmpty(categoryList)) {
        	EconomyIndustryEntity economyIndustryEntity = new EconomyIndustryEntity();
			economyIndustryEntity.setId(categoryList.get(0).getId());
			economyIndustryEntity.setIndustrySecondId(categoryList.get(0).getId());
			economyIndustryEntity.setIndustrySecondName(categoryList.get(0).getName());
    		esAppLifeIndex.setEconomyIndustryInfo(economyIndustryEntity);
        }
        esAppLifeIndex.setAppType(esAppInfo.getAppType());
        esAppLifeIndex.setModifyTime(DateTimeUtils.sdf8.format(new Date()));
    }

    /**
     * 企业下相同应用名称简易合并，缓存合并后的appid
     *
     * @param companyId
     */
    public void aggsSameName(String companyId) {
        try {
            if(redisTemplate.hasKey(RedisStrConstant.SAME_NAME_AGGS + companyId) && redisTemplate.opsForHash().hasKey(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId)) {
                return;
            }
            // 查询最近两年更新的，安卓/ios名称去重后的appid，并缓存到redis
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type.keyword", "1","2"));
            boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                    .gte("now-2y/d"));
            // 新增应用在架的条件
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
            should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
            boolQueryBuilder.must(should);

            TermsAggregationBuilder fieldAggs1 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_type.keyword").size(2);

            TermsAggregationBuilder fieldAggs2 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("name.keyword").size(10000);

            TopHitsAggregationBuilder fieldAggs3 = AggregationBuilders.topHits(StrConstant.AGGSNAME)
                    .size(1)
                    .sort("all_channel_down_total", SortOrder.DESC)
                    .fetchSource("id", null);
            fieldAggs1.subAggregation(fieldAggs2);
            fieldAggs2.subAggregation(fieldAggs3);

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs1).size(0);
            SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());

            List<String> appIds = new ArrayList<>();

            MetricAggregation aggregations = searchResult.getAggregations();
            TermsAggregation termsAggregation1 = aggregations.getTermsAggregation(StrConstant.AGGSNAME);
            List<TermsAggregation.Entry> buckets = termsAggregation1.getBuckets();
            if (buckets.size() > 0) {
                for(TermsAggregation.Entry temp : buckets) {
                    TermsAggregation termsAggregation2 = temp.getTermsAggregation(StrConstant.AGGSNAME);
                    List<TermsAggregation.Entry> buckets2 = termsAggregation2.getBuckets();
                    if (buckets2.size() > 0) {
                        for(TermsAggregation.Entry temp2 : buckets2) {
                            TopHitsAggregation topHitsAggregation = temp2.getTopHitsAggregation(StrConstant.AGGSNAME);
                            appIds.add(topHitsAggregation.getFirstHit(EsAppInfo.class).source.getId());
                        }
                    }
                }
            }

            if(!CollectionUtils.isEmpty(appIds)) {
                redisTemplate.opsForSet().add(RedisStrConstant.SAME_NAME_AGGS + companyId, appIds.toArray(new String[0]));
            }

            aggsSameNameCount(companyId, appIds);

        } catch (Exception e) {
            logger.error("",e);
        }
    }

    private void aggsSameNameCount(String companyId, List<String> appIds) {

        // 查询最近两年更新的，安卓/ios名称去重后的appid，并缓存到redis
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", appIds));

        TermsAggregationBuilder fieldAggs1 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_type.keyword").size(2);

        CardinalityAggregationBuilder fieldAggs2 = AggregationBuilders.cardinality(StrConstant.AGGSNAME).field("id.keyword");

        fieldAggs1.subAggregation(fieldAggs2);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs1).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());

        Long android = 0L;
        Long ios = 0L;
        MetricAggregation aggregations = searchResult.getAggregations();
        TermsAggregation termsAggregation1 = aggregations.getTermsAggregation(StrConstant.AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation1.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
                CardinalityAggregation cardinalityAggregation = temp.getCardinalityAggregation(StrConstant.AGGSNAME);
                if(StrConstant.ANDROID.equals(temp.getKey()) ) {
                    android = cardinalityAggregation.getCardinality();
                }else if(StrConstant.IOS.equals(temp.getKey()) ) {
                    ios = cardinalityAggregation.getCardinality();
                }
            }
        }

        redisTemplate.opsForHash().put(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId, StrUtil.join(StrConstant.commaEn, android, ios));
    }

    /**
     * 获取企业下所有的app   将企业不同类型（Android，iOS）的应用分为两个部分，查询近两年有更新的应用，优先应用存在主流渠道且两年内有更新
     * @param companyId
     * @return
     */
    private List<EsAppInfo> getEsAppList(String companyId){
        //1.取存在主流渠道且两年内有更新的应用，并按照主流渠道最新发版时间排序
        List<EsAppInfo> esAppInfoList = new ArrayList<>(commonQueryService.getChannelAndroidAppList(companyId));
        //2.取两年内有更新的应用，并且按照更新时间，下载量排序
        List<EsAppInfo> esAppInfoList1 = commonQueryService.getAndroidAppList(companyId);
        //两个集合取差集且保留顺序
        List<EsAppInfo> appList = new ArrayList<>(
                Stream.concat(esAppInfoList.stream(), esAppInfoList1.stream())
                        .collect(Collectors.toMap(
                                EsAppInfo::getId,
                                Function.identity(),
                                (a, b) -> a,
                                LinkedHashMap::new
                        ))
                        .values());
        //3.取ios应用，并按照最新发版日期由近及远排序
        List<EsAppInfo> iosAppList = commonQueryService.getIosAppList(companyId);
        if (!CollectionUtils.isEmpty(iosAppList)) {
            appList.addAll(iosAppList);
        }
        return appList;
    }

}
