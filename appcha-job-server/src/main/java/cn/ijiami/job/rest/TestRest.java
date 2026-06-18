package cn.ijiami.job.rest;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;


import cn.ijiami.job.constant.EsAppInfoConstant;
import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.EsAppLifeAiIndex;
import cn.ijiami.job.entity.doris.*;
import cn.ijiami.job.entity.es.*;
import cn.ijiami.job.entity.statistics.AppEveMonthIndexInfo;
import cn.ijiami.job.entity.statistics.EsAppLifeIndex;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.mapper.AppDownloadMonthDetailMapper;
import cn.ijiami.job.mapper.CompanyDownloadMonthDetailMapper;
import cn.ijiami.job.service.offline.*;
import cn.ijiami.job.task.util.EsUtil;
import cn.ijiami.job.util.CalculateUtils;
import cn.ijiami.job.writer.DorisJdbcWriter;
import cn.ijiami.job.writer.EsWriter;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.SortBuilders;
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
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import cn.ijiami.job.mapper.armp.bulletin.BulletinAppMapper;
import cn.ijiami.job.mapper.armp.icp.IcpWebFindMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * @author zhangheng
 */
@RestController
@RequestMapping("/test/v1")
@Api(value = "/test/v1", tags = "测试接口")
public class TestRest {

    private static final Logger logger = LoggerFactory.getLogger(TestRest.class);

    @Autowired
    private BulletinAppMapper bulletinAppMapper;
    @Autowired
    private IcpWebFindMapper icpWebFindMapper;
    @Autowired
    private DrciService drciService;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private CompanyDownloadMonthDetailMapper companyDownloadMonthDetailMapper;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    @Autowired
    private KafkaProducerClient kafkaProducerClient;

    @Autowired
    private RelyOnReptileDataIndexCalculationService relyOnReptileDataIndexCalculationService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private CompanyOfflineServiceNew companyOfflineServiceNew;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private EsWriter esWriter;

    @Autowired
    private EsUtil esUtil;

    private final ExecutorService executorService;

    public TestRest(ExecutorService executorService) {
        this.executorService = executorService;
    }


    @ApiOperation(value = "test2", notes = "test2")
    @GetMapping(value = "/test2/{companyId}")
    public void test(@PathVariable("companyId") String companyId) throws Exception {
        drciService.calculateAppAndCompany(companyId);
    }


    @ApiOperation(value = "用户增长速度数写入测试数据", notes = "用户增长速度数写入测试数据")
    @GetMapping(value = "/eveMonthUserAddSpeed")
    public void eveMonthUserAddSpeed() throws Exception {
        //查询上上月应用下载量
        QueryWrapper<AppDownloadMonthDetail> downloadQueryWrapper = new QueryWrapper<>();
        downloadQueryWrapper.eq("year", 2025);
        downloadQueryWrapper.eq("month", 6);
        List<AppDownloadMonthDetail> list = appDownloadMonthDetailMapper.selectList(downloadQueryWrapper);
        for (int i = 0; i < list.size(); i++) {
            AppDownloadMonthDetail appDownloadMonthDetail = list.get(i);
            appDownloadMonthDetail.setMonth(5);
            if (appDownloadMonthDetail.getTotalDownloadCount() > 5000){
                appDownloadMonthDetail.setTotalDownloadCount(appDownloadMonthDetail.getTotalDownloadCount() - 5000);
            }
        }
        //写入5月应用下载量测试数据
        dorisJdbcWriter.batchInsert(list);


        //查询上上月企业下载量
        QueryWrapper<CompanyDownloadMonthDetail> queryWrapper = new QueryWrapper<>();
        downloadQueryWrapper.eq("year", 2025);
        downloadQueryWrapper.eq("month", 6);
        List<CompanyDownloadMonthDetail> list1 = companyDownloadMonthDetailMapper.selectList(queryWrapper);
        for (int i = 0; i < list1.size(); i++) {
            CompanyDownloadMonthDetail companyDownloadMonthDetail = list1.get(i);
            companyDownloadMonthDetail.setMonth(5);
            if (companyDownloadMonthDetail.getTotalDownloadCount() > 10000){
                companyDownloadMonthDetail.setTotalDownloadCount(companyDownloadMonthDetail.getTotalDownloadCount() - 10000);
            }
        }
        //写入5月企业下载量测试数据
        dorisJdbcWriter.batchInsert(list1);
    }

