package cn.ijiami.appcha.util;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.EsCompanyInfo;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.ParsedNested;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/*** @ClassName EsUtil
 * @Description TODO
 * @Author dds
 * @Date 2025/7/28 11:30
 */
@Slf4j
@Component
public class EsUtil {
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;


    public EsCompanyLifeIndex queryCompany(String companyCode) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyCode));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        List<SearchHit<EsCompanyLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.get(0).getContent();
    }

    /**
     * 基于公司编号- 查询公司下的所有app信息
     *
     * @param companyCode
     * @return
     */
    public List<EsAppInfo> queryAppByCompany(String companyCode) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.wildcardQuery("develop_subject_id.id.keyword", companyCode), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.wildcardQuery("bussiness_subject_id.id.keyword", companyCode), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        // 获取到 app信息
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }

    public List<EsAppInfo> queryAppByCompanyCleanData(String companyCode) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.wildcardQuery("develop_subject_id.id", companyCode), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.wildcardQuery("bussiness_subject_id.id.keyword", companyCode), ScoreMode.None));
        boolQueryBuilder.must(should);
        // 新增 条件 描述不能为空
        boolQueryBuilder.must(QueryBuilders.existsQuery("introduction"));
        // 新增条件 行业economy_industry_info.industry_second_id为空的数据
        boolQueryBuilder.mustNot(QueryBuilders.existsQuery("economy_industry_info"));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }

    /**
     * 基于公司编号- 获取公司下的所有app生命周期信息
     *
     * @param companyCode
     * @return
     */
    public List<EsAppLifeIndex> queryAppLifeIndex(String companyCode) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.wildcardQuery("develop_subject_id.id", companyCode), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.wildcardQuery("bussiness_subject_id.id.keyword", companyCode), ScoreMode.None));
        boolQueryBuilder.must(should);
        boolQueryBuilder.must(QueryBuilders.existsQuery("id"));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();

        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        List<SearchHit<EsAppLifeIndex>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }


    public EsAppInfo queryAppById(String appId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", appId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();
        if (CollectionUtils.isEmpty(searchHits)) {
            return null;
        }
        return searchHits.get(0).getContent();
    }

    /**
     * 根据索引，指定字段进行聚合
     *
     * @param industrySecondId 行业id
     * @param field            索引字段
     * @param netstat          是否为数组
     * @param sonField         子字段
     * @return 返回聚合sum的结果
     */
    public BigDecimal queryIndustryAggregation(String industrySecondId, String field, Boolean netstat, String sonField) {
        try {
            // 构建查询条件
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            // 行业分类
            boolQueryBuilder.must(QueryBuilders.nestedQuery(
                    "category_list",
                    QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, industrySecondId),
                    ScoreMode.None
            ));
            org.elasticsearch.action.search.SearchRequest searchRequest = new org.elasticsearch.action.search.SearchRequest(EsAppInfoConstant.INDEX_NAME);
            org.elasticsearch.search.builder.SearchSourceBuilder searchSourceBuilder = new org.elasticsearch.search.builder.SearchSourceBuilder();

            // 设置查询条件
            searchSourceBuilder.query(boolQueryBuilder);
            // 设置不返回文档内容，只返回聚合结果
            searchSourceBuilder.size(0);
            // 根据netstat参数决定聚合字段的格式
            String aggregationField = field;
            if (netstat) {
                // 如果是数组字段，则使用子字段进行聚合
                aggregationField = field + "." + sonField;

                // 添加sum聚合
                org.elasticsearch.search.aggregations.AggregationBuilder aggregation = AggregationBuilders
                        .nested("nested_agg", field)
                        .subAggregation(AggregationBuilders.sum("sum_agg").field(aggregationField));

                searchSourceBuilder.aggregation(aggregation);
            } else {
                searchSourceBuilder.aggregation(AggregationBuilders.sum("sum_agg").field(aggregationField));
            }
            searchRequest.source(searchSourceBuilder);
            // 执行查询
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            // 获取聚合结果
            if (searchResponse.getAggregations() != null) {
                if (netstat) {
                    // 处理嵌套聚合的结果
                    org.elasticsearch.search.aggregations.bucket.nested.ParsedNested nestedAgg =
                            searchResponse.getAggregations().get("nested_agg");
                    if (nestedAgg != null) {
                        Sum sumAgg =
                                nestedAgg.getAggregations().get("sum_agg");
                        return BigDecimal.valueOf(sumAgg.getValue());
                    }
                } else {
                    // 处理普通聚合的结果
                    Sum sumAgg =
                            searchResponse.getAggregations().get("sum_agg");
                    return BigDecimal.valueOf(sumAgg.getValue());
                }
            }
            return BigDecimal.ZERO;
        } catch (Exception e) {
            // 异常处理，返回默认值
            log.error("查询Aggregation异常：{}", ExceptionMessage.getStackTrace(e));
            return BigDecimal.ZERO;
        }
    }


    /**
     * 统计行业下企业的总条数
     */
    public long countIndustryAppNum(String industrySecondId, Class<?> clazz) {
        BoolQueryBuilder queryIndustryBuilder = QueryBuilders.boolQuery();
        queryIndustryBuilder.must(QueryBuilders.termQuery("economy_industry_info.industry_second_id", industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(queryIndustryBuilder)
                .build();
        // 使用 elasticsearchRestTemplate 进行搜索并返回总条数
        return elasticsearchRestTemplate.count(searchQuery, clazz);
    }



    /**
     * 实现获取指定行业二级分类下的企业数量（通过ES聚合实现）
     *
     * @param industrySecondId 行业二级分类ID
     * @return 企业数量
     */
    public Integer queryAppByIndustrySecondId(String industrySecondId) {
        try {
            // 构建查询条件
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termQuery("economy_industry_info.industry_second_id", industrySecondId));

            // 创建搜索请求，使用正确的索引名称
            org.elasticsearch.action.search.SearchRequest searchRequest = new org.elasticsearch.action.search.SearchRequest("zy_masp_app_index");
            org.elasticsearch.search.builder.SearchSourceBuilder searchSourceBuilder = new org.elasticsearch.search.builder.SearchSourceBuilder();
            searchSourceBuilder.query(boolQueryBuilder);

            // 添加聚合 - 对 business_subject_id 和 develop_subject_id 进行聚合统计
            org.elasticsearch.search.aggregations.AggregationBuilder businessAgg = AggregationBuilders
                    .nested("business_agg", "bussiness_subject_id")
                    .subAggregation(AggregationBuilders.terms("business_ids").field("bussiness_subject_id.id.keyword"));

            org.elasticsearch.search.aggregations.AggregationBuilder developAgg = AggregationBuilders
                    .nested("develop_agg", "develop_subject_id")
                    .subAggregation(AggregationBuilders.terms("develop_ids").field("develop_subject_id.id.keyword"));

            searchSourceBuilder.aggregation(businessAgg);
            searchSourceBuilder.aggregation(developAgg);

            searchRequest.source(searchSourceBuilder);

            // 执行搜索
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            // 处理聚合结果
            Aggregations aggregations = searchResponse.getAggregations();
            if (aggregations == null) {
                return 0;
            }

            Set<String> uniqueIds = new HashSet<>();

            // 处理 business_subject_id 聚合结果
            org.elasticsearch.search.aggregations.bucket.nested.ParsedNested businessNested =
                    aggregations.get("business_agg");
            if (businessNested != null) {
                org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms businessTerms =
                        businessNested.getAggregations().get("business_ids");
                if (businessTerms != null) {
                    uniqueIds.addAll(businessTerms.getBuckets().stream()
                            .map(bucket -> bucket.getKeyAsString())
                            .filter(id -> id != null && !id.isEmpty())
                            .collect(Collectors.toSet()));
                }
            }

            // 处理 develop_subject_id 聚合结果
            org.elasticsearch.search.aggregations.bucket.nested.ParsedNested developNested =
                    aggregations.get("develop_agg");
            if (developNested != null) {
                org.elasticsearch.search.aggregations.bucket.terms.ParsedStringTerms developTerms =
                        developNested.getAggregations().get("develop_ids");
                if (developTerms != null) {
                    uniqueIds.addAll(developTerms.getBuckets().stream()
                            .map(bucket -> bucket.getKeyAsString())
                            .filter(id -> id != null && !id.isEmpty())
                            .collect(Collectors.toSet()));
                }
            }

            return uniqueIds.size();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    /**
     * 实现 获取 EsAppInfo 中 economy_industry_info.industry_second_id = 传入的industrySecondId 的数据
     *
     * @param industrySecondId 行业二级分类ID
     * @return 符合条件的 EsAppInfo 列表
     */
    public Integer queryAppByIndustrySecondIdNew(String industrySecondId) {
        // 构建查询条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();

        // 根据 economy_industry_info.industry_second_id 过滤数据
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "category_list",
                QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, industrySecondId),
                ScoreMode.None
        ));

        // 构建搜索查询
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"bussiness_subject_id", "develop_subject_id"}, null))
                .build();

        // 执行搜索
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        List<SearchHit<EsAppInfo>> searchHits = search.getSearchHits();

        // 如果结果为空，返回空列表
        if (CollectionUtils.isEmpty(searchHits)) {
            return 0;
        }

        List<EsAppInfo> esAppInfos = searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
        // 提取 esAppInfos 中 bussiness_subject_id 中的id, develop_subject_id 中的id 转成set
        Set<String> ids = new HashSet<>();
        for (EsAppInfo esAppInfo : esAppInfos) {
            if (!CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId())) {
                ids.add(esAppInfo.getBussinessSubjectId().get(0).getId());
                continue;
            }
            if (!CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId())) {
                ids.add(esAppInfo.getDevelopSubjectId().get(0).getId());
            }
        }
        return ids.size();
    }

    /**
     * 查询企业是否存在app_type为 1 ,2的应用
     */
    public boolean queryAppByAppType(String companyCode) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("company_code", companyCode));
       // boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", Lists.asList()));
        return Boolean.FALSE;

    }

    public long countAppIndustryCompanyNum(String industryId, String appType, int month) {
        try {
            BoolQueryBuilder filterQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(
                            "company_app_industry.industry_id.keyword",
                            industryId
                    ))
                    .must(QueryBuilders.termQuery(
                            "company_app_industry.app_type.keyword",
                            appType
                    ))
                    .must(QueryBuilders.termQuery(
                            "company_app_industry.month",
                            month
                    ));

            FilterAggregationBuilder filterAgg =
                    AggregationBuilders.filter("filter_count", filterQuery);

            NestedAggregationBuilder nestedAgg =
                    AggregationBuilders.nested(
                            "company_app_industry_nested",
                            "company_app_industry"
                    );

            nestedAgg.subAggregation(filterAgg);

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.aggregation(nestedAgg).size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);

            searchRequest.source(sourceBuilder);

            SearchResponse response =
                    restHighLevelClient.search(
                            searchRequest,
                            RequestOptions.DEFAULT
                    );

            Aggregations aggregations = response.getAggregations();
            ParsedNested nested = aggregations.get("company_app_industry_nested");
            ParsedFilter filter = nested.getAggregations().get("filter_count");
            return filter.getDocCount();
        } catch (IOException e) {
            return 0L;
        }
    }
}
