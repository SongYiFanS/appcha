package cn.ijiami.appcha.service.impl;

import java.math.BigDecimal;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.constant.RedisStrConstant;

import cn.ijiami.appcha.entity.statistics.AppEveMonthIndexInfo;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms.Bucket;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Min;
import org.elasticsearch.search.aggregations.metrics.MinAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.VersionSafeRisk;
import cn.ijiami.appcha.service.IEntDigRiskService;
import cn.ijiami.appcha.service.INegativeEvaluationService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.company.detail.VersionLogoEnum;
import cn.ijiami.common.vo.company.detail.CompanyDataVo;
import cn.ijiami.common.vo.company.detail.IndustryAverageDataVO;
import cn.ijiami.common.vo.company.detail.UnifiedMetricResponseVo;
import cn.ijiami.common.vo.company.detail.chart.IndustryCategoryVo;
import cn.ijiami.common.vo.company.detail.chart.LineChartDataVo;
import cn.ijiami.common.vo.company.detail.chart.VersionSafeRiskVo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liwei
 * @version 1.0
 * <p>
 * 负面评价服务实现类
 * </p>
 * @since 2025/02/27
 */
@Service
@Slf4j
public class NegativeEvaluationServiceImpl implements INegativeEvaluationService {
    @Autowired
    private IElasticSearchDao elasticSearchDao;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private IEntDigRiskService entDigRiskService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public LineChartDataVo getNegativeEvaluationData(CompanyDetailDto companyDetailDto) throws ParseException {
        // 获取当前月份的前6个月份
        List<String> offsetMonthNums = this.generateLabels();
        // 获取过去六个月的数据
        // 获取企业App数据
        //企业app数据
        List<CompanyDataVo> companyDataVo = new ArrayList<>();

        // 准备折线图数据
        // 创建折线图数据对象
        LineChartDataVo result = new LineChartDataVo();

        String updateTime = getUpdateTime(companyDetailDto);
        // 设置更新时间
        result.setUpdateTime(DateUtils.dateFormatConvert(updateTime));
        // 设置企业数据
        result.setCompanyData(companyDataVo);


        //查询企业下app的负面评价占比
        fetchCompanyData(companyDetailDto, companyDataVo);
        if(StringUtils.isNotEmpty(companyDetailDto.getIndustrySecondId())){
            // es桶聚合同行业近6个月的负面评价贱婢的行业均值、行业最优
            Map<String, IndustryAverageDataVO> esAggsSafeRisk = esAggsNegativeEvaluation(companyDetailDto, offsetMonthNums);
            //行业均值
            IndustryAverageDataVO industryAverageDataVO = esAggsSafeRisk.get("avg");
            //行业最优
            IndustryAverageDataVO industryBestDataVo = esAggsSafeRisk.get("min");

            // 设置行业均值数据
            result.setIndustryAverageData(industryAverageDataVO);
            // 设置行业最优数据
            result.setIndustryBestData(industryBestDataVo);
        }


//        // 进行月份过滤
//        List<EveryMonthNegativeEvaluation> filledCompanyData = fillMissingMonths(companyData);
//        // 组装行业均值数据
//        fetchIndustryAverageData(filledCompanyData,industryAverageDataVO);
//        // 组装行业最优数据
//        fetchIndustryBestData(filledCompanyData,industryBestDataVo);
//        // 资产负面评价占比行业排名
//        Double industryRankData = fetchIndustryRankData(companyDetailDto);
        // 数据更新时间


//        //获取相同行业和类型相同的数字资产的企业总数
//        long totalCompanies=countCompaniesByIndustryAndAppType(companyDetailDto.getIndustrySecondId(),String.valueOf(companyDetailDto.getAppTypeEnum().getValue()));
//        // 计算行业排名
//        double industryRanking = (1 - ((industryRankData - 1) / totalCompanies)) * 100;
//        industryRanking = Math.round(industryRanking * 100.0) / 100.0;
//        // 转换数据
//        // 转换企业APP数据
//        List<NegativeEvaluationVo> companyDataVo = convertToVo(companyData);
//        // 转换行业均值数据
//        List<NegativeEvaluationVo> industryAverageDataVo = convertToVo(industryAverageData);
//        // 转换行业最优数据
//        List<NegativeEvaluationVo> industryBestDataVo = convertToVo(industryBestData);


        // 设置行业排名
//        // v1.1.1需求优化：负面评价占比-企业指数在行业中的排名（前端处理，这里废弃）
//        lineChartData.setIndustryRanking(extractRanking(companyDetailDto.getCompanyInfoId(), "负面评价比例"));
        // 返回折线图数据
        return result;
    }


