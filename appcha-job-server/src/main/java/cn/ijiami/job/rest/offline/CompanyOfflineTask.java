package cn.ijiami.job.rest.offline;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.enums.CompanyDataAssetStatusEnum;
import cn.ijiami.job.kafka.KafkaProducerClient;
import cn.ijiami.job.kafka.producer.EnterpriseScoreTaskProducer;
import cn.ijiami.job.mq.producer.CompanyTaskProducer;
import cn.ijiami.job.service.offline.CommonQueryService;
import cn.ijiami.job.service.offline.CompanyOfflineService;
import cn.ijiami.job.service.offline.CompanyOfflineServiceNew;
import cn.ijiami.job.task.TaskCenterManager;
import cn.ijiami.job.task.data.CleanAppData;
import cn.ijiami.job.task.data.CleanCompanyData;
import cn.ijiami.job.task.util.EsUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.redisson.api.RBlockingQueue;
import org.redisson.api.RSet;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 数字资产企业离线任务
 */
@Slf4j
@Api(tags = "数字资产企业离线任务")
@EnableScheduling
@RestController
@RequestMapping("/company-offline-task/v1")
public class CompanyOfflineTask {
    private static final Logger logger = LoggerFactory.getLogger(CompanyOfflineTask.class);

    @Autowired
    private CompanyOfflineService companyOfflineService;

    @Resource
    private CompanyTaskProducer companyTaskProducer;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private EnterpriseScoreTaskProducer enterpriseScoreTaskProducer;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private TaskCenterManager taskCenterManager;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CompanyOfflineServiceNew companyOfflineServiceNew;

    @Resource
    private KafkaProducerClient kafkaProducerClient;