    @ApiOperation(value = "测试企业增量任务-基于大数据基础数据", notes = "测试企业增量任务-基于大数据基础数据")
    @GetMapping(value = "/incrementalOfflineCompany/{companyId}")
    public void incrementalOfflineCompany(@PathVariable("companyId") String companyId) {
        kafkaProducerClient.getProducer()
                .send(new ProducerRecord<>("incremental_offline_company_topic", UUID.randomUUID().toString(), companyId));
    }


    @ApiOperation(value = "测试发送企业增量爬虫kafka任务", notes = "测试发送增量爬虫kafka任务")
    @GetMapping(value = "/companyIncrementReptileOfflineTask/{companyId}")
    public void companyIncrementReptileOfflineTask(@PathVariable("companyId") String companyId) throws JsonProcessingException {
        CompanyMonthSearchIndex companyMonthSearchIndex = new CompanyMonthSearchIndex();
        companyMonthSearchIndex.setArmpCompanyId(companyId);
        companyMonthSearchIndex.setYear(2025);
        companyMonthSearchIndex.setMonth(8);
        companyMonthSearchIndex.setPlatformType(2);
        companyMonthSearchIndex.setValue(1000L);
        kafkaProducerClient.getProducer()
                .send(new ProducerRecord<>("zy_masp_company_month_index", UUID.randomUUID().toString(), new ObjectMapper().writeValueAsString(companyMonthSearchIndex)));


        PullHookInterviewEvaluate pullHookMonthEvaluate = new PullHookInterviewEvaluate();
        pullHookMonthEvaluate.setCompanyId(companyId);
        pullHookMonthEvaluate.setInterviewEvaluateScore("5.8");
        pullHookMonthEvaluate.setCompanyName("测试");
        pullHookMonthEvaluate.setCompanyUrl("测试");
        LocalDateTime today = LocalDateTime.now().minusMonths(1);
        pullHookMonthEvaluate.setSpiderTime(today);
        kafkaProducerClient.getProducer()
                .send(new ProducerRecord<>("pull_hook_interview_evaluate", UUID.randomUUID().toString(), new ObjectMapper().writeValueAsString(pullHookMonthEvaluate)));
    }

    @ApiOperation(value = "测试发送应用增量爬虫redis任务", notes = "测试发送增量爬虫kafka任务")
    @GetMapping(value = "/appIncrementReptileOfflineTask/{appId}")
    public void appIncrementReptileOfflineTask(@PathVariable("appId") String appId){
        LocalDate today = LocalDate.now().minusDays(1);
        String dateStr = today.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String value1 = appId+"|"+1;
        redisTemplate.opsForSet().add(RedisStrConstant.STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, value1);

        String value2 = appId+"|"+2;
        redisTemplate.opsForSet().add(RedisStrConstant.STR_APPCHA_APP_REPTILE_INCREMENT_OFFLINE_TASK+":"+dateStr, value2);
    }

    @ApiOperation(value = "测试企业增量爬虫离线任务", notes = "测试企业增量爬虫离线任务")
    @GetMapping(value = "/runCompanyIncrementReptileOfflineTask")
    public void runCompanyIncrementReptileOfflineTask(String date) {
        logger.info("开始执行企业增量爬虫离线任务");
        relyOnReptileDataIndexCalculationService.runCompanyIncrementReptileOfflineTaskTest(date);
        logger.info("企业增量爬虫离线任务执行完成");
    }

    @ApiOperation(value = "测试应用增量爬虫离线任务", notes = "测试应用增量爬虫离线任务")
    @GetMapping(value = "/runAppIncrementReptileOfflineTask")
    public void runAppIncrementReptileOfflineTask(String date) {
        logger.info("开始执行应用增量爬虫离线任务");
        relyOnReptileDataIndexCalculationService.runAppIncrementReptileOfflineTaskTest(date);
        logger.info("应用增量爬虫离线任务执行完成");
    }


    @ApiOperation(value = "测试企业离线任务-发送redis", notes = "测试企业离线任务-发送redis")
    @PostMapping(value = "/runCompanyOfflineTaskSendRedis")
    public void runCompanyOfflineTaskSendRedis(@RequestBody List<String> companyIds) {
        redisTemplate.opsForList().rightPushAll(RedisStrConstant.STR_APPCHA_APP_OFFLINE_TASK_ALL, companyIds);
    }

