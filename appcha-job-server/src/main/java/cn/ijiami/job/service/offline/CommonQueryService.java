package cn.ijiami.job.service.offline;

import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.job.constant.*;
import cn.ijiami.job.entity.es.*;
import cn.ijiami.job.entity.statistics.*;
import cn.ijiami.job.util.CalculateUtils;
import cn.ijiami.job.util.DateTimeUtils;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Splitter;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.CardinalityAggregation;
import io.searchbox.core.search.aggregation.FilterAggregation;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.ScriptedMetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.core.TimeValue;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.NestedQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.*;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ijiami.job.constant.StrConstant.AGGSNAME;

/**
 * @author syf
 * @date 2025-7-31 15:40
 *
 * 公共查询方法
 */

@Service
public class CommonQueryService {

    private static final Logger logger = LoggerFactory.getLogger(CommonQueryService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private IElasticSearchDao elasticSearchDao;

    private final List<String> channelList = Arrays.asList("36", "63", "4", "647", "65", "60", "26", "1", "14", "355", "3");

    private static final String ANDROID = "1";

    private static final String IOS = "2";

    /**
     * 查询行业下app数
     *
     * @param id
     * @param appType
     * @return
     */
    public Long selectIndustryAppCount(String id, String appType) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "category_list", QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, id), ScoreMode.None));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).build();
        Long count = elasticsearchRestTemplate.count(searchQuery, EsAppInfo.class);
        return count;
    }


    /**
     * 查询企业下所有app,并根据名称去重后得到数量
     * @param companyId
     * @return
     */
    public Long selectCompanyAppCount(String companyId,boolean flag) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        if (flag){
            // 近2年的时间范围
            boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                    .gte("now-2y/d")
                    .lte("now/d"));
            // 新增应用在架的条件
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        }
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return 0L;
        }
        List<EsAppInfo> esAppInfoList = search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
        return (long) esAppInfoList.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(es -> {
                    String name = es.getName();
                    if (name == null) {
                        return "";
                    }
                    // iOS(type=2)：去掉 "-" 及后面
                    if ("2".equals(es.getAppType())) {
                        int idx = name.indexOf("-");
                        return idx > -1 ? name.substring(0, idx) : name;
                    }
                    return name;
                })).size();
    }

    public EsCompanyInfo findCompanyById(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyInfo> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public EsCompanyLifeIndex findAppchaCompanyById(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public EsAppLifeIndex findAppchaAppById(String appId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", appId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public EsAppInfo findEsAppById(String appId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", appId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public List<EsAppLifeIndex> findAppchaAppByCompanyId(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();
        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    public List<EsAppInfo> findAppInfoByCompanyId(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1","2"));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("all_channel_down_total").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name", "package_name", "cert_md5", "first_publish_time", "version_count", "economy_industry_info", "category_list", "latest_version_last_publish_time", "is_off_shelf"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    /**
     * 根据企业id获取近2年有更新的应用，并且根据下载量排序
     * @param companyId
     * @return
     */
    public List<EsAppInfo> getAndroidAppList(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", ANDROID));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("all_channel_down_total").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name", "package_name", "cert_md5", "first_publish_time", "version_count", "economy_industry_info", "category_list", "latest_version_last_publish_time", "is_off_shelf", "channel_list"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    /**
     * 根据企业id获取近2年在主流渠道有更新的应用，并根据下载量排序
     * @param companyId
     * @return
     */
    public List<EsAppInfo> getChannelAndroidAppList(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", ANDROID));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);

        BoolQueryBuilder channelNestedBool = QueryBuilders.boolQuery()
                .must(QueryBuilders.termsQuery("channel_list.channel_id", channelList))
                .must(QueryBuilders.rangeQuery("channel_list.latest_version_publish_time")
                        .gte("now-2y"));  // 两年内
        NestedQueryBuilder channelNestedQuery = QueryBuilders.nestedQuery(
                "channel_list",
                channelNestedBool,
                ScoreMode.None);
        boolQueryBuilder.must(channelNestedQuery);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSort(SortBuilders.fieldSort("all_channel_down_total").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name", "package_name", "cert_md5", "first_publish_time", "version_count", "economy_industry_info", "category_list", "latest_version_last_publish_time", "is_off_shelf", "channel_list"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    /**
     * 根据企业id获取应用列表  按照最新发版日期由近及远排序
     * @param companyId
     * @return
     */
    public List<EsAppInfo> getIosAppList(String companyId) {
        //查询企业下所有安卓app
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", IOS));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("latest_version_last_publish_time").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name", "package_name", "cert_md5", "first_publish_time", "version_count", "economy_industry_info", "category_list", "latest_version_last_publish_time", "is_off_shelf", "channel_list"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }


    public List<String> getCompanyCategoryIdList(String companyId){
        List<String> categoryIdList = new ArrayList<>();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1","2"));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("category_list",QueryBuilders.existsQuery("category_list.id"),ScoreMode.None));
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "category_list");
        TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("category_list.id.keyword").size(100);
        nestAggs.subAggregation(fieldAggs);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(nestAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        MetricAggregation aggregations = searchResult.getAggregations();
        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
        TermsAggregation termsAggregation = scriptedMetricAggregation.getTermsAggregation(AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
                //由于历史bug导致的脏数据，这里排除2008年前的发布时间
                categoryIdList.add(temp.getKeyAsString());
            }
        }
        return categoryIdList;
    }


    /**
     * 根据行业取企业最大值最小值，zy_masp_appcha_company
     *
     * @param industryId
     * @param field
     * @return
     * @throws IOException
     */
    public Map<String, Long> getCompanyMaxAndMin(String industryId, String field) throws IOException {
        Map<String, Long> resultMap = new HashMap<>();

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                .size(0)
                .query(QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                )
                .aggregation(AggregationBuilders.max("max_value").field(field))
                .aggregation(AggregationBuilders.min("min_value").field(field));

        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        //解析聚合结果
        Max maxDownload = response.getAggregations().get("max_value");
        Min minDownload = response.getAggregations().get("min_value");
        long maxValue = Double.isInfinite(maxDownload.getValue()) ? 0L : (long) maxDownload.getValue();
        long minValue = Double.isInfinite(minDownload.getValue()) ? 0L : (long) minDownload.getValue();
        resultMap.put("maxValue", maxValue);
        resultMap.put("minValue", minValue);
        return resultMap;
    }

    /**
     * 取行业最大值最小值，取zy_masp_appcha_app表数据
     *
     * @param industryId
     * @param appType
     * @param field
     * @return
     * @throws IOException
     */
    public Map<String, Long> getMaxAndMin1(String industryId, Integer appType, String field) throws IOException {
        Map<String, Long> resultMap = new HashMap<>();

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                .size(0)
                .query(QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                        .must(QueryBuilders.termQuery("app_type", appType))
                )
                .aggregation(AggregationBuilders.max("max_value").field(field))
                .aggregation(AggregationBuilders.min("min_value").field(field));

        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        //解析聚合结果
        Max maxDownload = response.getAggregations().get("max_value");
        Min minDownload = response.getAggregations().get("min_value");
        long maxValue = Double.isInfinite(maxDownload.getValue()) ? 0L : (long) maxDownload.getValue();
        long minValue = Double.isInfinite(minDownload.getValue()) ? 0L : (long) minDownload.getValue();
        resultMap.put("maxValue", maxValue);
        resultMap.put("minValue", minValue);
        return resultMap;
    }

    public BigDecimal calculateCompanyRanking(String industryId, String registerTime, String field, double index) throws IOException {
        if (index == 0.0){
            return BigDecimal.ZERO;
        }
        // 查询当前行业企业总数
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(
                        EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                .must(QueryBuilders.existsQuery(field)); // 去除空值

        Query query = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .build();
        long count = elasticsearchRestTemplate.count(query, EsCompanyLifeIndex.class);

        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);

        // Step 1: 指标值大于当前企业的数量
        BoolQueryBuilder gtQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                .must(QueryBuilders.rangeQuery(field).gt(index));

        countRequest.query(gtQuery);
        long gtCount = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT).getCount();

        // Step 2: 指标值等于当前企业 且 注册时间更早 的企业数量
        long eqEarlierCount = 0;
        if (registerTime != null && !registerTime.trim().isEmpty()) {
            BoolQueryBuilder eqEarlierQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                    .must(QueryBuilders.termQuery(field, index))
                    .must(QueryBuilders.rangeQuery("register_time").lt(registerTime));

            CountRequest eqEarlierRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
            eqEarlierRequest.query(eqEarlierQuery);
            eqEarlierCount = restHighLevelClient.count(eqEarlierRequest, RequestOptions.DEFAULT).getCount();
        }
        long rank = gtCount + eqEarlierCount + 1;
        return CalculateUtils.calculateAdvantagePercent(rank, count);
    }

    public boolean calculateCompanyRanking1(String industryId, String registerTime, String field,double index) throws IOException {
        if (index == 0.0){
            return false;
        }
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        // Step 1: 指标值大于当前企业的数量
        BoolQueryBuilder gtQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                .must(QueryBuilders.rangeQuery(field).gt(index));
        countRequest.query(gtQuery);
        long gtCount = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT).getCount();
        // Step 2: 指标值等于当前企业 且 注册时间更早 的企业数量
        long eqEarlierCount = 0;
        if (registerTime != null && !registerTime.trim().isEmpty()) {
            BoolQueryBuilder eqEarlierQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                    .must(QueryBuilders.termQuery(field, index))
                    .must(QueryBuilders.rangeQuery("register_time").lt(registerTime));

            CountRequest eqEarlierRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
            eqEarlierRequest.query(eqEarlierQuery);
            eqEarlierCount = restHighLevelClient.count(eqEarlierRequest, RequestOptions.DEFAULT).getCount();
        }
        long rank = gtCount + eqEarlierCount;
        if (rank < 100){
            return true;
        }
        return false;
    }

    /**
     * 计算所有渠道最早或最晚发布日期
     *
     * @param esAppInfo
     * @param flag
     * @return
     */
    public LocalDate selectAppPublishTime(EsAppInfo esAppInfo, Boolean flag) {
        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));
            boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.existsQuery("channel_list.publish_time"), ScoreMode.None));
            NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "channel_list");
            TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.publish_time").size(3).order(BucketOrder.key(flag));
            nestAggs.subAggregation(fieldAggs);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
            searchSourceBuilder.query(boolQueryBuilder).aggregation(nestAggs).size(0);
            SearchResult searchResult = elasticSearchDao.search(EsAppPackageInfoConstant.INDEX_NAME, EsAppPackageInfoConstant.TYPE, searchSourceBuilder.toString());
            MetricAggregation aggregations = searchResult.getAggregations();

            ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
            TermsAggregation termsAggregation = scriptedMetricAggregation.getTermsAggregation(AGGSNAME);
            List<TermsAggregation.Entry> buckets = termsAggregation.getBuckets();
            if (buckets.size() > 0) {
                for(TermsAggregation.Entry temp : buckets) {
                    //由于历史bug导致的脏数据，这里排除2008年前的发布时间
                    if (DateTimeUtils.dateFormatConvert(temp.getKeyAsString()).isBefore(LocalDate.of(2008, 1, 1)) ) {
                        continue;
                    }else {
                        return DateTimeUtils.dateFormatConvert(temp.getKeyAsString());
                    }
                }
            }
        }catch (Exception e){
            logger.error("应用计算所有渠道最早或最晚发布日期失败, appId={}", esAppInfo.getId(), e);
        }
        return null;
    }




    /**
     * 计算渠道最早发布日期，优先返回主流渠道
     *
     * @param esAppInfo
     * @return
     */
    public LocalDate selectAppPublishTimeLord(EsAppInfo esAppInfo, Boolean flag) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));
        // 2. 嵌套查询 channel_list
        BoolQueryBuilder channelListQuery = QueryBuilders.boolQuery()
                // publish_time 存在
                .must(QueryBuilders.existsQuery("channel_list.publish_time"))
                // id 在给定的 ids 列表中
                .must(QueryBuilders.termsQuery("channel_list.channel_id", StrConstant.AUTH_CHANNEL_ID_LIST));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", channelListQuery, ScoreMode.None));
        
        NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "channel_list");
        
        FilterAggregationBuilder filterAggs = AggregationBuilders.filter(AGGSNAME, QueryBuilders.termsQuery("channel_list.channel_id", StrConstant.AUTH_CHANNEL_ID_LIST));
        nestAggs.subAggregation(filterAggs);
        
        TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.publish_time").size(3).order(BucketOrder.key(flag));
        filterAggs.subAggregation(fieldAggs);
        
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(nestAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppPackageInfoConstant.INDEX_NAME, EsAppPackageInfoConstant.TYPE, searchSourceBuilder.toString());
        MetricAggregation aggregations = searchResult.getAggregations();

        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
        FilterAggregation filterAggregation = scriptedMetricAggregation.getFilterAggregation(AGGSNAME);
        TermsAggregation termsAggregation = filterAggregation.getTermsAggregation(AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
                //由于历史bug导致的脏数据，这里排除2008年前的发布时间
                if (DateTimeUtils.dateFormatConvert(temp.getKeyAsString()).isBefore(LocalDate.of(2008, 1, 1)) ) {
                    continue;
                }else {
                    return DateTimeUtils.dateFormatConvert(temp.getKeyAsString());
                }
            }
        }
        return null;
    }
    
    
    /**
     * 计算主流渠道的版本发布日数
     *
     * @param appId
     * @return
     */
    public Long selectAppAuthChannelVersionCount(String appId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", appId));
        // 2. 嵌套查询 channel_list
        BoolQueryBuilder channelListQuery = QueryBuilders.boolQuery()
                // id 在给定的 ids 列表中
                .must(QueryBuilders.termsQuery("channel_list.channel_id", StrConstant.AUTH_CHANNEL_ID_LIST));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", channelListQuery, ScoreMode.None));
        
        CardinalityAggregationBuilder fieldAggs = AggregationBuilders.cardinality(AGGSNAME).field("app_version.keyword");
        
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppPackageInfoConstant.INDEX_NAME, EsAppPackageInfoConstant.TYPE, searchSourceBuilder.toString());
        MetricAggregation aggregations = searchResult.getAggregations();

        CardinalityAggregation cardinalityAggregation = aggregations.getCardinalityAggregation(AGGSNAME);
        
        Long cardinality = cardinalityAggregation.getCardinality();
        return cardinality;
    }


    /**
     * 查询指定渠道发布的最早或最晚时间
     *
     * @param esAppInfo
     * @param channelId
     * @return
     */
    public LocalDate selectAppChannelPublishTime(EsAppInfo esAppInfo, String channelId, Boolean flag) {
        BoolQueryBuilder channelQuery = QueryBuilders.boolQuery();
        channelQuery.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));
        channelQuery.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", channelId), ScoreMode.None));
        channelQuery.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.existsQuery("channel_list.publish_time"), ScoreMode.None));
        NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "channel_list");
        FilterAggregationBuilder filterAggs = AggregationBuilders.filter(AGGSNAME, QueryBuilders.termQuery("channel_list.channel_id", channelId));
        TermsAggregationBuilder termAggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.publish_time").order(BucketOrder.key(flag)).size(3);
        filterAggs.subAggregation(termAggs);
        nestAggs.subAggregation(filterAggs);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(channelQuery).aggregation(nestAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppPackageInfoConstant.INDEX_NAME, EsAppPackageInfoConstant.TYPE, searchSourceBuilder.toString());
        MetricAggregation aggregations = searchResult.getAggregations();
        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
        FilterAggregation filterAggregation = scriptedMetricAggregation.getFilterAggregation(AGGSNAME);
        TermsAggregation termsAggregation = filterAggregation.getTermsAggregation(AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
                //由于历史bug导致的脏数据，这里排除2008年前的发布时间
                if (DateTimeUtils.dateFormatConvert(temp.getKeyAsString()).isBefore(LocalDate.of(2008, 1, 1)) ) {
                    continue;
                }else {
                    return DateTimeUtils.dateFormatConvert(temp.getKeyAsString());
                }
            }
        }
        return null;
    }

    /**
     * 计算所有入库时间最早或最晚时间
     *
     * @param esAppInfo
     * @return
     */
    public LocalDate selectAppCreateTime(EsAppInfo esAppInfo, SortOrder sortOrder) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));

        SortBuilder builder = new FieldSortBuilder("create_time");
        builder.order(sortOrder);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"create_time"}, null)).withSort(builder).build();
        Pageable page = PageRequest.of(0, 1);
        searchQuery.setPageable(page);

        SearchHits<EsAppPackageInfo> searchHits = this.elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
        if (searchHits.hasSearchHits()) {
            EsAppPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
            return DateTimeUtils.dateFormatConvert(esAppPackageInfo.getCreateTime());
        } else {
            return null;
        }
    }

    /**
     * 检测生态依赖度
     *
     * @param esAppLifeIndex
     * @param esAppInfo
     */
    public void selectDetectionImplantSdk(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        try {
            Set<String> appSdk = new HashSet<>();
            if (esAppInfo.getAppType().equals(ANDROID)) {
                List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
                AppChannelEntity appChannelEntity = downLoadMaxChannel(appChannelEntityList);
                if (appChannelEntity != null) {
                    //当前渠道按版本排序，查询有检测结果的版本号
                    String version = selectChannelExistDetectionVersion(esAppInfo, appChannelEntity.getChannelId());
                    if (version != null) {
                        BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
                        packageBool.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                        packageBool.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", appChannelEntity.getChannelId()), ScoreMode.None));
                        packageBool.must(QueryBuilders.termQuery("app_version", version));
                        packageBool.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));

                        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                                .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_list"}, null)).withPageable(PageRequest.of(0, 1)).build();

                        SearchHits<EsAppPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
                        if (searchHits.hasSearchHits()) {
                            EsAppPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
                            appSdk.addAll(esAppPackageInfo.getSdkList().stream().map(sdkEntity -> sdkEntity.getPackageName()).collect(Collectors.toList()));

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
                                        appSdk.addAll(sdkInfo.getPackageNames());
                                    }
                                }
                            } else {
                                //隐私检测按包名、签名找检测时间最近的
                                BoolQueryBuilder allPrivacyBool = QueryBuilders.boolQuery();
                                allPrivacyBool.must(QueryBuilders.termQuery("package_name", esAppInfo.getPackageName()));
                                allPrivacyBool.must(QueryBuilders.termQuery("sign_md5", esAppInfo.getCertMd5()));
                                allPrivacyBool.must(QueryBuilders.nestedQuery("sdk_info", QueryBuilders.existsQuery("sdk_info.id"), ScoreMode.None));
                                SortBuilder builder = new FieldSortBuilder("last_detection_time");
                                builder.order(SortOrder.DESC);

                                NativeSearchQuery allPrivacyQuery = new NativeSearchQueryBuilder()
                                        .withQuery(allPrivacyBool).withSourceFilter(new FetchSourceFilter(new String[]{"sdk_info.package_names"}, null)).withPageable(PageRequest.of(0, 1)).withSort(builder).build();
                                SearchHits<EsPrivaryDetectionInfo> priSearchHits = elasticsearchRestTemplate.search(allPrivacyQuery, EsPrivaryDetectionInfo.class);
                                if (priSearchHits.hasSearchHits()) {
                                    EsPrivaryDetectionInfo esPrivaryDetectionInfo = priSearchHits.getSearchHit(0).getContent();
                                    for (SdkInfo sdkInfo : esPrivaryDetectionInfo.getSdkInfo()) {
                                        if (!StrConstant.STR_SUSPECTED_SDK_CN.equals(sdkInfo.getTypeName()) && !CollectionUtils.isEmpty(sdkInfo.getPackageNames())) {
                                            appSdk.addAll(sdkInfo.getPackageNames());
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (esAppInfo.getAppType().equals(IOS)) {
                //ios只有安全检测
                List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
                if (!CollectionUtils.isEmpty(appChannelEntityList)) {
                    for (AppChannelEntity appChannelEntity : appChannelEntityList) {
                        String channelId = appChannelEntity.getChannelId();
                        //当前渠道按版本排序，查询有检测结果的版本号
                        String version = selectChannelExistDetectionVersion(esAppInfo, channelId);
                        if (version != null) {
                            BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
                            packageBool.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                            packageBool.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", appChannelEntity.getChannelId()), ScoreMode.None));
                            packageBool.must(QueryBuilders.termQuery("app_version", version));
                            packageBool.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));

                            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                                    .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_list"}, null)).withPageable(PageRequest.of(0, 1)).build();

                            SearchHits<EsAppPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
                            if (searchHits.hasSearchHits()) {
                                EsAppPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
                                appSdk.addAll(esAppPackageInfo.getSdkList().stream().map(sdkEntity -> sdkEntity.getPackageName()).collect(Collectors.toList()));
                            }
                            break;
                        }
                    }
                }
            }
            if(appSdk.size() > 0){
                esAppLifeIndex.setNumberAssetsImplantSdkApi(Long.valueOf(appSdk.size()));
                esAppLifeIndex.setNumberAssetsImplantSdkList(appSdk);
            }
        }catch (Exception e) {
            logger.error("应用生态依赖计算失败, appId={}", esAppInfo.getId(), e);
        }
    }

    /**
     * 查询渠道下有检测结果的版本号
     *
     * @param esAppInfo
     * @param channelId
     * @throws IOException
     */
    private String selectChannelExistDetectionVersion(EsAppInfo esAppInfo, String channelId) throws IOException {
        BoolQueryBuilder versionQuery = QueryBuilders.boolQuery();
        versionQuery.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));
        versionQuery.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", channelId), ScoreMode.None));
        versionQuery.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));
        TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(AGGSNAME).field("app_version.keyword");
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(versionQuery).aggregation(aggregationBuilder).size(0);
        SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
        SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Aggregations aggregations = search.getAggregations();
        Terms groupTerms = aggregations.get(AGGSNAME);
        List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
        if (versionList.size() > 0) {
            List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
            versions.sort((x1, x2) -> {
                String version1 = x1 != null ? x1.replace("V", "").replaceAll("\\u00A0", "") : "";
                String version2 = x2 != null ? x2.replace("V", "").replaceAll("\\u00A0", "") : "";
                return compare(version2, version1);
            });
            return versions.get(0);
        }
        return null;
    }


    /**
     * 取app下载量最大的渠道,如果下载量全为0，返回null
     */
    public AppChannelEntity downLoadMaxChannel(List<AppChannelEntity> appChannelEntityList) {
        //过滤下载量大于0的渠道
        if (appChannelEntityList == null || CollectionUtils.isEmpty(appChannelEntityList)) {
            return null;
        }
        List<AppChannelEntity> channelEntityList = appChannelEntityList.stream().filter(appChannelEntity -> appChannelEntity.getDownCount() != null && appChannelEntity.getDownCount() > 0).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(channelEntityList)) {
            //过滤出在主流渠道
            List<AppChannelEntity> authChannelList = channelEntityList.stream().filter(appChannelEntity -> channelList.contains(appChannelEntity.getChannelId())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(authChannelList)) {
                AppChannelEntity appChannelEntity = authChannelList.stream().max(Comparator.comparingLong(AppChannelEntity::getDownCount)).orElse(null);
                return appChannelEntity;
            } else {
                AppChannelEntity appChannelEntity = channelEntityList.stream().max(Comparator.comparingLong(AppChannelEntity::getDownCount)).orElse(null);
                return appChannelEntity;
            }
        } else {
            //过滤取一个主流渠道，如果还取不到则返回null
            List<AppChannelEntity> authChannelList = appChannelEntityList.stream().filter(appChannelEntity -> channelList.contains(appChannelEntity.getChannelId())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(authChannelList)) {
                return authChannelList.get(0);
            }
        }
        //先随机取一个渠道
        OptionalInt maxChannelId = appChannelEntityList.stream().mapToInt(channelEntity -> Integer.parseInt(channelEntity.getChannelId())).max();
        return appChannelEntityList.stream().filter(channelEntity -> channelEntity.getChannelId().equals(String.valueOf(maxChannelId.getAsInt()))).collect(Collectors.toList()).get(0);
    }



    /**
     * 半年更新频率
     *
     * @param esAppInfo
     * @param esAppLifeIndex
     * @return
     * @throws Exception
     */
    public void selectHalfYearUpdateFrequency(EsAppInfo esAppInfo, EsAppLifeIndex esAppLifeIndex) {
        try {
            LocalDate lastMonthDate = LocalDate.now().minusMonths(1);
            int lastMonth = lastMonthDate.getMonthValue();
            int year = lastMonthDate.getYear();
            Set<String> versionSet = new HashSet<>();
            NumberAssetsUpdateFrequency numberAssetsUpdateFrequency = new NumberAssetsUpdateFrequency();
            List<EveryMonthUpdateFrequency> everyMonthUpdateFrequencyList = new ArrayList<>();
            LocalDate channelStartDate = null;
            String channelId = "";
            if (esAppInfo.getAppType().equals(ANDROID)) {
                //android取下载量最大的渠道
                AppChannelEntity appChannelEntity = downLoadMaxChannel(esAppInfo.getChannelList());
                if (appChannelEntity != null) {
                    channelId = appChannelEntity.getChannelId();
                    //取该渠道近6个月发版量,判断该渠道首次出版时间
                    channelStartDate = selectAppChannelPublishTime(esAppInfo, appChannelEntity.getChannelId(), true);
                }
            } else if (esAppInfo.getAppType().equals(IOS)) {
                channelStartDate = selectAppPublishTime(esAppInfo, true);
            }
            List<Integer> currentMonth = DateTimeUtils.getCurrentMonthList();
            if (channelStartDate != null) {
                List<Integer> monthList = DateTimeUtils.getMonthList(channelStartDate);
                if (monthList.size() < 6) {
                    for (Integer month : currentMonth) {
                        if (monthList.contains(month)) {
                            continue;
                        }
                        EveryMonthUpdateFrequency everyMonthUpdateFrequency = new EveryMonthUpdateFrequency();
                        everyMonthUpdateFrequency.setMonth(month);
                        everyMonthUpdateFrequency.setNumberAssetsEveryMonthUpdateFrequency(Double.valueOf(0));
                        everyMonthUpdateFrequencyList.add(everyMonthUpdateFrequency);
                    }
                }
                List<Integer> aList = Arrays.asList(1, 3, 5, 7, 8, 10, 12);
                List<Integer> bList = Arrays.asList(4, 6, 9, 11);
                for (Integer month : monthList) {
                    String startTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-01 00:00:00";
                    String endTime = "";
                    if (aList.contains(month)) {
                        endTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-31 23:59:59";
                    }
                    if (bList.contains(month)) {
                        endTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-30 23:59:59";
                    }
                    if (month == 2 && Year.isLeap(year)) {
                        endTime = year + "-" + "0" + month + "-29 23:59:59";
                    }
                    if (month == 2 && !Year.isLeap(year)) {
                        endTime = year + "-" + "0" + month + "-28 23:59:59";
                    }
                    BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
                    boolQueryBuilder.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                    if (esAppInfo.getAppType().equals(ANDROID)) {
                        boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", channelId), ScoreMode.None));
                    }
                    boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.rangeQuery("channel_list.publish_time").gte(startTime).lte(endTime).format("yyyy-MM-dd HH:mm:ss"), ScoreMode.None));
                    TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(AGGSNAME).field("app_version.keyword");
                    SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(boolQueryBuilder).aggregation(aggregationBuilder).size(0);
                    SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
                    SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                    Aggregations aggregations = search.getAggregations();
                    Terms groupTerms = aggregations.get(AGGSNAME);
                    List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
                    EveryMonthUpdateFrequency everyMonthUpdateFrequency = new EveryMonthUpdateFrequency();
                    everyMonthUpdateFrequency.setMonth(month);
                    if (versionList.size() > 0) {
                        List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
                        everyMonthUpdateFrequency.setNumberAssetsEveryMonthUpdateFrequency(Double.valueOf(versions.size()));
                        versionSet.addAll(versions);
                    } else {
                        everyMonthUpdateFrequency.setNumberAssetsEveryMonthUpdateFrequency(Double.valueOf(0));
                    }
                    everyMonthUpdateFrequencyList.add(everyMonthUpdateFrequency);
                }
                BigDecimal result = new BigDecimal(versionSet.size()).divide(new BigDecimal(monthList.size()), 2, RoundingMode.HALF_UP);
                numberAssetsUpdateFrequency.setNumberAssetsHalfYearUpdateFrequency(result.doubleValue());
                numberAssetsUpdateFrequency.setEveryMonthUpdateFrequencyList(everyMonthUpdateFrequencyList);
                esAppLifeIndex.setNumberAssetsUpdateFrequency(numberAssetsUpdateFrequency);
            } else {
                numberAssetsUpdateFrequency.setNumberAssetsHalfYearUpdateFrequency(Double.valueOf(0));
                for (Integer month : currentMonth) {
                    EveryMonthUpdateFrequency everyMonthUpdateFrequency = new EveryMonthUpdateFrequency();
                    everyMonthUpdateFrequency.setMonth(month);
                    everyMonthUpdateFrequency.setNumberAssetsEveryMonthUpdateFrequency(Double.valueOf(0));
                    everyMonthUpdateFrequencyList.add(everyMonthUpdateFrequency);
                }
                numberAssetsUpdateFrequency.setEveryMonthUpdateFrequencyList(everyMonthUpdateFrequencyList);
                esAppLifeIndex.setNumberAssetsUpdateFrequency(numberAssetsUpdateFrequency);
            }
        }catch (Exception e) {
            logger.error("应用半年更新频率计算失败, appId={}", esAppInfo.getId(), e);
        }
    }

    /**
     * 企业半年更新频率
     *
     * @param esAppInfo
     * @return
     * @throws Exception
     */
    public Double selectCompanyHalfYearUpdateFrequency(EsAppInfo esAppInfo,AppChannelEntity appChannelEntity) throws Exception {
        LocalDate lastMonthDate = LocalDate.now().minusMonths(1);
        int lastMonth = lastMonthDate.getMonthValue();
        int year = lastMonthDate.getYear();
        Set<String> versionSet = new HashSet<>();
        //查询指定渠道发布的最早或最晚时间
        LocalDate channelStartDate = selectAppChannelPublishTime(esAppInfo, appChannelEntity.getChannelId(), true);
        if (channelStartDate != null) {
            List<Integer> monthList = DateTimeUtils.getMonthList(channelStartDate);
            List<Integer> aList = Arrays.asList(1, 3, 5, 7, 8, 10, 12);
            List<Integer> bList = Arrays.asList(4, 6, 9, 11);
            for (Integer month : monthList) {
                String startTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-01 00:00:00";
                String endTime = "";
                if (aList.contains(month)) {
                    endTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-31 23:59:59";
                }
                if (bList.contains(month)) {
                    endTime = (month > lastMonth ? year - 1 : year) + "-" + (month < 10 ? "0" + month : month) + "-30 23:59:59";
                }
                if (month == 2 && Year.isLeap(year)) {
                    endTime = year + "-" + "0" + month + "-29 23:59:59";
                }
                if (month == 2 && !Year.isLeap(year)) {
                    endTime = year + "-" + "0" + month + "-28 23:59:59";
                }
                BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
                boolQueryBuilder.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                if (esAppInfo.getAppType().equals(ANDROID)) {
                    boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", appChannelEntity.getChannelId()), ScoreMode.None));
                }
                boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.rangeQuery("channel_list.publish_time").gte(startTime).lte(endTime).format("yyyy-MM-dd HH:mm:ss"), ScoreMode.None));
                TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(AGGSNAME).field("app_version.keyword");
                SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(boolQueryBuilder).aggregation(aggregationBuilder).size(0);
                SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
                SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
                Aggregations aggregations = search.getAggregations();
                Terms groupTerms = aggregations.get(AGGSNAME);
                List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
                if (versionList.size() > 0) {
                    List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
                    versionSet.addAll(versions);
                }
            }
            if (versionSet.size() > 0){
                //查询代表性应用上架时间
                LocalDate firstPublishTime = selectAppPublishTime(esAppInfo, true);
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
                //最近半年日期/最近半年发版次数
                BigDecimal result = new BigDecimal(recentHalfYearDays).divide(new BigDecimal(versionSet.size()), 2, RoundingMode.HALF_UP);
                return result.doubleValue();
            }
            return null;
        }
        return null;
    }


    public List<AppEveMonthIndexInfo> selectAppEveMonthIndexInfoList(String appId){
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        queryBuilder.must(QueryBuilders.termQuery("_id", appId));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(queryBuilder);
        SearchResult searchResult = elasticSearchDao.search(EsInfoConstant.FILED_APP_LIFE_INDEX, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        JsonObject jsonObject = searchResult.getJsonObject();
        JsonArray hitsArray = jsonObject.getAsJsonObject("hits").getAsJsonArray("hits");
        List<AppEveMonthIndexInfo> oldAppEveMonthIndexInfoList = null;
        if (hitsArray.size() > 0) {
            JsonArray appEveMonthIndexInfoArray = hitsArray.get(0).getAsJsonObject().getAsJsonObject("_source").getAsJsonArray("app_brand_exposure");
            if (appEveMonthIndexInfoArray != null) {
                oldAppEveMonthIndexInfoList = JSONArray.parseArray(appEveMonthIndexInfoArray.toString(), AppEveMonthIndexInfo.class);
            }
        }
        return oldAppEveMonthIndexInfoList;
    }

    /**
     * 根据企业id查询应用下载量
     * @param companyId
     * @return
     * @throws Exception
     */
    public Long getSumAllChannelDownTotal(String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);

        SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQueryBuilder);
        sourceBuilder.size(0);

        SumAggregationBuilder aggregationBuilder = AggregationBuilders
                .sum("sum_download")
                .field("all_channel_down_total");
        sourceBuilder.aggregation(aggregationBuilder);
        searchRequest.source(sourceBuilder);
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        Aggregations aggregations = searchResponse.getAggregations();
        Sum sumAggregation = aggregations.get("sum_download");
        return sumAggregation == null ? 0L : (long) sumAggregation.getValue();
    }

    /**
     * 根据行业查询应用行业总下载量
     * @param industryId
     * @return
     * @throws Exception
     */
    public Long getSumIndustryIdAllChannelDownTotal(String industryId) throws Exception {
        SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        // 行业分类
        boolQuery.must(QueryBuilders.nestedQuery(
                        "category_list",
                        QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, industryId),
                        ScoreMode.None
                ));
        // 两年内有更新的应用
        boolQuery.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                        .gte("now-2y/d"));
        sourceBuilder.query(boolQuery);
        sourceBuilder.aggregation(AggregationBuilders.sum("down_total").field("all_channel_down_total"));
        sourceBuilder.size(0);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Aggregations aggregations = response.getAggregations();
        if (aggregations != null) {
            Sum sum = aggregations.get("down_total");
            return Math.round(sum.getValue());
        }
        return 0L;
    }

    /**
     * 根据企业ID获取应用类型统计
     * @param companyId
     * @return
     */
    public int getAppTypeCount(String companyId) {
        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            // 新增应用在架的条件
            boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
            should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
            boolQueryBuilder.must(should);
            CardinalityAggregationBuilder cardinalityAgg = AggregationBuilders
                    .cardinality("app_type_count")
                    .field("app_type.keyword");
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                    .query(boolQueryBuilder)
                    .aggregation(cardinalityAgg)
                    .size(0);  // 不返回具体文档
            SearchRequest searchRequest = new SearchRequest("zy_masp_app_index")
                    .source(searchSourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = response.getAggregations();
            if (aggregations != null) {
                Cardinality cardinality = aggregations.get("app_type_count");
                if (cardinality != null) {
                    return (int) cardinality.getValue();
                }
            }
            return 0;
        } catch (IOException e) {
            logger.error("根据企业ID获取应用类型错误:{}", e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 赋值企业指数计算时使用的代表性应用
     * @param esCompanyLifeIndex
     * @param appId
     * @param appType
     */
    public List<CompanyIndexRepresentativeApp> setCompanyIndexRepresentativeApp(EsCompanyLifeIndex esCompanyLifeIndex,String appId,String appType,String indexType){
        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList;
        if (null != esCompanyLifeIndex.getCompanyIndexRepresentativeApp()){
            companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
        }else {
            companyIndexRepresentativeAppList = new ArrayList<>();
        }
        CompanyIndexRepresentativeApp companyIndexRepresentativeApp = new CompanyIndexRepresentativeApp();
        companyIndexRepresentativeApp.setAppId(appId);
        companyIndexRepresentativeApp.setAppType(appType);
        companyIndexRepresentativeApp.setIndexType(indexType);
        companyIndexRepresentativeAppList.add(companyIndexRepresentativeApp);
        return companyIndexRepresentativeAppList;
    }

    /**
     * 数据填充
     * @param appEveMonthIndexInfoList
     * @param indexTypeEnum
     */
    public void dataFilling(List<AppEveMonthIndexInfo> appEveMonthIndexInfoList,CompanyIndexTypeEnum indexTypeEnum){
        if (appEveMonthIndexInfoList == null || appEveMonthIndexInfoList.isEmpty() || indexTypeEnum == null) {
            return;
        }
        int n = appEveMonthIndexInfoList.size();
        for (int i = 0; i < n; i++) {
            Object current = getAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(i), indexTypeEnum);
            if (current != null) {
                continue;
            }
            Object leftValue = null;
            int leftDist = Integer.MAX_VALUE;
            // 找左边最近非空
            for (int l = i - 1; l >= 0; l--) {
                Object v = getAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(l), indexTypeEnum);
                if (v != null) {
                    leftValue = v;
                    leftDist = i - l;
                    break;
                }
            }
            Object rightValue = null;
            int rightDist = Integer.MAX_VALUE;
            // 找右边最近非空
            for (int r = i + 1; r < n; r++) {
                Object v = getAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(r), indexTypeEnum);
                if (v != null) {
                    rightValue = v;
                    rightDist = r - i;
                    break;
                }
            }
            // 选择最近的
            if (leftValue != null && rightValue != null) {
                if (leftDist <= rightDist) {
                    setAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(i), indexTypeEnum, leftValue);
                } else {
                    setAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(i), indexTypeEnum, rightValue);
                }
            } else if (leftValue != null) {
                setAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(i), indexTypeEnum, leftValue);
            } else if (rightValue != null) {
                setAppEveMonthIndexInfoValue(appEveMonthIndexInfoList.get(i), indexTypeEnum, rightValue);
            }
        }
    }

    public void dataFillingCompanyExposureCount(List<CompanyEveMonthIndexInfo> companyEveMonthIndexInfoList){
        if (companyEveMonthIndexInfoList == null || companyEveMonthIndexInfoList.isEmpty()) {
            return;
        }
        int n = companyEveMonthIndexInfoList.size();
        for (int i = 0; i < n; i++) {
            Object current = companyEveMonthIndexInfoList.get(i).getEveMonthCompanyExposure();
            if (current != null) {
                continue;
            }
            Object leftValue = null;
            int leftDist = Integer.MAX_VALUE;
            // 找左边最近非空
            for (int l = i - 1; l >= 0; l--) {
                Object v = companyEveMonthIndexInfoList.get(l).getEveMonthCompanyExposure();
                if (v != null) {
                    leftValue = v;
                    leftDist = i - l;
                    break;
                }
            }
            Object rightValue = null;
            int rightDist = Integer.MAX_VALUE;
            // 找右边最近非空
            for (int r = i + 1; r < n; r++) {
                Object v = companyEveMonthIndexInfoList.get(r).getEveMonthCompanyExposure();
                if (v != null) {
                    rightValue = v;
                    rightDist = r - i;
                    break;
                }
            }
            // 选择最近的
            if (leftValue != null && rightValue != null) {
                if (leftDist <= rightDist) {
                    companyEveMonthIndexInfoList.get(i).setEveMonthCompanyExposure((Long) leftValue);
                } else {
                    companyEveMonthIndexInfoList.get(i).setEveMonthCompanyExposure((Long) rightValue);
                }
            } else if (leftValue != null) {
                companyEveMonthIndexInfoList.get(i).setEveMonthCompanyExposure((Long) leftValue);
            } else if (rightValue != null) {
                companyEveMonthIndexInfoList.get(i).setEveMonthCompanyExposure((Long) rightValue);
            }
        }
    }

    private Object getAppEveMonthIndexInfoValue(AppEveMonthIndexInfo info, CompanyIndexTypeEnum type) {
        if (info == null || type == null) {
            return null;
        }
        switch (type) {

            case BRAND_EXPOSURE:
                return info.getEveMonthBrandExposure();

            case USER_FEELING:
                return info.getEveMonthUserEvaluateScore();

            case NEGATIVE_EVALUATION_RATIO:
                return info.getEveMonthNegativeEvaluationRatio();

            case COMPANY_MARKET_SHARE:
                return info.getEveMonthMarketShare();

            case COMPANY_USER_ADD_SPEED:
                return info.getEveMonthUserAddSpeed();

            default:
                return null;
        }
    }



    private void setAppEveMonthIndexInfoValue(AppEveMonthIndexInfo info, CompanyIndexTypeEnum type, Object value) {
        switch (type) {
            case BRAND_EXPOSURE:
                info.setEveMonthBrandExposure((Long) value);
                break;
            case USER_FEELING:
                info.setEveMonthUserEvaluateScore((Double) value);
                break;
            case NEGATIVE_EVALUATION_RATIO:
                info.setEveMonthNegativeEvaluationRatio((Double) value);
                break;
            case COMPANY_MARKET_SHARE:
                info.setEveMonthMarketShare((Double) value);
                break;
            case COMPANY_USER_ADD_SPEED:
                info.setEveMonthUserAddSpeed((Double) value);
                break;
        }
    }

    /**
     * 对比两值大小
     *
     * @param v1
     * @param v2
     * @return
     */
    public static int compare(String v1, String v2) {
        List<String> v1List = new ArrayList<>(Splitter.on(".").splitToList(v1));
        List<String> v2List = new ArrayList<>(Splitter.on(".").splitToList(v2));
        long v1Sum = 0, v2Sum = 0;
        int v1Size = v1List.size(), v2Size = v2List.size();
        int size = Math.max(v1Size, v2Size);

        for (int i = 0; i < size; i++) {
            if (i < v1Size) {
                String string = v1List.get(i);
                v1Sum = getCharSum(string);
            }
            if (i < v2Size) {
                String string = v2List.get(i);
                v2Sum = getCharSum(string);
            }
            if (v1Sum < v2Sum) {
                return -1;
            } else if (v1Sum > v2Sum) {
                return 1;
            } else {
                v1Sum = 0;
                v2Sum = 0;
            }
        }
        return 0;
    }

    private static int getCharSum(String str) {
        int length = str.length(), sum = 0;
        char c = '0';
        for (int i = 0; i < length; i++) {
            c = str.charAt(i);
            if (c >= '0' && c <= '9') {
                sum = sum * 10 + (c - '0');//c-‘0’表示两者的ASCLL差值
            }
        }
        return sum;
    }

}
