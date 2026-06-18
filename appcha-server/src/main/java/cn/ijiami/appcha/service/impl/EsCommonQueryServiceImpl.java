package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.service.EsCommonQueryService;
import cn.ijiami.appcha.util.MonthUtil;
import cn.ijiami.common.vo.influence.MonthAggregationData;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Max;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/*** @ClassName EsCommonAvgServiceImpl
 * @Description TODO
 * @Author dds
 * @Date 2025/6/4 10:37
 */
@Slf4j
@Service
public class EsCommonQueryServiceImpl implements EsCommonQueryService {

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    private static final Logger logger = LoggerFactory.getLogger(EsCommonQueryServiceImpl.class);

    @Override
    public List<MonthAggregationData> fetchSafeRiskAverageData(String avgField, String nestedAggFieldPath, String nestedAggField, String index, BoolQueryBuilder boolQueryBuilder) throws IOException {


        NestedAggregationBuilder aggregation = AggregationBuilders.nested("nested_agg", nestedAggFieldPath)
                .subAggregation(
                        AggregationBuilders.terms("group_by_month").field(nestedAggFieldPath + "." + nestedAggField)
                                .size(6)
                                .subAggregation(AggregationBuilders.avg("avg").field(nestedAggFieldPath + "." + avgField))
                                .subAggregation(AggregationBuilders.max("max").field(nestedAggFieldPath + "." + avgField)));

        // 构造搜索请求
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQueryBuilder);
        sourceBuilder.aggregation(aggregation);
        sourceBuilder.size(0);