    @GetMapping(value = "/getCompanyById")
    public void getCompanyById(String companyId) throws Exception{
        companyOfflineServiceNew.searchCompanyId(companyId);
    }

    @ApiOperation(
            value = "获取es应用竞争力指数数据写入doris-跑数据用",
            notes = "获取es应用竞争力指数数据写入doris-跑数据用"
    )
    @GetMapping(value = "/getEsDataWriteDoris/{tableName}")
    public void getEsDataWriteDoris(@PathVariable("tableName") String tableName) {
        logger.info("开始获取es应用竞争力指数数据写入doris，tableName={}", tableName);

        BigDecimal max = new BigDecimal("999999.999999");  // Decimal(12,6) 最大值
        BigDecimal min = new BigDecimal("-999999.999999"); // Decimal(12,6) 最小值

        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int year = lastMonthDate.getYear();
        // 只取需要的字段
        String[] fields = {"id", "economy_industry_info", "app_brand_exposure"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.id"));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                .withSort(SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .withPageable(PageRequest.of(0, 100))
                .build();
        SearchScrollHits<EsAppLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(
                1000000,
                searchQuery,
                EsAppLifeIndex.class,
                IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX)
        );
        // Doris 批量写入
        final int batchSize = 500;
        List<AppMonthUserAddSpeed> batchInsertList = new ArrayList<>(batchSize);
        try {
            int page = 0;
            long totalCount = 0;
            while (scroll.hasSearchHits()) {
                page++;
                if (page % 10 == 0) {
                    logger.info("已处理 ES 第 {} 页，累计处理 {} 条数据", page, totalCount);
                }

                for (SearchHit<EsAppLifeIndex> hit : scroll.getSearchHits()) {
                    EsAppLifeIndex esAppLifeIndex = hit.getContent();
                    totalCount++;

                    try {
                        EconomyIndustryEntity industryEntity = esAppLifeIndex.getEconomyIndustryInfo();
                        List<AppEveMonthIndexInfo> monthIndexList = esAppLifeIndex.getAppEveMonthIndexInfo();
                        if (monthIndexList == null || monthIndexList.isEmpty()) {
                            continue;
                        }
                        // 根据表名过滤月份
                        if ("zy_masp_appcha_app".equals(tableName)) {
                            monthIndexList = monthIndexList.stream()
                                    .filter(info -> info.getMonth() != 10)
                                    .collect(Collectors.toList());
                        } else {
                            monthIndexList = monthIndexList.stream()
                                    .filter(info -> info.getMonth() == 10)
                                    .collect(Collectors.toList());
                        }
                        for (AppEveMonthIndexInfo info : monthIndexList) {
                            if (info.getEveMonthUserAddSpeed() == null) {
                                continue;
                            }
                            AppMonthUserAddSpeed record = new AppMonthUserAddSpeed();
                            record.setId(esAppLifeIndex.getId());
                            record.setYear(year);
                            record.setMonth(info.getMonth());
                            BigDecimal eveMonthUserAddSpeed = BigDecimal.valueOf(info.getEveMonthUserAddSpeed());
                            if (eveMonthUserAddSpeed.compareTo(max) > 0 || eveMonthUserAddSpeed.compareTo(min) < 0) {
                                // 超过范围，直接跳过不插入
                                logger.warn("跳过插入: ID={}, 增长率 {}% 超出数据库范围[{}, {}]",
                                        esAppLifeIndex.getId(),
                                        eveMonthUserAddSpeed,
                                        max,
                                        min);
                                continue;
                            }
                            record.setUserAddSpeed(eveMonthUserAddSpeed);
                            if (industryEntity != null) {
                                record.setIndustryId(industryEntity.getIndustrySecondId());
                            }
                            batchInsertList.add(record);
                        }
                        // 达到批量阈值，写入 Doris
                        if (batchInsertList.size() >= batchSize) {
                            dorisJdbcWriter.batchInsert(batchInsertList);
                            batchInsertList.clear();
                        }
                    } catch (Exception e) {
                        logger.error(
                                "处理单条 ES 数据失败，id={}",
                                esAppLifeIndex.getId(),
                                e
                        );
                    }
                }
                // 继续 scroll
                scroll = elasticsearchRestTemplate.searchScrollContinue(
                        scroll.getScrollId(),
                        1000000,
                        EsAppLifeIndex.class,
                        IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX)

                );
            }
            // 写入剩余数据
            if (!batchInsertList.isEmpty()) {
                dorisJdbcWriter.batchInsert(batchInsertList);
                batchInsertList.clear();
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            logger.error("ES -> Doris 数据同步异常", e);
        }
        logger.info("获取es应用竞争力指数数据写入doris结束");
    }