    private Map<String, IndustryAverageDataVO> esAggsNegativeEvaluation(CompanyDetailDto companyDetailDto, List<String> offsetMonthNums) {

        Map<String, IndustryAverageDataVO> result = new HashMap<>();
        IndustryAverageDataVO avgResult = new IndustryAverageDataVO();
        avgResult.setLabel("同类均值");
        List<Double> avgData = new ArrayList<>();
        avgResult.setData(avgData);
        IndustryAverageDataVO minResult = new IndustryAverageDataVO();
        minResult.setLabel("同类最优");
        List<Double> minData = new ArrayList<>();
        minResult.setData(minData);

        result.put("avg", avgResult);
        result.put("min", minResult);

        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            //相同行业
            if (StringUtils.isNotBlank(companyDetailDto.getIndustrySecondId())) {
                boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
            }
            //相同apptype
            if (null != companyDetailDto.getAppTypeEnum()) {
                boolQueryBuilder.must(QueryBuilders.termQuery("app_type", companyDetailDto.getAppTypeEnum().getValue()));
            }
            //组装桶聚合
            NestedAggregationBuilder nested = AggregationBuilders.nested("nested", "exposure_nested");
            TermsAggregationBuilder terms = AggregationBuilders.terms("terms").field("exposure_nested.month");
            nested.subAggregation(terms);
            AvgAggregationBuilder avg = AggregationBuilders.avg("avg").field("exposure_nested.eve_month_negative_evaluation_ratio");
            terms.subAggregation(avg);
            MinAggregationBuilder min = AggregationBuilders.min("min").field("exposure_nested.eve_month_negative_evaluation_ratio");
            terms.subAggregation(min);

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                    .query(boolQueryBuilder)
                    .aggregation(nested)
                    .size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX).source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();