        SearchRequest searchRequest = new SearchRequest(index);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Nested nested = response.getAggregations().get("nested_agg");
        Terms byMonth = nested.getAggregations().get("group_by_month");
        List<MonthAggregationData> monthAggregationDataList = new ArrayList<>();
        for (Terms.Bucket bucket : byMonth.getBuckets()) {
            String month = bucket.getKeyAsString();
            Avg avgAgg = bucket.getAggregations().get("avg");
            Max maxAgg = bucket.getAggregations().get("max");
            Double rawValue = avgAgg.getValue();
            BigDecimal avgAggs = BigDecimal.ZERO;
            if (!(Double.isInfinite(rawValue) || Double.isNaN(rawValue))) {
                // 处理无效值，例如返回默认值 0
                avgAggs = BigDecimal.valueOf(avgAgg.getValue());
            }
            log.info("Average——value:{} ", avgAggs);
            BigDecimal maxAggs = BigDecimal.ZERO;
            double maxValue = maxAgg.getValue();
            if (!(Double.isInfinite(maxValue) || Double.isNaN(maxValue))) {
                maxAggs = BigDecimal.valueOf(maxValue);
            }

            MonthAggregationData monthAggregationData = MonthAggregationData.builder()
                    .month(Integer.parseInt(month))
                    .max(maxAggs)
                    .avg(avgAggs)
                    .build();
            monthAggregationDataList.add(monthAggregationData);
        }
        if (!CollectionUtils.isEmpty(monthAggregationDataList)) {
            // monthAggregationDatas基于month转map
            Map<Integer, MonthAggregationData> monthAggregationDataMap = monthAggregationDataList.stream()
                    .collect(Collectors.toMap(MonthAggregationData::getMonth, monthAggregationData1 -> monthAggregationData1));
            Set<Integer> months = monthAggregationDataMap.keySet();
            List<Integer> monthSort = MonthUtil.monthSort(months);
            // 根据排序的结果来呈现数据
            monthAggregationDataList = monthSort.stream().map(month -> monthAggregationDataMap.get(month)).collect(Collectors.toList());
        }
        return monthAggregationDataList;
    }

    @Override
    public BigDecimal calculateRankSelectIndustry(String industryId, String fieldKey, Object targetValue, String registerKey, String registerTime, String industryGradeId, String index, Boolean greaterThan) throws IOException {
        // 判断 targetValue 是否=0 或者为空
        SearchRequest searchRequest = new SearchRequest(index);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //数字资产更新间隔从小到大排序

        if (StringUtils.isNotEmpty(industryId)) {
            boolQueryBuilder.must(QueryBuilders.termQuery(industryGradeId, industryId));
        }
        //排除 null 和 <=0 的数据
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.rangeQuery(fieldKey).gt(0));
        should.should(QueryBuilders.existsQuery(fieldKey));
        boolQueryBuilder.must(should);

        sourceBuilder.query(boolQueryBuilder);
        sourceBuilder.sort(fieldKey, SortOrder.ASC);
        sourceBuilder
                .trackTotalHits(true)
                .size(0);
        searchRequest.source(sourceBuilder);
        SearchResponse responseTotal = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        if (responseTotal.getHits().getTotalHits().value == 0) {
            return BigDecimal.ZERO;
        }
        // 获取总数
        long count = responseTotal.getHits().getTotalHits().value;
        if (greaterThan) {
            boolQueryBuilder.must(QueryBuilders.rangeQuery(fieldKey).gt(targetValue));
        } else {
            boolQueryBuilder.must(QueryBuilders.rangeQuery(fieldKey).lt(targetValue));
        }
        //boolQueryBuilder.must(QueryBuilders.rangeQuery(fieldKey).lt(targetValue));
        SearchResponse responseRank = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        // 取数过程中,如果是从大到小,那么 大于我的数据总数 + 1 就是我的排名 - 1是公式需求 (1 - (排名-1)/同主行业企业总数)*100)
        // 取数过程如果是从小到大，那么小于我的总数 + 1 就等我我的排名,
        long countRank = responseRank.getHits().getTotalHits().value + 1 - 1;
        return (BigDecimal.ONE.subtract(BigDecimal.valueOf(countRank).divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP))).multiply(new BigDecimal(100));
    }

    /**
     * 统计二级行业相关指标的均值
     */
    @Override
    public BigDecimal countIndustryAverage(String industrySecondId, String index, String field,int scale) {
        // 基于二级行业查询出对应的企业
        BoolQueryBuilder queryIndustryBuilder = QueryBuilders.boolQuery();
        queryIndustryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));

        // 添加平均值聚合 - 使用传入的field参数
        AvgAggregationBuilder avgAgg = AggregationBuilders.avg("avg_agg").field(field);

        // 设置搜索索引（重要）
        SearchRequest searchRequest = new SearchRequest(index);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(queryIndustryBuilder);
        sourceBuilder.aggregation(avgAgg);
        searchRequest.source(sourceBuilder);

        // 执行查询并解析结果
        try {
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Avg avg = response.getAggregations().get("avg_agg");
            double rawValue = avg.getValue();
            if (Double.isInfinite(rawValue) || Double.isNaN(rawValue)) {
                log.warn("avg aggregation result is invalid: {}", rawValue);
                return BigDecimal.ZERO;
            }
            log.info("Average——value:{} ", avg.getValue());
            // 增加空值检查
            return BigDecimal.valueOf(avg.getValue()).setScale(scale, RoundingMode.HALF_UP);
        } catch (IOException | org.elasticsearch.ElasticsearchException e) {
            // 建议添加日志记录
            return BigDecimal.ZERO;
        }
    }

    @Override
    public Map<Integer, HashMap<String, Double>> getAppBrandExposureMaxAndAvg(String industryId, String appType, String fieldId, int scale) {
        try {
            Map<Integer, HashMap<String, Double>> resultMap = new HashMap<>();
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                    .filter(QueryBuilders.termQuery("app_type.keyword", appType));
            NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("exposure_nested", "app_brand_exposure")
                    .subAggregation(
                            AggregationBuilders.terms("by_month")
                                    .field("app_brand_exposure.month")
                                    .size(6)
                                    .subAggregation(AggregationBuilders.avg("avg").field(fieldId))
                                    .subAggregation(AggregationBuilders.max("max").field(fieldId)));
            // 构造搜索请求
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.query(boolQuery);
            sourceBuilder.aggregation(nestedAgg);
            sourceBuilder.size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
            searchRequest.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Nested nested = response.getAggregations().get("exposure_nested");
            Terms byMonth = nested.getAggregations().get("by_month");
            for (Terms.Bucket bucket : byMonth.getBuckets()) {
                String month = bucket.getKeyAsString();
                Avg avgAgg = bucket.getAggregations().get("avg");
                Max maxAgg = bucket.getAggregations().get("max");
                HashMap<String, Double> map = new HashMap<>();
                map.put("avg",formatDouble(avgAgg.getValue(),scale));
                map.put("max",formatDouble(maxAgg.getValue(),scale));
                resultMap.put(Integer.parseInt(month),map);
            }
            return resultMap;
        } catch (IOException e) {
           log.error("获取app每月指标信息最大值跟均值异常：{}",e.getMessage());
        }
        return null;
    }

    public double formatDouble(Double value,int scale) {
        if (value == null || !Double.isFinite(value)) {
            return 0.0;
        }
        BigDecimal original = BigDecimal.valueOf(value)
                .stripTrailingZeros();
        if (original.scale() > scale) {
            return original.setScale(scale, RoundingMode.HALF_UP).doubleValue();
        }
        return value;
    }
}