    @ApiOperation(
            value = "获取es应用生存力指数数据写入doris-跑数据用",
            notes = "获取es应用生存力指数数据写入doris-跑数据用"
    )
    @GetMapping(value = "/getNumberAssetsLifetimeWriteDoris")
    public void getNumberAssetsLifetimeWriteDoris() {
        logger.info("开始获取es应用生存力指数数据写入doris");

        BigDecimal max = new BigDecimal("999999.999999");  // Decimal(12,6) 最大值
        BigDecimal min = new BigDecimal("-999999.999999"); // Decimal(12,6) 最小值

        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int year = lastMonthDate.getYear();
        // 只取需要的字段
        String[] fields = {"id", "economy_industry_info", "app_brand_exposure"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.id"));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                .withSort(SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .withPageable(PageRequest.of(0, 100))
                .build();
        SearchScrollHits<EsAppLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(
                1000000,
                searchQuery,
                EsAppLifeIndex.class,
                IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX)
        );
        // Doris 批量写入
        final int batchSize = 500;
        List<AppMonthNumberAssetsLifetime> batchInsertList = new ArrayList<>(batchSize);
        try {
            int page = 0;
            long totalCount = 0;
            while (scroll.hasSearchHits()) {
                page++;
                if (page % 10 == 0) {
                    logger.info("已处理 ES 第 {} 页，累计处理 {} 条数据", page, totalCount);
                }

                for (SearchHit<EsAppLifeIndex> hit : scroll.getSearchHits()) {
                    EsAppLifeIndex esAppLifeIndex = hit.getContent();
                    totalCount++;

                    try {
                        EconomyIndustryEntity industryEntity = esAppLifeIndex.getEconomyIndustryInfo();
                        List<AppEveMonthIndexInfo> monthIndexList = esAppLifeIndex.getAppEveMonthIndexInfo();
                        if (monthIndexList == null || monthIndexList.isEmpty()) {
                            continue;
                        }
                        for (AppEveMonthIndexInfo info : monthIndexList) {
                            if (info.getEveMonthNumberAssetsLifetime() == null) {
                                continue;
                            }
                            AppMonthNumberAssetsLifetime record = new AppMonthNumberAssetsLifetime();
                            record.setId(esAppLifeIndex.getId());
                            record.setIndustryId(industryEntity.getIndustrySecondId());
                            record.setYear(info.getMonth() > lastMonthDate.getMonthValue() ? year - 1 : year);
                            record.setMonth(info.getMonth());
                            BigDecimal eveMonthNumberAssetsLifetime = BigDecimal.valueOf(info.getEveMonthNumberAssetsLifetime());
                            if (eveMonthNumberAssetsLifetime.compareTo(max) > 0 || eveMonthNumberAssetsLifetime.compareTo(min) < 0) {
                                // 超过范围，直接跳过不插入
                                logger.warn("跳过插入: ID={}, 生存力 {}% 超出数据库范围[{}, {}]",
                                        esAppLifeIndex.getId(),
                                        eveMonthNumberAssetsLifetime,
                                        max,
                                        min);
                                continue;
                            }
                            record.setNumberAssetsLifetime(eveMonthNumberAssetsLifetime);

                            batchInsertList.add(record);
                        }
                        // 达到批量阈值，写入 Doris
                        if (batchInsertList.size() >= batchSize) {
                            dorisJdbcWriter.batchInsert(batchInsertList);
                            batchInsertList.clear();
                        }
                    } catch (Exception e) {
                        logger.error(
                                "处理单条 ES 数据失败，id={}",
                                esAppLifeIndex.getId(),
                                e
                        );
                    }
                }
                // 继续 scroll
                scroll = elasticsearchRestTemplate.searchScrollContinue(
                        scroll.getScrollId(),
                        1000000,
                        EsAppLifeIndex.class,
                        IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX)

                );
            }
            // 写入剩余数据
            if (!batchInsertList.isEmpty()) {
                dorisJdbcWriter.batchInsert(batchInsertList);
                batchInsertList.clear();
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            logger.error("ES -> Doris 数据同步异常", e);
        }
        logger.info("获取es应用生存力指数数据写入doris结束");
    }