            Nested aggsNested = aggregations.get("nested");
            if (null == aggsNested || null == aggsNested.getAggregations().get("terms")) {
                // 如果当前月份在现有数据中不存在，添加一个 为 0 的新条目
                avgData.add(0.0);
                avgData.add(0.0);
                avgData.add(0.0);
                avgData.add(0.0);
                avgData.add(0.0);
                avgData.add(0.0);
                minData.add(0.0);
                minData.add(0.0);
                minData.add(0.0);
                minData.add(0.0);
                minData.add(0.0);
                minData.add(0.0);
                return result;
            }
            Terms aggsTerms = aggsNested.getAggregations().get("terms");
            // 遍历 VersionLogoEnum 中的所有版本号
            for (String mouthNum : offsetMonthNums) {
                Bucket bucketByKey = aggsTerms.getBucketByKey(mouthNum);
                if (null == bucketByKey) {
                    // 如果当前月份在现有数据中不存在，添加一个 为 0 的新条目
                    avgData.add(0.0);
                    minData.add(0.0);
                } else {
                    //因为页面展示的是百分比，所以这里的值*100
                    Avg aggsAvg = bucketByKey.getAggregations().get("avg");
                    if (null == aggsAvg) {
                        avgData.add(0.0);
                    } else {
                        avgData.add(DoubleToBigDecimalUtil.formatToBigDecimal(NumberUtil.mul(aggsAvg.getValue(), 100), 2).doubleValue());
                    }
                    Min minAvg = bucketByKey.getAggregations().get("min");
                    if (null == minAvg) {
                        minData.add(0.0);
                    } else {
                        minData.add(DoubleToBigDecimalUtil.formatToBigDecimal(NumberUtil.mul(minAvg.getValue(), 100), 2).doubleValue());
                    }
                }
            }

        } catch (Exception e) {
            log.error("", e);
        }
        return result;
    }

    /**
     * 获取公司的二级行业分类
     *
     * @param companyId 公司的ID
     * @return 行业分类值对象的列表
     */
    @Override
    public List<IndustryCategoryVo> getCompanyIndustryCategories(String companyId) {
        if (companyId == null) {
            throw new IllegalArgumentException("公司ID不能为空");
        }

        // 构建查询条件
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.boolQuery()
                        .should(QueryBuilders.nestedQuery("bussiness_subject_id",
                                QueryBuilders.boolQuery()
                                        .must(QueryBuilders.termQuery("bussiness_subject_id.id", companyId)), ScoreMode.None))
                        .should(QueryBuilders.nestedQuery("develop_subject_id",
                                QueryBuilders.boolQuery()
                                        .must(QueryBuilders.termQuery("develop_subject_id.id", companyId)), ScoreMode.None)))
                .must(QueryBuilders.existsQuery("economy_industry_info.id"));
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyId);
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	queryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	queryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }

        // 构建聚合查询
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.aggregation(AggregationBuilders.terms("industry_ids")
                .field("economy_industry_info.industry_second_id.keyword")
                .subAggregation(AggregationBuilders.terms("industry_names")
                        .field("economy_industry_info.industry_second_name.keyword")));

        // 执行查询
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("执行搜索查询时出错", e);
        }

        // 解析聚合结果
        Set<IndustryCategoryVo> industryCategoriesSet = new HashSet<>();
        Terms industryIds = searchResponse.getAggregations().get("industry_ids");
        for (Terms.Bucket industryIdBucket : industryIds.getBuckets()) {
            String industryId = industryIdBucket.getKeyAsString();
            Terms industryNames = industryIdBucket.getAggregations().get("industry_names");
            for (Terms.Bucket industryNameBucket : industryNames.getBuckets()) {
                String industryName = industryNameBucket.getKeyAsString();
                IndustryCategoryVo category = new IndustryCategoryVo();
                category.setId(industryId);
                category.setName(industryName);
                industryCategoriesSet.add(category);
            }
        }

        log.info("Total industry categories found: {}", industryCategoriesSet.size());

        return new ArrayList<>(industryCategoriesSet);
    }

    @Override
    public LineChartDataVo getSafeRiskLineData(CompanyDetailDto companyDetailDto) throws ParseException {
        // 获取过去六个月的数据
        // 获取企业App数据
        List<VersionSafeRiskVo> companyData = fetchCompanySafeRiskData(companyDetailDto);
        // 进行月份过滤
        List<VersionSafeRiskVo> filledCompanyData;
//        if (companyData.size()>0) {
//             filledCompanyData = fillMissingVersions(companyData);
//        }else {
//            filledCompanyData=null;
//        }
        filledCompanyData = fillMissingVersions(companyData);

        // 准备折线图数据
        // 创建折线图数据对象
        LineChartDataVo lineChartData = new LineChartDataVo();

        String updateTime = getUpdateTime(companyDetailDto);
        // 设置更新时间
        lineChartData.setUpdateTime(DateUtils.dateFormatConvert(updateTime));
        // 设置企业数据
        lineChartData.setCompanySafeRiskData(companyData);


        // es查询风险数的行业均值、行业最优
        if (StringUtils.isNotEmpty(companyDetailDto.getIndustrySecondId())) {
            Map<String, List<VersionSafeRiskVo>> esAggsSafeRisk = esAggsSafeRisk(companyDetailDto);
            // 获取行业均值数据
//        List<VersionSafeRiskVo> industryAverageData = fetchSafeRiskAverageData(filledCompanyData);
            List<VersionSafeRiskVo> industryAverageData = esAggsSafeRisk.get("avg");
            // 获取行业最优数据
//        List<VersionSafeRiskVo> industryBestData = fetchsafeRiskBestData(filledCompanyData);
            List<VersionSafeRiskVo> industryBestData = esAggsSafeRisk.get("min");
            // 设置行业均值数据
            lineChartData.setSafeRiskAverageData(industryAverageData);
            // 设置行业最优数据
            lineChartData.setSafeRiskBestData(industryBestData);
        }

//        // 数据资产行业排名
//        Double industryRankData = fetchSafeRiskRanking(companyDetailDto);
        // 数据更新时间

//        //获取相同行业和类型相同的数字资产的企业总数
//        long totalCompanies=countCompaniesByIndustryAndAppType(companyDetailDto.getIndustrySecondId(),String.valueOf(companyDetailDto.getAppTypeEnum().getValue()));
//        // 计算行业排名
//        double industryRanking = (1 - ((industryRankData - 1) / totalCompanies)) * 100;
//        if (industryRanking != 0) {
//            industryRanking = Math.round(industryRanking * 100.0) / 100.0;
//        }
//        // 转换数据
//        // 转换企业APP数据
//        List<NegativeEvaluationVo> companyDataVo = convertToVo(companyData);
//        // 转换行业均值数据
//        List<NegativeEvaluationVo> industryAverageDataVo = convertToVo(industryAverageData);
//        // 转换行业最优数据
//        List<NegativeEvaluationVo> industryBestDataVo = convertToVo(industryBestData);


        // 设置行业排名
//        // v1.1.1需求优化：使用安全风险-企业指数在行业中的排名（前端处理，这里废弃）
//        lineChartData.setSafeRiskRanking(extractRanking(companyDetailDto.getCompanyInfoId(), "安全风险"));
        // 返回折线图数据
        return lineChartData;
    }

    private Map<String, List<VersionSafeRiskVo>> esAggsSafeRisk(CompanyDetailDto companyDetailDto) {

        Map<String, List<VersionSafeRiskVo>> result = new HashMap<>();
        List<VersionSafeRiskVo> avgResult = new ArrayList<>();
        List<VersionSafeRiskVo> minResult = new ArrayList<>();
        result.put("avg", avgResult);
        result.put("min", minResult);

        try {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            //相同行业
            if (StringUtils.isNotBlank(companyDetailDto.getIndustrySecondId())) {
                boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
            }
            //相同apptype
            if (null != companyDetailDto.getAppTypeEnum()) {
                boolQueryBuilder.must(QueryBuilders.termQuery("app_type", companyDetailDto.getAppTypeEnum().getValue()));
            }

            //组装桶聚合
            NestedAggregationBuilder nested = AggregationBuilders.nested("nested", "safe_risk.version_safe_risk");
            TermsAggregationBuilder terms = AggregationBuilders.terms("terms").field("safe_risk.version_safe_risk.version_logo");
            nested.subAggregation(terms);

            FilterAggregationBuilder filter = AggregationBuilders.filter("filter", QueryBuilders.rangeQuery("safe_risk.version_safe_risk.safe_risk_count").gt(0));
            terms.subAggregation(filter);

            AvgAggregationBuilder avg = AggregationBuilders.avg("avg").field("safe_risk.version_safe_risk.safe_risk_count");
            filter.subAggregation(avg);
            MinAggregationBuilder min = AggregationBuilders.min("min").field("safe_risk.version_safe_risk.safe_risk_count");
            filter.subAggregation(min);

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                    .query(boolQueryBuilder)
                    .aggregation(nested)
                    .size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX).source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();

            Nested aggsNested = aggregations.get("nested");
            if (null == aggsNested || null == aggsNested.getAggregations().get("terms")) {
                for (VersionLogoEnum version : VersionLogoEnum.values()) {
                    // 如果版本号在现有数据中不存在，添加一个 safeRiskCount 为 0 的新条目
                    VersionSafeRiskVo missingVersion = new VersionSafeRiskVo();
                    missingVersion.setVersion(version.getCode());
                    missingVersion.setSafeRiskCount(0);
                    avgResult.add(missingVersion);
                    minResult.add(missingVersion);
                }
                return result;
            }
            Terms aggsTerms = aggsNested.getAggregations().get("terms");
            // 遍历 VersionLogoEnum 中的所有版本号
            for (VersionLogoEnum version : VersionLogoEnum.values()) {
                Bucket bucketByKey = aggsTerms.getBucketByKey(version.getCode().toString());
                if (null == bucketByKey) {
                    // 如果版本号在现有数据中不存在，添加一个 safeRiskCount 为 0 的新条目
                    VersionSafeRiskVo missingVersion = new VersionSafeRiskVo();
                    missingVersion.setVersion(version.getCode());
                    missingVersion.setSafeRiskCount(0);
                    avgResult.add(missingVersion);
                    minResult.add(missingVersion);
                } else {
                    Filter filterAggregation = bucketByKey.getAggregations().get("filter");
                    if (null == filterAggregation) {
                        // 如果版本号在现有数据中不存在，添加一个 safeRiskCount 为 0 的新条目
                        VersionSafeRiskVo missingVersion = new VersionSafeRiskVo();
                        missingVersion.setVersion(version.getCode());
                        missingVersion.setSafeRiskCount(0);
                        avgResult.add(missingVersion);
                        minResult.add(missingVersion);
                    } else {
                        Avg aggsAvg = filterAggregation.getAggregations().get("avg");
                        VersionSafeRiskVo avgVo = new VersionSafeRiskVo();
                        avgVo.setVersion(version.getCode());
                        if (null == aggsAvg) {
                            avgVo.setSafeRiskCount(0);
                        } else {
                            avgVo.setSafeRiskCount((int) aggsAvg.value());
                        }
                        avgResult.add(avgVo);

                        Min minAgg = filterAggregation.getAggregations().get("min");
                        VersionSafeRiskVo minVo = new VersionSafeRiskVo();
                        minVo.setVersion(version.getCode());
                        if (null == minAgg) {
                            minVo.setSafeRiskCount(0);
                        } else {
                            minVo.setSafeRiskCount((int) minAgg.value());
                        }
                        minResult.add(minVo);
                    }


                }
            }

        } catch (Exception e) {
            log.error("", e);
        }
        return result;
    }

    private Double extractRanking(String companyInfoId, String drciType) {
        try {
            Map<String, Object> dataList = entDigRiskService.calculateCompanyMetrics(companyInfoId);
            if (dataList == null || dataList.isEmpty()) {
                return null;
            }
            @SuppressWarnings("unchecked")
            List<UnifiedMetricResponseVo> list = (List<UnifiedMetricResponseVo>) dataList.get("list");
            return list.stream()
                    .filter(item -> drciType.equals(item.getName()))
                    .findFirst()
                    .map(UnifiedMetricResponseVo::getAttr3)
                    .orElse(null);
        } catch (ServiceException | ParseException e) {
            log.error("extractRanking error,companyInfoId: {}, drciType: {}", companyInfoId, drciType, e);
            return null;
        }
    }

    /**
     * 获取半年月份
     *
     * @return
     */
    @Override
    public List<String> generateLabels() {
        List<String> labels = new ArrayList<>();
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("M");

        for (int i = 6; i >= 1; i--) {
            LocalDate pastMonth = currentDate.minusMonths(i);
            labels.add(pastMonth.format(formatter));
        }

        return labels;
    }

    private Double fetchSafeRiskRanking(CompanyDetailDto companyDetailDto) {
        // 构建查询条件
        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.nestedQuery("number_assets_company_industry_ranking",
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.termQuery("number_assets_company_industry_ranking.industry_id", companyDetailDto.getIndustrySecondId()))
                                .must(QueryBuilders.termQuery("number_assets_company_industry_ranking.app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue()))),
                        ScoreMode.None));

        // 构建聚合查询
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.aggregation(AggregationBuilders.nested("nested_ranking", "number_assets_company_industry_ranking")
                .subAggregation(AggregationBuilders.terms("industry_ranking")
                        .field("number_assets_company_industry_ranking.industry_id.keyword")
                        .subAggregation(AggregationBuilders.terms("app_type_ranking")
                                .field("number_assets_company_industry_ranking.app_type.keyword")
                                .subAggregation(AggregationBuilders.avg("avg_safe_risk_count")
                                        .field("number_assets_company_industry_ranking.safe_risk_count"))
                                .subAggregation(AggregationBuilders.min("min_register_time")
                                        .field("register_time")))));

        // 执行查询
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        searchRequest.source(searchSourceBuilder);

        SearchResponse searchResponse;
        try {
            searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("执行搜索查询时出错", e);
        }

        // 解析查询结果
        Aggregations aggregations = searchResponse.getAggregations();
        Nested nestedRanking = aggregations.get("nested_ranking");
        Terms industryRanking = nestedRanking.getAggregations().get("industry_ranking");
        List<Double> safeRiskCounts = new ArrayList<>();
        for (Terms.Bucket industryBucket : industryRanking.getBuckets()) {
            Terms appTypeRanking = industryBucket.getAggregations().get("app_type_ranking");
            for (Terms.Bucket appTypeBucket : appTypeRanking.getBuckets()) {
                Avg avgSafeRiskCount = appTypeBucket.getAggregations().get("avg_safe_risk_count");
                safeRiskCounts.add(avgSafeRiskCount.getValue());
            }
        }

        // 获取当前公司的安全风险个数
        Double currentCompanySafeRiskCount = safeRiskCounts.isEmpty() ? 0.0 : safeRiskCounts.get(0);

        // 排序并计算排名
        safeRiskCounts.sort(Comparator.reverseOrder());
        int rank = safeRiskCounts.indexOf(currentCompanySafeRiskCount) + 1;

        return (double) rank;
    }


    private List<VersionSafeRiskVo> fetchsafeRiskBestData(List<VersionSafeRiskVo> companyData) {
        if (companyData == null) {
            return null;
        }
        // 用于存储每个版本的安全风险值
        Map<Integer, List<Integer>> versionRiskValues = new HashMap<>();

        for (VersionSafeRiskVo data : companyData) {
            versionRiskValues
                    .computeIfAbsent(data.getVersion(), k -> new ArrayList<>())
                    .add(data.getSafeRiskCount());
        }

        List<VersionSafeRiskVo> result = new ArrayList<>();

        // 计算每个版本的行业最优值（最小值）
        for (Map.Entry<Integer, List<Integer>> entry : versionRiskValues.entrySet()) {
            Integer version = entry.getKey();
            List<Integer> riskValues = entry.getValue();
            int bestRisk = riskValues.stream().distinct().mapToInt(Integer::intValue).min().orElse(0);

            VersionSafeRiskVo bestRiskVo = new VersionSafeRiskVo();
            bestRiskVo.setVersion(version);
            bestRiskVo.setSafeRiskCount(bestRisk);
            result.add(bestRiskVo);
        }

        return result;
    }

    private List<VersionSafeRiskVo> fetchSafeRiskAverageData(List<VersionSafeRiskVo> companyData) {
        if (companyData == null) {
            return null;
        }

        // 用于存储每个版本的安全风险值
        Map<Integer, List<Integer>> versionRiskValues = new HashMap<>();

        for (VersionSafeRiskVo data : companyData) {
            versionRiskValues
                    .computeIfAbsent(data.getVersion(), k -> new ArrayList<>())
                    .add(data.getSafeRiskCount());
        }

        List<VersionSafeRiskVo> result = new ArrayList<>();

        // 计算每个版本的行业均值
        for (Map.Entry<Integer, List<Integer>> entry : versionRiskValues.entrySet()) {
            Integer version = entry.getKey();
            List<Integer> riskValues = entry.getValue();
            double averageRisk = riskValues.stream().distinct().mapToInt(Integer::intValue).average().orElse(0.0);

            VersionSafeRiskVo averageRiskVo = new VersionSafeRiskVo();
            averageRiskVo.setVersion(version);
            averageRiskVo.setSafeRiskCount((int) averageRisk);
            result.add(averageRiskVo);
        }

        return result;
    }

    private List<VersionSafeRiskVo> fetchCompanySafeRiskData(CompanyDetailDto companyDetailDto) {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //相同行业
        if (StringUtils.isNotBlank(companyDetailDto.getIndustrySecondId())) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        //相同企业
        if (StringUtils.isNotBlank(companyDetailDto.getCompanyInfoId())) {
            BoolQueryBuilder shouldQueryBuilder = QueryBuilders.boolQuery();
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("bussiness_subject_id",
                    QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("develop_subject_id",
                    QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            boolQueryBuilder.must(shouldQueryBuilder);
            // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
            if(CollectionUtils.isEmpty(members)) {
            	//如何没有符合条件的Id，这里一条也不让查询出来
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
            }else {
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
            }
        }
        //相同apptype
        if (null != companyDetailDto.getAppTypeEnum()) {
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", companyDetailDto.getAppTypeEnum().getValue()));
        }
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(PageRequest.of(0, 10000))
                .withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC),
                        SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"safe_risk", "id", "name","suspected_to_be"}, null))
                .build();
        SearchHits<EsAppLifeIndex> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);

        List<VersionSafeRiskVo> result = new ArrayList<>();
        if (searchHits.hasSearchHits()) {
            List<EsAppLifeIndex> collect = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .filter(temp -> null != temp.getSafeRisk())
                    .collect(Collectors.toList());
            for (EsAppLifeIndex esAppLifeIndex : collect) {
                List<VersionSafeRisk> versionSafeRiskList = esAppLifeIndex.getSafeRisk().getVersionSafeRiskList();
                if (CollectionUtils.isEmpty(versionSafeRiskList)) {
                    continue;
                }
                versionSafeRiskList = versionSafeRiskList.stream()
                        .sorted(Comparator.comparingInt(VersionSafeRisk::getVersionLogo))
                        .collect(Collectors.toList());
                for (VersionSafeRisk versionSafeRisk : versionSafeRiskList) {
                    VersionSafeRiskVo vo = new VersionSafeRiskVo();
                    vo.setAppId(esAppLifeIndex.getId());
                    vo.setAppName(esAppLifeIndex.getName());
                    vo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
                    vo.setSafeRiskCount(versionSafeRisk.getSafeRiskCount());
                    vo.setVersion(versionSafeRisk.getVersionLogo());
                    result.add(vo);
                }
            }
        }
        return result;
    }


    private List<VersionSafeRiskVo> fillMissingVersions(List<VersionSafeRiskVo> companyData) {
        List<VersionSafeRiskVo> filledData = new ArrayList<>();
        Set<Integer> existingVersions = new HashSet<>();

        // 收集现有数据中版本号
        for (VersionSafeRiskVo data : companyData) {
            existingVersions.add(data.getVersion());
        }

        // 遍历 VersionLogoEnum 中的所有版本号
        for (VersionLogoEnum version : VersionLogoEnum.values()) {
            if (!existingVersions.contains(version.getCode())) {
                // 如果版本号不在现有数据中，添加一个 safeRiskCount 为 0 的新条目
                VersionSafeRiskVo missingVersion = new VersionSafeRiskVo();
                missingVersion.setVersion(version.getCode());
                missingVersion.setSafeRiskCount(0);
                filledData.add(missingVersion);
            }
        }

        // 添加现有数据到 filledData
        filledData.addAll(companyData);

        // 按版本号排序
        filledData.sort(Comparator.comparing(VersionSafeRiskVo::getVersion));

        return filledData;
    }

    private void fetchCompanyData(CompanyDetailDto companyDetailDto, List<CompanyDataVo> companyDataVoList) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //相同行业
        if (StringUtils.isNotBlank(companyDetailDto.getIndustrySecondId())) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        //相同企业
        if (StringUtils.isNotBlank(companyDetailDto.getCompanyInfoId())) {
            BoolQueryBuilder shouldQueryBuilder = QueryBuilders.boolQuery();
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("bussiness_subject_id",
                    QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("develop_subject_id",
                    QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            boolQueryBuilder.must(shouldQueryBuilder);
        }
        //相同apptype
        if (null != companyDetailDto.getAppTypeEnum()) {
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", companyDetailDto.getAppTypeEnum().getValue()));
        }
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(PageRequest.of(0, 10000))
                .withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC),
                        SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"app_brand_exposure", "id", "name","suspected_to_be"}, null))
                .build();
        SearchHits<EsAppLifeIndex> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);

        if (searchHits.hasSearchHits()) {
            List<EsAppLifeIndex> collect = searchHits.getSearchHits().stream()
                    .map(SearchHit::getContent)
                    .filter(temp -> null != temp.getAppEveMonthIndexInfo())
                    .collect(Collectors.toList());
            for (EsAppLifeIndex esAppLifeIndex : collect) {
                List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
                if (CollectionUtils.isEmpty(appEveMonthIndexInfoList)) {
                    continue;
                }
                CompanyDataVo companyDataVo = new CompanyDataVo();
                companyDataVo.setLabel(esAppLifeIndex.getName());
                companyDataVo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
                companyDataVo.setData(
                        appEveMonthIndexInfoList.stream()
                                .map(temp -> {
                                    Double ratio = temp.getEveMonthNegativeEvaluationRatio();
                                    if (ratio == null) {
                                        return null;
                                    }
                                    return DoubleToBigDecimalUtil
                                            .formatToBigDecimal(ratio, 2)
                                            .doubleValue();
                                })
                                .collect(Collectors.toList())
                );
                companyDataVoList.add(companyDataVo);
            }
        }
    }


    /**
     * 获取最新的更新时间
     *
     * @param companyDetailDto 公司详情数据传输对象
     * @return 最新的更新时间
     */
    public String getUpdateTime(CompanyDetailDto companyDetailDto) throws ParseException {

        BoolQueryBuilder queryBuilder = QueryBuilders.boolQuery();
        //相同行业
        if (StringUtils.isNotBlank(companyDetailDto.getIndustrySecondId())) {
            queryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        //相同企业
        if (StringUtils.isNotBlank(companyDetailDto.getCompanyInfoId())) {
            BoolQueryBuilder shouldQueryBuilder = QueryBuilders.boolQuery();
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("bussiness_subject_id",
                    QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            shouldQueryBuilder.should(QueryBuilders.nestedQuery("develop_subject_id",
                    QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            queryBuilder.must(shouldQueryBuilder);
            // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
            if(CollectionUtils.isEmpty(members)) {
            	//如何没有符合条件的Id，这里一条也不让查询出来
            	queryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
            }else {
            	queryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
            }
        }
        //相同apptype
        if (null != companyDetailDto.getAppTypeEnum()) {
            queryBuilder.must(QueryBuilders.termQuery("app_type", companyDetailDto.getAppTypeEnum().getValue()));
        }

        // 构建查询并按修改时间倒序排序
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(queryBuilder);
        searchSourceBuilder.sort(SortBuilders.fieldSort(EsAppInfoConstant.FIELD_DOWNLOAD_COUNT).order(SortOrder.DESC));
        searchSourceBuilder.from(0);
        searchSourceBuilder.size(1);

        // 执行查询
        SearchResult searchResult;
        try {
            searchResult = elasticSearchDao.search(EsInfoConstant.FILED_APP_LIFE_INDEX, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("执行搜索查询时出错", e);
        }

        // 获取第一个结果的修改时间
        JsonObject jsonObject = searchResult.getJsonObject();
        JsonArray hitsArray = jsonObject.getAsJsonObject("hits").getAsJsonArray("hits");
        if (hitsArray.size() > 0) {
            JsonObject firstHit = hitsArray.get(0).getAsJsonObject().getAsJsonObject("_source");
            if (firstHit.has("modify_time")) {
                return firstHit.get("modify_time").getAsString();
            }
        }
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }


}