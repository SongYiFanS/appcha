package cn.ijiami.job.service.offline;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.doris.CompanyHistoryDownload;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.writer.DorisJdbcWriter;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.PipelineAggregationBuilder;
import org.elasticsearch.search.aggregations.PipelineAggregatorBuilders;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.histogram.DateHistogramInterval;
import org.elasticsearch.search.aggregations.bucket.histogram.Histogram;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.ParsedNested;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.MaxAggregationBuilder;
import org.elasticsearch.search.aggregations.pipeline.ParsedSimpleValue;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2026-2-6 16:33
 *
 * 离线任务-计算企业下app累计下载量的月份分布
 */

@Service
public class CompanyHistoryDownloadService {

    private static final Logger logger = LoggerFactory.getLogger(CompanyHistoryDownloadService.class);

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    public void calculateCompanyHistoryDownloadTask() throws Exception {
        while (true) {
            List<String> companyIds = redisTemplate.opsForList()
                    .leftPop(RedisStrConstant.STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK, 100);
            if (companyIds == null || companyIds.isEmpty()) {
                // 队列空时阻塞等待 10 分钟
                logger.info("计算企业历史下载量队列为空，等待 10 分钟再拉取数据");
                Thread.sleep(10 * 60 * 1000);
                continue;
            }
            logger.info("-------------开始根据企业聚合企业历史下载量，计算条数：{}------------",companyIds.size());
            for (String companyId : companyIds) {
                processTask(companyId);
            }
        }
    }

    public void processTask(String companyId) {
        //查询企业下所有应用
        List<EsAppInfo> esAppInfoList = findAppInfoByCompanyId(companyId);
        if (null == esAppInfoList){
            return;
        }
        LinkedHashMap<String, Long> totalMonthMap = new LinkedHashMap<>();
        for (EsAppInfo esAppInfo : esAppInfoList) {
            try {
                //根据应用聚合历史版本下载量，并根据月份分组
                LinkedHashMap<String,Long> linkedHashMap = getMonthDownTotal(esAppInfo.getId());
                if (!linkedHashMap.isEmpty()) {
                    for (Map.Entry<String, Long> entry : linkedHashMap.entrySet()) {
                        String month = entry.getKey();
                        Long value = entry.getValue();
                        totalMonthMap.merge(month, value, Long::sum);
                    }
                }
            } catch (IOException e) {
                logger.error("聚合历史版本下载量失败，应用id：{}，异常原因：{}",esAppInfo.getId(),e.getMessage());
            }
        }
        //根据规则组装并插入企业历史下载量表
        buildDownloadHistory(companyId,totalMonthMap);
    }

    public void buildDownloadHistory(String companyId,Map<String, Long> totalMonthMap) {
        if (totalMonthMap.isEmpty()) {
            return ;
        }
        //排序
        Map<String, Long> sortedMap = new TreeMap<>(totalMonthMap);
        boolean has100w = false;
        boolean has1000w = false;
        boolean has5000w = false;

        // 当前已达成的最高阈值，用于过滤后续更低阈值
        long currentMaxThreshold = 0L;

        List<CompanyHistoryDownload> insertList = new ArrayList<>();
        for (Map.Entry<String, Long> entry : sortedMap.entrySet()) {
            String yearMonth = entry.getKey();
            String[] split = yearMonth.split("-");
            int year = Integer.parseInt(split[0]);
            int month = Integer.parseInt(split[1]);

            long value = entry.getValue();

            // 构建对象
            CompanyHistoryDownload companyHistoryDownload = new CompanyHistoryDownload();
            companyHistoryDownload.setId(companyId);
            companyHistoryDownload.setYear(year);
            companyHistoryDownload.setMonth(month);

            // 规则：100w ~ 1000w
            if (!has100w && value >= 1_000_000L && value < 10_000_000L && currentMaxThreshold < 1_000_000L) {
                companyHistoryDownload.setTotalDownloadCount(1_000_000L);
                insertList.add(companyHistoryDownload);
                has100w = true;
                currentMaxThreshold = 1_000_000L;
                continue;
            }

            // 1000w ~ 5000w
            if (!has1000w && value >= 10_000_000L && value < 50_000_000L && currentMaxThreshold < 10_000_000L) {
                companyHistoryDownload.setTotalDownloadCount(10_000_000L);
                insertList.add(companyHistoryDownload);
                has1000w = true;
                currentMaxThreshold = 10_000_000L;
                continue;
            }

            // 5000w ~ 1亿
            if (!has5000w && value >= 50_000_000L && value < 100_000_000L) {
                companyHistoryDownload.setTotalDownloadCount(50_000_000L);
                insertList.add(companyHistoryDownload);
                has5000w = true;
                currentMaxThreshold = 50_000_000L;
                continue;
            }

            // 1亿 ~ 5亿
            if (value >= 100_000_000L && value < 500_000_000L) {
                companyHistoryDownload.setTotalDownloadCount(100_000_000L);
                insertList.add(companyHistoryDownload);
                break; // 达到最高阈值，直接退出循环
            }
        }
        if (!insertList.isEmpty()) {
            dorisJdbcWriter.batchInsert(insertList);
        }
    }

    public List<EsAppInfo> findAppInfoByCompanyId(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", "1"));
        // 新增应用在架的条件
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("all_channel_down_total").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    private LinkedHashMap<String,Long> getMonthDownTotal(String appId) throws IOException {
        SearchRequest searchRequest = new SearchRequest("zy_masp_package_index");

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(0);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("app_id.keyword", appId));
        sourceBuilder.query(boolQuery);

        // ===== 月聚合 =====
        DateHistogramAggregationBuilder monthlyAgg =
                AggregationBuilders.dateHistogram("monthly")
                        .field("publish_time")
                        .calendarInterval(DateHistogramInterval.MONTH)
                        .format("yyyy-MM")
                        .order(BucketOrder.key(true));

        // ===== nested 聚合 =====
        NestedAggregationBuilder nestedAgg =
                AggregationBuilders.nested("channels", "channel_list");

        // ===== 按渠道分组 =====
        TermsAggregationBuilder byChannelAgg =
                AggregationBuilders.terms("by_channel")
                        .field("channel_list.channel_id.keyword")
                        .size(10000);

        // ===== 每个渠道取最大下载 =====
        MaxAggregationBuilder maxDownloadAgg =
                AggregationBuilders.max("max_download")
                        .field("channel_list.download_count");

        // ===== 把每个渠道的最大值求和 =====
        PipelineAggregationBuilder sumBucketAgg =
                PipelineAggregatorBuilders.sumBucket(
                        "monthly_total_download",
                        "by_channel>max_download"
                );

        // ===== 组装结构 =====
        byChannelAgg.subAggregation(maxDownloadAgg);
        nestedAgg.subAggregation(byChannelAgg);
        nestedAgg.subAggregation(sumBucketAgg);
        monthlyAgg.subAggregation(nestedAgg);
        sourceBuilder.aggregation(monthlyAgg);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Histogram monthly = response.getAggregations().get("monthly");

        LinkedHashMap<String,Long> resultMap = new LinkedHashMap<>();
        for (Histogram.Bucket bucket : monthly.getBuckets()) {
            String month = bucket.getKeyAsString();
            ParsedNested channels = bucket.getAggregations().get("channels");
            ParsedSimpleValue totalDownload = channels.getAggregations().get("monthly_total_download");
            double value = totalDownload.value();
            resultMap.put(month,(long) value);
        }
        return resultMap;
    }

}