    @ApiOperation(value = "修改平台渗透率", notes = "修改平台渗透率")
    @GetMapping(value = "/updateEsPlatformPenetrateRatio")
    public void updateEsPlatformPenetrateRatio(){
        logger.info("开始修改平台渗透率");
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    logger.info("开始遍历第{}页", i);
                }
                for (SearchHit<EsCompanyLifeIndex> hit : scroll) {
                    executorService.submit(() -> {
                        try {
                            EsCompanyLifeIndex esCompanyLifeIndex = hit.getContent();
                            int appTypeCount = commonQueryService.getAppTypeCount(esCompanyLifeIndex.getId());
                            BigDecimal result = new BigDecimal(appTypeCount).divide(new BigDecimal(4), 4, RoundingMode.HALF_UP);
                            esCompanyLifeIndex.setPlatformPenetrateRatio(result.doubleValue());
                            esWriter.modify(esCompanyLifeIndex, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
                        } catch (Exception e) {
                            logger.error("修改平台渗透率失败", e);
                        }
                    });
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(), 1000000, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        logger.info("结束修改平台渗透率");
    }


    @ApiOperation(value = "用户增长速度指数补全", notes = "用户增长速度指数补全")
    @GetMapping(value = "/addAppMonthUserAddSpeed")
    public void addAppMonthUserAddSpeed(){
        logger.info("开始用户增长速度指数补全");

        // 定义数据库允许的最大最小值
        BigDecimal max = new BigDecimal("999999.999999");  // Decimal(12,6) 最大值
        BigDecimal min = new BigDecimal("-999999.999999"); // Decimal(12,6) 最小值

        int[] dateArray = CalculateUtils.getLastYearLastMonth();
        int lastYear = dateArray[0];
        int lastMonth = dateArray[1];

        String[] fields = {"id","economy_industry_info","download_count"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery= new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                .withSort(SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 100))
                .build();
        try {
            SearchScrollHits<EsAppLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000,searchQuery, EsAppLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    System.out.println("开始遍历第" + i + "页");
                }
                List<EsAppLifeIndex> collect = scroll.getSearchHits().stream()
                        .map(SearchHit::getContent)
                        .collect(Collectors.toList());
                List<AppMonthUserAddSpeed> list = new ArrayList<>();
                for(EsAppLifeIndex esAppLifeIndex : collect) {
                    try {
                        EconomyIndustryEntity industryEntity = esAppLifeIndex.getEconomyIndustryInfo();
                        //查询上上月应用下载量
                        QueryWrapper<AppDownloadMonthDetail> downloadQueryWrapper = new QueryWrapper<>();
                        downloadQueryWrapper.eq("id", esAppLifeIndex.getId());
                        downloadQueryWrapper.eq("year", lastYear);
                        downloadQueryWrapper.eq("month", lastMonth -1);
                        AppDownloadMonthDetail appDownloadMonthDetail = appDownloadMonthDetailMapper.selectOne(downloadQueryWrapper);
                        if (null != appDownloadMonthDetail && appDownloadMonthDetail.getTotalDownloadCount() != 0L &&
                                null != esAppLifeIndex.getDownloadCount() && esAppLifeIndex.getDownloadCount() != 0L) {
                            //满足计算条件，开始计算app用户增长速度 （(上月下载量 - 上上月下载量) / 上上月下载量）*100%
                            BigDecimal currentVal = BigDecimal.valueOf(esAppLifeIndex.getDownloadCount());
                            BigDecimal previousVal = BigDecimal.valueOf(appDownloadMonthDetail.getTotalDownloadCount());
                            BigDecimal eveMonthUserAddSpeed = currentVal.subtract(previousVal) // 差值
                                    .divide(previousVal, 6, RoundingMode.HALF_UP) // 除法，保留 6 位防止误差
                                    .multiply(BigDecimal.valueOf(100))            // 转换成百分比
                                    .setScale(6, RoundingMode.HALF_UP);

                            if (eveMonthUserAddSpeed.compareTo(max) > 0 || eveMonthUserAddSpeed.compareTo(min) < 0) {
                                // 超过范围，直接跳过不插入
                                logger.warn("跳过插入: ID={}, 增长率 {}% 超出数据库范围[{}, {}]",
                                        esAppLifeIndex.getId(),
                                        eveMonthUserAddSpeed,
                                        max,
                                        min);
                                continue;
                            }

                            //写入用户增长速度月份汇总表
                            AppMonthUserAddSpeed appMonthUserAddSpeed = new AppMonthUserAddSpeed();
                            appMonthUserAddSpeed.setId(esAppLifeIndex.getId());
                            if (industryEntity != null){
                                appMonthUserAddSpeed.setIndustryId(industryEntity.getIndustrySecondId());
                            }
                            appMonthUserAddSpeed.setYear(lastYear);
                            appMonthUserAddSpeed.setMonth(lastMonth);
                            appMonthUserAddSpeed.setUserAddSpeed(eveMonthUserAddSpeed);
                            list.add(appMonthUserAddSpeed);
                        }
                    } catch (Exception e) {
                        logger.error("用户增长速度补全失败", e);
                    }
                }
                if (list.size() > 0){
                    dorisJdbcWriter.batchInsert(list);
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(),1000000, EsAppLifeIndex.class,IndexCoordinates.of(EsInfoConstant.FILED_APP_LIFE_INDEX));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);;
            logger.info("结束用户增长速度指数补全");
        }catch (Exception e){
            logger.error(e.getMessage());
            e.printStackTrace();
        }
    }

    @GetMapping(value = "/industryNumberAssetsLifetimeTest/{appId}")
    public void industryNumberAssetsLifetime(@PathVariable("appId") String appId) throws IOException {
        int[] dateArray = getYearLastMonth();
        int year = dateArray[1];
        int month = dateArray[0];
        EsAppLifeIndex esAppLifeIndex = commonQueryService.findAppchaAppById(appId);

        String industryId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 生存力组成分数
        BigDecimal downloadScore = BigDecimal.ZERO;
        BigDecimal lifetimeScore = BigDecimal.ZERO;
        BigDecimal searchIndexScore = BigDecimal.ZERO;

        QueryWrapper<AppDownloadMonthDetail> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", esAppLifeIndex.getId());
        queryWrapper.eq("industry_id",industryId);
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
            Map<String, Long> numberAssetsLifetimMap = commonQueryService.getMaxAndMin1(esAppLifeIndex.getEconomyIndustryInfo().getId(), Integer.valueOf(esAppLifeIndex.getAppType()), "number_assets_lifetime");
            lifetimeScore = BigDecimal.valueOf(CalculateUtils.calculateScore(esAppLifeIndex.getNumberAssetsLifetime().longValue(), numberAssetsLifetimMap));
        }

        //3.获取搜索指数并计算搜索指数标准得分
        if (esAppLifeIndex.getAppSearchIndex() != null) {
            Map<String, Long> searchIndexMap = commonQueryService.getMaxAndMin1(esAppLifeIndex.getEconomyIndustryInfo().getId(), Integer.valueOf(esAppLifeIndex.getAppType()), "app_search_index");
            searchIndexScore = BigDecimal.valueOf(CalculateUtils.calculateScore(esAppLifeIndex.getAppSearchIndex(), searchIndexMap));
        }

        //4.计算生存力  单月生存力=下载量标准得分*95%+存活时间标准得分*0.05%+上月搜索指数标准得分*0.05%
        BigDecimal totalScore = downloadScore.multiply(BigDecimal.valueOf(0.9))
                .add(lifetimeScore.multiply(BigDecimal.valueOf(0.05)))
                .add(searchIndexScore.multiply(BigDecimal.valueOf(0.05)))
                .setScale(4, RoundingMode.HALF_UP);
        System.out.println(totalScore);
    }

    private int[] getYearLastMonth() {
        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();

        int lastMonth = month > 1 ? month - 1 : 12;
        int year = month > 1 ? localDate.getYear() : localDate.getYear() - 1;
        return new int[]{lastMonth, year};
    }


    @ApiOperation(value = "初始化Ai指数索引", notes = "初始化Ai指数索引")
    @GetMapping(value = "/initAiIndex")
    public void initAiIndex(){
        logger.info("开始初始化Ai指数索引");

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery= new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 100))
                .build();
        try {
            SearchScrollHits<EsCompanyLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000,searchQuery, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    System.out.println("开始遍历第" + i + "页");
                }
                List<EsCompanyLifeIndex> collect = scroll.getSearchHits().stream()
                        .map(SearchHit::getContent)
                        .collect(Collectors.toList());
                for(EsCompanyLifeIndex esCompanyLifeIndex : collect) {
                    try {
                        // 查询出企业下聚合维度的应用
                        List<EsAppLifeIndex> esAppLifeIndexList = esUtil.findMergeAppInfoByCompanyId(esCompanyLifeIndex.getId());
                        if (CollectionUtils.isEmpty(esAppLifeIndexList)) {
                            logger.info("没有查询到企业下应用信息,企业id{}", esCompanyLifeIndex.getId());
                            continue;
                        }
                        List<EsAppLifeAiIndex> esAppLifeAiIndexList = new ArrayList<>();
                        //循环应用指数索引赋值给AI索引
                        for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
                            EsAppLifeAiIndex esAppLifeAiIndex = new EsAppLifeAiIndex();
                            //基础数据赋值
                            esAppLifeAiIndex.setUserScale(esAppLifeIndex.getDownloadCount());
                            esAppLifeAiIndex.setName(esAppLifeIndex.getName());
                            esAppLifeAiIndex.setAppType(esAppLifeIndex.getAppType());
                            esAppLifeAiIndex.setEconomyIndustryInfo(esAppLifeIndex.getEconomyIndustryInfo());
                            esAppLifeAiIndex.setBussinessSubjectId(esAppLifeIndex.getBussinessSubjectId());
                            esAppLifeAiIndex.setDevelopSubjectId(esAppLifeIndex.getDevelopSubjectId());
                            esAppLifeAiIndex.setId(esAppLifeIndex.getId());
                            // 获取app月平均增长率
                            List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
                            if (appEveMonthIndexInfoList != null && !appEveMonthIndexInfoList.isEmpty()) {
                                Collections.reverse(appEveMonthIndexInfoList);
                                //取一条数据作为企业指数的值
                                AppEveMonthIndexInfo appEveMonthIndexInfo = appEveMonthIndexInfoList.get(0);
                                // 设置竞争力
                                esAppLifeAiIndex.setCompetitiveness(appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime() != null
                                        ? appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime() : 0.0);
                                //设置市场份额
                                esAppLifeAiIndex.setMarketShare(appEveMonthIndexInfo.getEveMonthMarketShare() != null
                                        ? appEveMonthIndexInfo.getEveMonthMarketShare() : 0.0);
                                // 设置用户增长速度
                                esAppLifeAiIndex.setUserGrowthSpeed(appEveMonthIndexInfo.getEveMonthUserAddSpeed() != null
                                        ? appEveMonthIndexInfo.getEveMonthUserAddSpeed() : 0.0);
                                // 设置品牌曝光
                                esAppLifeAiIndex.setPopularity(appEveMonthIndexInfo.getEveMonthBrandExposure() != null
                                        ? appEveMonthIndexInfo.getEveMonthBrandExposure() : 0);
                                // 设置应用口碑
                                esAppLifeAiIndex.setAppKouwei(appEveMonthIndexInfo.getEveMonthUserEvaluateScore() != null
                                        ? appEveMonthIndexInfo.getEveMonthUserEvaluateScore() : 0.0);
                            }else {
                                esAppLifeAiIndex.setCompetitiveness(0.0);
                                esAppLifeAiIndex.setMarketShare(0.0);
                                esAppLifeAiIndex.setUserGrowthSpeed(0.0);
                                esAppLifeAiIndex.setPopularity(0L);
                                esAppLifeAiIndex.setAppKouwei(0.0);
                            }
                            esAppLifeAiIndexList.add(esAppLifeAiIndex);
                        }
                        esWriter.write(esAppLifeAiIndexList, "zy_masp_appcha_app_ai_20260424");
                    } catch (Exception e) {
                        logger.error("初始化Ai指数索引异常", e);
                    }
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(),1000000, EsCompanyLifeIndex.class,IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);;
            logger.info("结束初始化Ai指数索引");
        }catch (Exception e){
            logger.error(e.getMessage());
            e.printStackTrace();
        }
    }

}