    /**
     * 计算企业指数
     */
    @ApiOperation(value = "测试基于企业id计算企业分值", notes = "测试基于企业id计算企业分值")
    @RequestMapping(value = "/enterpriseScore/{companyId}", method = RequestMethod.GET)
    public void enterpriseScore(@PathVariable("companyId") String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        List<SearchHit<EsCompanyLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return;
        }
        companyOfflineService.searchDigitalCompetitivenessByCompany(searchHits.get(0).getContent());
    }

    /**
     * 计算企业指数
     */
    @ApiOperation(value = "测试发送企业得分计算的事件", notes = "测试基于企业id计算企业分值")
    @RequestMapping(value = "/testEnterpriseScore/{companyId}", method = RequestMethod.GET)
    public void testEnterpriseScoreEvent(@PathVariable("companyId") String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        List<SearchHit<EsCompanyLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return;
        }
        // companyOfflineService.searchDigitalCompetitivenessByCompany(searchHits.get(0).getContent());
        enterpriseScoreTaskProducer.send(searchHits.get(0).getContent());
    }

    @ApiOperation(value = "根据companyId判断企业数据是否已计算", notes = "根据companyId判断企业数据是否为存在。true-企业数字资产已计算或无企业信息，false-企业有数字资产但未计算并将任务优先级提至最高")
    @GetMapping(value = "/exist/{companyId}")
    public Integer exist(@PathVariable("companyId") String companyId) {
        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
        // 有数据资产且已经计算
        if (null != esCompanyLifeIndex) {
        	//TODO 相同名称合并，缓存appid
            companyOfflineServiceNew.aggsSameName(companyId);
            return CompanyDataAssetStatusEnum.HAS_COMPUTED_DATA.getType();
        }
        return CompanyDataAssetStatusEnum.HAS_DIGITAL_ASSET_NO_COMPUTED_DATA.getType();
    }

    @ApiOperation(value = "企业离线任务（按顺序）", notes = "企业离线任务（按顺序）")
    @GetMapping(value = "/queue-p/{companyId}")
    public void offlinePriorityTaskByCompanyId(@PathVariable("companyId") String companyId) {
        // 创建插队任务
        taskCenterManager.createTask(companyId);
    }

    @ApiOperation(value = "插队进行计算", notes = "发送企业下app信息获取评论")
    @RequestMapping(value = "/jump_queue/{companyId}", method = RequestMethod.GET)
    public void jumpQueue(@PathVariable("companyId") String companyId) {
        taskCenterManager.createTask(companyId);
    }


    @ApiOperation(value = "插队进行计算", notes = "发送企业下app信息获取评论")
    @RequestMapping(value = "/test_app_analysis", method = RequestMethod.GET)
    public void testAPP() throws JsonProcessingException {
        String appId = "3038b7e0e22e4e77bcc36c470f6b29df";
        EsAppInfo esAppInfo = esUtil.queryAppById(appId);
        CleanAppData cleanAppData = CleanAppData.builder()
                .appId(appId)
                .appName(esAppInfo.getName())
                .introduction(esAppInfo.getIntroduction())
                .taskId(123)
                .build();

        RBlockingQueue<String> superVipAppPriorityQueue = redissonClient.getBlockingQueue(RedisStrConstant.APP_INDUSTRY_CLEAN_QUEUE, new StringCodec());
        superVipAppPriorityQueue.add(JSON.toJSONString(cleanAppData));

        RBlockingQueue<String> superVipCompanyPriorityQueue = redissonClient.getBlockingQueue(RedisStrConstant.COMPANY_INDUSTRY_CLEAN_QUEUE, new StringCodec());
        String code = esAppInfo.getDevelopSubjectId().get(0).getId();
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(code);

        CleanCompanyData cleanCompanyData = CleanCompanyData.builder()
                .company_id(esCompanyInfo.getId())
                .company_name(esCompanyInfo.getName())
                .task_id(456)
                .build();
        superVipCompanyPriorityQueue.add(JSON.toJSONString(cleanCompanyData));
    }

    @ApiOperation(value = "插队进行计算", notes = "补偿未启动的任务")
    @RequestMapping(value = "/jump_queue_v1/{companyId}", method = RequestMethod.GET)
    public void jumpQueueV1(@PathVariable("companyId") String companyId) {
        taskCenterManager.createTaskV1(companyId);
    }

    @ApiOperation(value = "曝光插队", notes = "启动曝光插队")
    @RequestMapping(value = "/exposure_queue_jumping/{companyId}", method = RequestMethod.GET)
    public void exposureQueueJumping(@PathVariable("companyId") String companyId) {
        taskCenterManager.createExposureOptimization(companyId);
    }


    private RSet<String> appIndexGrabResultQueue;

    @ApiOperation(value = "曝光插队", notes = "启动曝光插队")
    @RequestMapping(value = "/exposure_queue_jumping_test_data/{companyId}", method = RequestMethod.GET)
    public void exposureQueueJumpingTestData(@PathVariable("companyId") String companyId) {
        if (Objects.isNull(appIndexGrabResultQueue)) {
            this.appIndexGrabResultQueue = redissonClient.getSet("appcha:app_highest_priority_result_queue", new StringCodec());
        }
        EsCompanyInfo esCompanyInfo = esUtil.queryCompany(companyId);
        // 更彻底的清理方式，去除所有非预期字符
        String msg = esCompanyInfo.getId();
        this.appIndexGrabResultQueue.add(msg);
    }

    // 进行组装构建一个企业维度-ai需要的数据
    @ApiOperation(value = "组装ai需要应用的基础数据", notes = "构造ai基础数据")
    @RequestMapping(value = "/build_ai_base_data/{companyId}", method = RequestMethod.GET)
    public void buildCompanyData(@PathVariable("companyId") String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        List<SearchHit<EsCompanyLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return;
        }
        EsCompanyLifeIndex esCompanyInfo = searchHits.get(0).getContent();

        companyOfflineService.buildEsAppLifeAiIndexByCompany(esCompanyInfo);
    }

    // 进行组装构建一个企业维度-ai需要的数据
    @ApiOperation(value = "组装ai需要应用的基础数据", notes = "构造ai基础数据")
    @RequestMapping(value = "/build_ai_base_data_industry/{companyId}", method = RequestMethod.GET)
    public void buildCompanyDataByIndustry(@PathVariable("companyId") String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        List<SearchHit<EsCompanyLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return;
        }

        EsCompanyLifeIndex esCompanyInfo = searchHits.get(0).getContent();
        // 查询出 esCompanyInfo企业下的应用
        List<EsCompanyLifeIndex> esAppLifeIndexList = esUtil.queryCompanyByIndustryApp(esCompanyInfo.getId());
        // 获取出 esAppLifeIndexList 中的企业id
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);      // 最小线程数
        executor.setMaxPoolSize(20);       // 最大线程数
        executor.setQueueCapacity(50);     // 队列容量
        executor.setThreadNamePrefix("offline-task-");
        // 设置 队列满了就自己执行
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        for (EsCompanyLifeIndex esAppLifeIndex : esAppLifeIndexList) {
            executor.execute(() -> {
                try {
                    companyOfflineService.buildEsAppLifeAiIndexByCompany(esAppLifeIndex);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }

    @ApiOperation(value = "获取ai需要的数据", notes = "获取ai需要的数据")
    @RequestMapping(value = "/create_ai_report_task", method = RequestMethod.POST)
    public void createAiTask(@RequestBody JSONObject dto) {
        taskCenterManager.createAiEnterpriseBaseTask(dto);
    }

    @ApiOperation(value = "获取ai需要的数据", notes = "获取ai需要的数据")
    @RequestMapping(value = "/create_ai_report_content", method = RequestMethod.POST)
    public void createAiContentTask(@RequestBody JSONObject dto) {
        taskCenterManager.createAiReportContent(dto);
    }

    @ApiOperation(value = "", notes = "获取ai需要的数据")
    @RequestMapping(value = "/create_enterprise_finish_after", method = RequestMethod.POST)
    public void createEnterpriseFinishAfterTask(@RequestBody JSONObject dto) {
        taskCenterManager.createEnterpriseFinishAfterTask(dto.getString("companyId"), dto.getLong("userId"));
    }

    @ApiOperation(value = "", notes = "获取ai需要的数据")
    @RequestMapping(value = "/create_exposure_task", method = RequestMethod.POST)
    public void createExposureTask(@RequestBody JSONObject dto) {
        Set<String> appIds = dto.getJSONArray("enterpriseIds").stream().map(Object::toString).collect(Collectors.toSet());
        Long aiReportId = dto.getLong("aiReportId");
        taskCenterManager.createExposureTask(appIds, aiReportId);
    }


    @ApiOperation(value = "", notes = "获取ai需要的数据")
    @RequestMapping(value = "/test_topic_send", method = RequestMethod.POST)
    public void testTopicSend(@RequestBody JSONObject dto) {
        String topic = dto.getString("topic");
        String message = dto.toString();
        try {
            // 发送 Kafka 消息
            kafkaProducerClient.getProducer().send(
                    new ProducerRecord<>(topic, "123", message),
                    (metadata, exception) -> {
                        if (exception != null) {
                            log.error("Failed to send message to topic {}: {}", topic, exception.getMessage(), exception);
                        } else {
                            log.info("Message sent successfully to topic {}, partition {}, offset {}",
                                    topic, metadata.partition(), metadata.offset());
                        }
                    }
            );
        } catch (Exception e) {
            log.error("Error occurred while sending message to topic {}", topic, e);
        }
        log.info("发送企业计算完成事件：{}", dto.toJSONString());;
    }
}
