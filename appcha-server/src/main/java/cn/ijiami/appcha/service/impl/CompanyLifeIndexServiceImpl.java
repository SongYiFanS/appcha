package cn.ijiami.appcha.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.ijiami.appcha.entity.statistics.*;
import cn.ijiami.appcha.mapper.CompanyMonthVariousIndicatorsScoreMapper;
import cn.ijiami.appcha.service.EsCommonQueryService;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviAiInterpretationService;
import cn.ijiami.appcha.util.DateUtil;
import cn.ijiami.appcha.util.MonthUtil;
import cn.ijiami.appcha.util.NumberFormatUtil;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.AssetSizeListDto;
import cn.ijiami.common.dto.PlatformPenetrateRatioDto;
import cn.ijiami.common.dto.TensionIndexDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.EnterpriseExposureDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.common.vo.*;
import cn.ijiami.common.vo.company.detail.CompanyVariousIndicatorsVo;
import cn.ijiami.common.vo.enums.IndexType;
import cn.ijiami.common.vo.enums.InfluenceType;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.ijiami.common.vo.influence.InfluenceVo;
import cn.ijiami.common.vo.influence.MonthAggregationData;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserVipService;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 处理公司相关的es数据集合查询
 *
 * @author mxn
 * @date 9:39 2025/2/28
 **/
@Service
public class CompanyLifeIndexServiceImpl extends EsBaseServiceImpl<EsCompanyLifeIndex> implements ICompanyLifeIndexService {
    private static final Logger logger = LoggerFactory.getLogger(AppLifeIndexServiceImpl.class);
    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private EsCommonQueryService esCommonQueryService;

    @Autowired
    private CompanyMonthVariousIndicatorsScoreMapper companyMonthVariousIndicatorsScoreMapper;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private IAppSearchService iAppSearchService;
    @Autowired
    private IEdviAiInterpretationService iEdviAiInterpretationService;
    @Autowired
    IUserVipService iUserVipService;


    @Override
    public EsCompanyLifeIndex getSelfCompanyInfo(CompanyDetailDto companyDetailDto) throws ServiceException {
        EsCompanyLifeIndex esCompanyLifeIndex = new EsCompanyLifeIndex();
        esCompanyLifeIndex.setId(companyDetailDto.getCompanyInfoId());
        return super.getById(esCompanyLifeIndex, EsCompanyLifeIndex.class);
    }

    @Override
    public List<EsCompanyLifeIndex> getSameIndutrysCompanyList(CompanyDetailDto companyDetailDto) throws ServiceException {
        //获取待清洗app集合数据 app类型+行业信息条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));
        if (companyDetailDto != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }

        NativeSearchQuery companyListQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        return super.queryForListData(companyListQuery, EsCompanyLifeIndex.class);
    }

    @Override
    public BigDecimal countAvgByField(String industrySecondId, String fieldKey) throws IOException {
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 1. 筛选条件组合
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (industrySecondId != null) {
            boolQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }
        //排除 null
        boolQuery.must(QueryBuilders.existsQuery(fieldKey));

        sourceBuilder.query(boolQuery);

        // 2. 平均值聚合
        AvgAggregationBuilder avgAgg = AggregationBuilders.avg("avg_number")
                .field(fieldKey);
        sourceBuilder.aggregation(avgAgg);

        // 3. 设置不返回原始文档（仅聚合）
        sourceBuilder.size(0);
        searchRequest.source(sourceBuilder);

        // 执行请求
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 4. 提取聚合结果
        Avg avgResult = response.getAggregations().get("avg_number");

        double rawValue = avgResult.getValue();

        // 检查是否为无穷大或NaN值
        if (Double.isInfinite(rawValue) || Double.isNaN(rawValue)) {
            logger.warn("avg aggregation result is invalid: {} for field: {}", rawValue, fieldKey);
            return BigDecimal.ZERO;
        }
        //保留4位小数
        double value = avgResult.getValue();
        if(Double.isInfinite(value)) {
            return BigDecimal.ZERO;
        }else {
            return NumberUtil.round(value, 4);
        }
//        int avgNumber = (int) (Math.round( * 100.0) / 100.0);
//        int avg = Math.max(avgNumber, 0);
//        return avg;
    }

    @Override
    public int calculateRank(String industrySecondId, String fieldKey, Double targetValue, String registerKey, String registerTime) throws IOException {
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //相同行业
        if (industrySecondId != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }
        // 企业注册时间从小到大排序
        BoolQueryBuilder eQuery = QueryBuilders.boolQuery();
        eQuery.must(QueryBuilders.termQuery(fieldKey, targetValue));
        if (StringUtils.isBlank(registerTime)) {
            eQuery.must(QueryBuilders.existsQuery(EsAppInfoConstant.FIELD_REGISTER_TIME));
        } else {
            eQuery.must(QueryBuilders.rangeQuery(EsAppInfoConstant.FIELD_REGISTER_TIME).lt(registerTime));
        }
        //排除 null 的数据
        boolQueryBuilder.must(QueryBuilders.existsQuery(fieldKey));
        //数字资产更新间隔、数字资产依赖数、数字资产半年更新频率 从小到大排序
        if ("number_assets_update_interval".equals(fieldKey) || "number_assets_implant_sdk_api".equals(fieldKey) || "number_assets_half_year_update_frequency".equals(fieldKey)) {
            BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
            shouldQuery.should(eQuery);
            shouldQuery.should(QueryBuilders.rangeQuery(fieldKey).lt(targetValue));
            boolQueryBuilder.must(shouldQuery);
            //排除等于0的数据
            boolQueryBuilder.must(QueryBuilders.rangeQuery(fieldKey).gt(0));
        } else {
            //从大到小排序
            BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
            shouldQuery.should(QueryBuilders.rangeQuery(fieldKey).gt(targetValue));
            shouldQuery.should(eQuery);
            boolQueryBuilder.must(shouldQuery);
        }


        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).build();

        long count = elasticsearchRestTemplate.count(searchQuery, EsCompanyLifeIndex.class);
        //计算排名：总数 + 1
        return (int) (count) + 1;
    }

    @Override
    public int countAvgByFieldSelectIndustry(String industryId, String fieldKey, String industryGrade) throws IOException {
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 1. 筛选条件组合
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        if (industryId != null) {
            boolQuery.must(QueryBuilders.termQuery(industryGrade, industryId));
        }
        //排除 null 和 <=0 的数据
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.rangeQuery(fieldKey).gt(0));
        should.should(QueryBuilders.existsQuery(fieldKey));
        boolQuery.must(should);

        sourceBuilder.query(boolQuery);

        // 2. 平均值聚合
        AvgAggregationBuilder avgAgg = AggregationBuilders.avg("avg_number")
                .field(fieldKey);
        sourceBuilder.aggregation(avgAgg);

        // 3. 设置不返回原始文档（仅聚合）
        sourceBuilder.size(0);
        searchRequest.source(sourceBuilder);

        // 执行请求
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 4. 提取聚合结果
        Avg avgResult = response.getAggregations().get("avg_number");
        //保留两位小数
        int avgNumber = (int) (Math.round(avgResult.getValue() * 100.0) / 100.0);
        int avg = Math.max(avgNumber, 0);
//        int newFuncAvg = Integer.parseInt(formatNumber(avgResult.getValue()));
//        logger.info(fieldKey+"聚合平均数计算:旧方案"+Math.max(avgNumber, 0));
//        logger.info(fieldKey+"聚合平均数计算:新方案"+Integer.parseInt(formatNumber(avgResult.getValue())));
        return avg;
    }

    @Override
    public int calculateRankByAppIndustry(String industryId, String fieldKey, Double targetValue) throws IOException {
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.nestedQuery(
                        "number_assets_company_industry_ranking", // 嵌套对象字段路径
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.termQuery("number_assets_company_industry_ranking.industry_id", industryId))
                                // 筛选生存率大于目标值
                                .must(QueryBuilders.rangeQuery("number_assets_company_industry_ranking." + fieldKey)
                                        .gt(targetValue))
                                // 排除无效数据
                                .must(QueryBuilders.existsQuery("number_assets_company_industry_ranking." + fieldKey))
                                .mustNot(QueryBuilders.rangeQuery("number_assets_company_industry_ranking." + fieldKey).lte(0)),
                        ScoreMode.None
                ));

        sourceBuilder.query(boolQuery)
                .sort("number_assets_company_industry_ranking." + fieldKey, SortOrder.DESC)
                .sort("create_time", SortOrder.DESC)
                .trackTotalHits(true)
                .size(0);
        countRequest.source(sourceBuilder);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        return (int) countResponse.getCount() + 1;
    }

    @Override
    public int calculateTotal(String industrySecondId, String fieldKey) throws IOException {
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        if (industrySecondId != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }

        if (fieldKey != null) {
            //排除 null 和 <=0 的数据
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.rangeQuery(fieldKey).gt(0));
            should.should(QueryBuilders.existsQuery(fieldKey));
            boolQueryBuilder.must(should);
        }

        sourceBuilder.query(boolQueryBuilder)
                .trackTotalHits(true)
                .size(0);
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        //行业公司总数
        long count = response.getHits().getTotalHits().value;
        return (int) (count);
    }

    @Override
    public int calculateTotalByAppIndustry(String industryId, String fieldKey) throws IOException {
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.nestedQuery(
                        "number_assets_company_industry_ranking",
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.termQuery("number_assets_company_industry_ranking.industry_id", industryId))
                                // 排除无效数据
                                .must(QueryBuilders.existsQuery("number_assets_company_industry_ranking." + fieldKey))
                                .mustNot(QueryBuilders.rangeQuery("number_assets_company_industry_ranking." + fieldKey).lte(0)),
                        ScoreMode.None
                ));

        sourceBuilder.query(boolQuery)
                .sort("number_assets_company_industry_ranking." + fieldKey, SortOrder.DESC)
                .sort("create_time", SortOrder.DESC)
                .trackTotalHits(true)
                .size(0);
        countRequest.source(sourceBuilder);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        return (int) countResponse.getCount();
    }

    /**
     * 应用规模维度列表 默认 当前数据倒推6个月
     *
     * @param assetSizeListDto
     * @return
     * @throws Exception
     */
    @Override
    public AssetSizeListVo assetSizeMonth(AssetSizeListDto assetSizeListDto) throws Exception {
        // step 1: 查询初企业的信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(assetSizeListDto.getCompanyName());
        if (Objects.isNull(esCompanyLifeIndex)) {
            // 设置为默认值
            logger.info("没有找打对应的企业{}", assetSizeListDto.getCompanyName());
            return AssetSizeListVo.builder().build();
        }
        List<CompanyAppIndustryEntity> companyAppIndustry = esCompanyLifeIndex.getCompanyAppIndustry();
        if (CollectionUtils.isEmpty(companyAppIndustry)) {
            // 设置为默认值
            logger.info("没有找到对应的行业-企业id为{}", assetSizeListDto.getCompanyName());
            return AssetSizeListVo.builder().build();
        }

        // 根据行业id过滤
        List<CompanyAppIndustryEntity> companyAppIndustrys = esCompanyLifeIndex.getCompanyAppIndustry().stream()
                .filter(item -> (StringUtils.isEmpty(assetSizeListDto.getIndustryId()) || item.getIndustryId().equals(assetSizeListDto.getIndustryId())) &&
                        item.getAppType().equals(assetSizeListDto.getAppType()))
                .collect(Collectors.toList());

        if (!StringUtils.isEmpty(assetSizeListDto.getIndustryId()) && CollectionUtils.isEmpty(companyAppIndustrys)) {
            // 设置为默认值
            logger.info("没有找到对应的appType-企业id为{}", assetSizeListDto.getCompanyName());
            return AssetSizeListVo.builder().build();
        }

        Set<Integer> months = esCompanyLifeIndex.getCompanyAppIndustry().stream().map(item -> item.getMonth()).collect(Collectors.toSet());
        List<Integer> monthSort = MonthUtil.monthSort(months);

        // 修复当appType为空时，没有数据
        if(StringUtils.isEmpty(assetSizeListDto.getIndustryId())) {
            //过滤后 把相同月份下的所有的行业资产数量相加
            Map<Integer, Integer> dataMap = companyAppIndustrys.stream()
                    .collect(Collectors.groupingBy(
                            CompanyAppIndustryEntity::getMonth,
                            Collectors.summingInt(CompanyAppIndustryEntity::getAssetsCount)
                    ));
            // 构造
            List<CompanyAppIndustryEntity> companyAppIndustryList = buildCompanyAppIndustryEntity(monthSort,assetSizeListDto.getAppType());

            List<AssetSizeInfoVo> assetSizeInfoVos = new ArrayList<>(companyAppIndustry.size());
            for (CompanyAppIndustryEntity companyAppIndustryEntity : companyAppIndustryList) {
                Integer assetsCount = dataMap.getOrDefault(companyAppIndustryEntity.getMonth(), 0);

                AssetSizeInfoVo assetSizeInfoVo = AssetSizeInfoVo.builder()
                        .month(companyAppIndustryEntity.getMonth())
                        .assetSize(assetsCount).build();
                assetSizeInfoVos.add(assetSizeInfoVo);
            }

            /*PlatformPenetrateRatioDto platformPenetrateRatioDto = PlatformPenetrateRatioDto.builder()
                    .companyId(esCompanyLifeIndex.getId())
                    .build();
            PlatformAssetsNumVo platformAssetsNumVo = iAppSearchService.platformPenetrateRatio(platformPenetrateRatioDto);
            Integer AssetsNum = null;
            switch (assetSizeListDto.getAppType()){
                case "1":
                    AssetsNum = platformAssetsNumVo.getAndroidAssetsNum();
                    break;
                case"2":
                    AssetsNum = platformAssetsNumVo.getIosAssetsNum();
                    break;
                case "3":
                    AssetsNum = platformAssetsNumVo.getMiniAssetsNum();
                    break;
                case "4":
                    AssetsNum = platformAssetsNumVo.getPubAssetsNum();
                    break;
            }

            CompanyAppIndustryEntity lastCompanyAppIndustryEntity = companyAppIndustryList.get(monthSort.size()-1);
            // 把最后一个越设置成 iAppSearchService.platformPenetrateRatio中获取到的值
            logger.info("选择全部情况下，设置最后一个月 :{} 设置资产数量 {}",lastCompanyAppIndustryEntity.getMonth(), AssetsNum);
            lastCompanyAppIndustryEntity.setAssetsCount(AssetsNum);
            // 把修改好的数据赋值给companyAppIndustrys
            List<AssetSizeInfoVo> assetSizeInfoVos = new ArrayList<>(companyAppIndustry.size());
            for (CompanyAppIndustryEntity companyAppIndustryEntity : companyAppIndustryList) {
                AssetSizeInfoVo assetSizeInfoVo = AssetSizeInfoVo.builder()
                        .month(companyAppIndustryEntity.getMonth())
                        .assetSize(companyAppIndustryEntity.getAssetsCount()).build();
                assetSizeInfoVos.add(assetSizeInfoVo);
            }*/
            return AssetSizeListVo.builder().assetSizeInfoVos(assetSizeInfoVos).build();
        }

        // companyAppIndustrys 基于 month
        Map<Integer, List<CompanyAppIndustryEntity>> companyAppIndustryMaps = companyAppIndustrys.stream()
                .collect(Collectors.groupingBy(CompanyAppIndustryEntity::getMonth));
        List<CompanyAppIndustryEntity> companyAppIndustryEntityNew = new ArrayList<>();
        companyAppIndustryMaps.forEach((month, companyAppIndustryEntityList) -> {
            CompanyAppIndustryEntity companyAppIndustryEntity = companyAppIndustryEntityList.get(0);
            CompanyAppIndustryEntity oldCompanyAppIndustryEntity = new CompanyAppIndustryEntity();
            // 使用beanutils把companyAppIndustryEntity 的值copy给oldCompanyAppIndustryEntity
            BeanUtils.copyProperties(companyAppIndustryEntity, oldCompanyAppIndustryEntity);
            // 获取去重名称资产数相加
            Integer distinctNameAssetsCount = companyAppIndustryEntityList.stream().filter(item->Objects.nonNull(item.getDistinctNameAssetsCount()))
                    .mapToInt(CompanyAppIndustryEntity::getDistinctNameAssetsCount)
                    .sum();
            Integer AssetsCount = companyAppIndustryEntityList.stream().filter(item->Objects.nonNull(item.getAssetsCount()))
                    .mapToInt(CompanyAppIndustryEntity::getAssetsCount)
                    .sum();
            oldCompanyAppIndustryEntity.setDistinctNameAssetsCount(distinctNameAssetsCount);
            oldCompanyAppIndustryEntity.setAssetsCount(AssetsCount);
            companyAppIndustryEntityNew.add(oldCompanyAppIndustryEntity);
        });
        // 重新把companyAppIndustryEntityNew赋值给companyAppIndustrys
        companyAppIndustrys = companyAppIndustryEntityNew;

        if (CollectionUtils.isEmpty(companyAppIndustrys)) {
            logger.info("过滤行业后没有数据的-企业id为{}", assetSizeListDto.getCompanyName());
            return AssetSizeListVo.builder().build();
        }
        // companyAppIndustrys 根据月份转map
        Map<Integer, CompanyAppIndustryEntity> companyAppIndustryMap = companyAppIndustrys.stream()
                .collect(Collectors.toMap(CompanyAppIndustryEntity::getMonth, item -> item, (old, newItem) -> newItem));
        List<CompanyAppIndustryEntity> companyAppIndustryNew = new ArrayList<>();

        for(int i = 0; i < monthSort.size(); i++) {
            CompanyAppIndustryEntity companyAppIndustryEntity = companyAppIndustryMap.get(monthSort.get(i));
            if (null == companyAppIndustryEntity){
                CompanyAppIndustryEntity newCompanyAppIndustryEntity = new CompanyAppIndustryEntity();
                newCompanyAppIndustryEntity.setMonth(monthSort.get(i));
                newCompanyAppIndustryEntity.setAppType(assetSizeListDto.getAppType());
                newCompanyAppIndustryEntity.setIndustryId(assetSizeListDto.getIndustryId());
                newCompanyAppIndustryEntity.setAssetsCount(0);
                newCompanyAppIndustryEntity.setDistinctNameAssetsCount(0);
                companyAppIndustryNew.add(newCompanyAppIndustryEntity);
                continue;
            }
            companyAppIndustryNew.add(companyAppIndustryEntity);
        }
        companyAppIndustry = companyAppIndustryNew;

        // 从esCompanyLifeIndex 中获取二级行业
        //String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 获取 industrySecondId下所有的企业
        //List<EsCompanyLifeIndex> esCompanyLifeIndexList = queryCompanyLifeIndexByIndustrySecondId(industrySecondId);
        // 获取esCompanyLifeIndexList中企业id
        //Set<String> companyIds = esCompanyLifeIndexList.stream().map(item -> item.getId()).collect(Collectors.toSet());
        // 基于行业 搜索其他的公司
        Map<Integer, MonthAggregationData> monthAggregationDataMap = new HashMap<>();
        if (Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())) {
            BoolQueryBuilder queryIndustryBuilder = QueryBuilders.boolQuery();
            queryIndustryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId()));
            //queryIndustryBuilder.must(QueryBuilders.termsQuery("id", companyIds));
            if (!StringUtils.isEmpty(assetSizeListDto.getIndustryId())) {
                queryIndustryBuilder.must(QueryBuilders.nestedQuery("company_app_industry", QueryBuilders.wildcardQuery("company_app_industry.industry_id", assetSizeListDto.getIndustryId()), ScoreMode.None));
                queryIndustryBuilder.must(QueryBuilders.nestedQuery("company_app_industry", QueryBuilders.wildcardQuery("company_app_industry.app_type", assetSizeListDto.getAppType()), ScoreMode.None));
                // 查询行业最优,行业均值
                List<MonthAggregationData> monthAggregationDatas = esCommonQueryService.fetchSafeRiskAverageData("assets_count",
                        "company_app_industry", "month", EsInfoConstant.FILED_COMPANY_LIFE_INDEX, queryIndustryBuilder);

                monthAggregationDataMap = monthAggregationDatas.stream().collect(Collectors.toMap(MonthAggregationData::getMonth, monthAggregationData1 -> monthAggregationData1));
            }

        }

        List<AssetSizeInfoVo> assetSizeInfoVos = new ArrayList<>(companyAppIndustry.size());
        // monthAggregationDatas 基于month 进行转map

        for (CompanyAppIndustryEntity companyAppIndustryEntity : companyAppIndustry) {
            if (companyAppIndustryEntity == null) {
                continue;
            }
            AssetSizeInfoVo assetSizeInfoVo = AssetSizeInfoVo.builder()
                    .month(companyAppIndustryEntity.getMonth())
                    .assetSize(companyAppIndustryEntity.getAssetsCount()).build();
            assetSizeInfoVos.add(assetSizeInfoVo);
            if (!monthAggregationDataMap.containsKey(companyAppIndustryEntity.getMonth())) {
                continue;
            }
            MonthAggregationData monthAggregationData = monthAggregationDataMap.get(companyAppIndustryEntity.getMonth());
            assetSizeInfoVo.setAvgAssetSize(monthAggregationData.getAvg());
        }
        return AssetSizeListVo.builder().assetSizeInfoVos(assetSizeInfoVos).build();
    }

    public List<CompanyAppIndustryEntity> buildCompanyAppIndustryEntity(List<Integer> monthList,String appType){
        List<CompanyAppIndustryEntity> monthCompanyAppIndustryEntity = new ArrayList<>();
        for (Integer month : monthList){
            CompanyAppIndustryEntity companyAppIndustryEntity = new CompanyAppIndustryEntity();
            companyAppIndustryEntity.setMonth(month);
            companyAppIndustryEntity.setAppType(appType);
            companyAppIndustryEntity.setAssetsCount(0);
            monthCompanyAppIndustryEntity.add(companyAppIndustryEntity);
        }
        return monthCompanyAppIndustryEntity;
    }

    /**
     * 应用规模维度列表 默认 当前数据倒推6个月
     *
     * @param assetSizeListDto
     * @return
     * @throws Exception
     */
    @Override
    public AssetSizeListVo assetSizeMonthNew(AssetSizeListDto assetSizeListDto) throws Exception {
        // step 1: 查询初企业的信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(assetSizeListDto.getCompanyName());
        if (Objects.isNull(esCompanyLifeIndex)) {
            // 设置为默认值
            return AssetSizeListVo.builder().build();
        }
        List<CompanyAppIndustryEntity> companyAppIndustry = esCompanyLifeIndex.getCompanyAppIndustry();
        if (CollectionUtils.isEmpty(companyAppIndustry)) {
            // 设置为默认值
            return AssetSizeListVo.builder().build();
        }
        List<MonthAggregationData> enterpriseExposureVo = buildEnterpriseAppIndustry(assetSizeListDto.getIndustryId(), assetSizeListDto.getAppType(), "distinct_name_assets_count", "company_app_industry");
        // enterpriseExposureVo基于month转map
        Map<Integer, MonthAggregationData> monthAggregationDataMap = enterpriseExposureVo.stream().collect(Collectors.toMap(MonthAggregationData::getMonth, item -> item, (old, newItem) -> old));
        List<AssetSizeInfoVo> assetSizeInfoVos = new ArrayList<>();

        for (CompanyAppIndustryEntity companyAppIndustryEntity : companyAppIndustry) {
            MonthAggregationData monthAggregationData = monthAggregationDataMap.get(companyAppIndustryEntity.getMonth());
            BigDecimal avgAssetSize = Objects.isNull(monthAggregationData) ? BigDecimal.valueOf(companyAppIndustryEntity.getDistinctNameAssetsCount()) : monthAggregationData.getAvg();
            AssetSizeInfoVo assetSizeInfoVo = AssetSizeInfoVo.builder()
                    .month(companyAppIndustryEntity.getMonth())
                    .industryName(companyAppIndustryEntity.getIndustryName())
                    .appType(companyAppIndustryEntity.getAppType())
                    .assetSize(companyAppIndustryEntity.getDistinctNameAssetsCount())
                    .avgAssetSize(avgAssetSize)
                    .build();
            assetSizeInfoVos.add(assetSizeInfoVo);
        }
        return AssetSizeListVo.builder().assetSizeInfoVos(assetSizeInfoVos).build();
    }

    /**
     * tensionIndex
     *
     * @param tensionIndexDto
     * @return
     * @throws Exception
     */
    @Override
    public TensionIndexsVo getTensionIndex(TensionIndexDto tensionIndexDto) throws Exception {
        // step1 根据企业id查询企业的离线信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(tensionIndexDto.getCompanyName());
        // 如果 esCompanyLifeIndex 为空  则返回空
        if (esCompanyLifeIndex == null) {
            return null;
        }
        // 构造指数信息
        List<TensionIndexVo> tensionIndexVos = buildTensionIndexBaseInfo(esCompanyLifeIndex);
        // 汇总 数字扩张能力指数 中的企业指数 然后÷ 4
        BigDecimal companyIndexAgv = tensionIndexVos.stream().map(TensionIndexVo::getIndustryRank).reduce(BigDecimal.ZERO, BigDecimal::add).divide(new BigDecimal(4), 4, RoundingMode.HALF_UP);

        // 获取出 esCompanyLifeIndex 中的二级行业
        String industrySecondName = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondName();
        // 当为空的时候，返回构造tensionIndexVos后的默认值
        logger.info("获取二级行为的数据 {}", industrySecondName);
        List<EsCompanyLifeIndex> otherCompanyLifeIndices = queryOtherCompanyLifeIndicesBySecond(esCompanyLifeIndex);

        TensionIndexsVo tensionIndexsVo = TensionIndexsVo.builder().tensionIndexDivide(companyIndexAgv).build();
        if (CollectionUtils.isEmpty(otherCompanyLifeIndices)) {
            tensionIndexsVo.setTensionIndexVos(tensionIndexVos);
            tensionIndexsVo.setCompanyRankAverage(BigDecimal.valueOf(100));
            tensionIndexsVo.setTensionIndexAverage(BigDecimal.valueOf(100));
            return tensionIndexsVo;
        }
        // 设置行业均值
        buildTensionIndexBaseInfo(otherCompanyLifeIndices, tensionIndexVos);
        // 获取各个类型的排名
        Map<IndexType, List<EsCompanyLifeIndex>> otherCompanyLifeIndicesMap = otherSortedCompanyLifeIndices(otherCompanyLifeIndices);

        // tensionIndexVos 通过IndexType 进行转map
        Map<IndexType, TensionIndexVo> typeTensionIndexVoMap = tensionIndexVos
                .stream()
                .collect(Collectors.toMap(TensionIndexVo::getIndexType, item -> item, (v1, v2) -> v1));
        String sourceCompanyName = esCompanyLifeIndex.getName();
        // 计算排名
        otherCompanyLifeIndicesMap.forEach((indexType, value) -> {
            TensionIndexVo tensionIndexVo = typeTensionIndexVoMap.get(indexType);
            // 判断当前 tensionIndexVo 在 value中的底标是多少
            for (int i = 0; i < value.size(); i++) {
                if (sourceCompanyName.equals(value.get(i).getName())) {
                    // 获取到了低标 通过低标/size * 100 得到超过了多少人
                    BigDecimal rank = new BigDecimal(i + 1).divide(new BigDecimal(value.size()), 4, RoundingMode.HALF_UP).multiply(new BigDecimal(100));
                    tensionIndexVo.setIndustryRank(rank);
                    break;
                }
            }
        });
        List<TensionIndexVo> tensionIndexs = new ArrayList<>(typeTensionIndexVoMap.values());
        // 获取出tensionIndexs中的企业指数 / 4
        BigDecimal otherCompanyIndexAgv = tensionIndexs.stream()
                .filter(item -> Objects.nonNull(item.getEnterpriseIndex()))
                .map(TensionIndexVo::getEnterpriseIndex)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(tensionIndexs.size()), 4, RoundingMode.HALF_UP);
        // 根据排名获取出行业均值 /4
        BigDecimal companyRankAverage = tensionIndexs.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRank()))
                .map(TensionIndexVo::getIndustryRank).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(tensionIndexs.size()), 4, RoundingMode.HALF_UP);
        tensionIndexsVo.setTensionIndexAverage(otherCompanyIndexAgv);
        tensionIndexsVo.setTensionIndexVos(tensionIndexs);
        tensionIndexsVo.setCompanyRankAverage(companyRankAverage);

        // 计算排名的
        return tensionIndexsVo;
    }


    public TensionIndexsVo getTensionIndexNew(TensionIndexDto tensionIndexDto) throws Exception {
        // step1 根据企业id查询企业的离线信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(tensionIndexDto.getCompanyName());
        //  如果 esCompanyLifeIndex 为空  则返回空
        if (esCompanyLifeIndex == null) {
            return null;
        }
        List<TensionIndexVo> tensionIndexVos = new ArrayList<>();

        // 构造行业指数
        TensionIndexVo platformPenetrateRatio = TensionIndexVo.builder().indexType(IndexType.PENETRATION_RATE).
                enterpriseIndex(esCompanyLifeIndex.queryPlatformPenetrateRatio()).build();
        tensionIndexVos.add(platformPenetrateRatio);


        TensionIndexVo channelCoverRatio = TensionIndexVo.builder().indexType(IndexType.CHANNEL_COVERAGE).
                enterpriseIndex(esCompanyLifeIndex.queryChannelCoverRatio())
                .build();
        tensionIndexVos.add(channelCoverRatio);


        TensionIndexVo industryMultiple = TensionIndexVo.builder().indexType(IndexType.INDUSTRY_DIVERSITY).
                enterpriseIndex(esCompanyLifeIndex.queryIndustryMultiple())
                .build();
        tensionIndexVos.add(industryMultiple);


        TensionIndexVo numberAssetsMatrixSize = TensionIndexVo.builder().indexType(IndexType.NUMBER_ASSETS_MATRIX_SCALE).
                enterpriseIndex(esCompanyLifeIndex.queryNumberAssetsMatrixSize())
                .build();
        tensionIndexVos.add(numberAssetsMatrixSize);


        // 判断，当前的-企业的行业是否存在，如果存在，才获取相关排名
        if (Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())) {
            String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();

            //平台渗透率  当平台渗透率为100%时，行业排名直接为优于100%企业
            BigDecimal platformPenetrateRatioAverage = countIndustryAverage(esCompanyLifeIndex, "platform_penetrate_ratio");
            platformPenetrateRatio.setIndustryAverage(platformPenetrateRatioAverage.multiply(new BigDecimal(100)));
            if (esCompanyLifeIndex.getPlatformPenetrateRatio() != null) {
                if (Math.abs(esCompanyLifeIndex.getPlatformPenetrateRatio() - 100.0) < 1e-6){
                    platformPenetrateRatio.setIndustryRank(new BigDecimal(100));
                }else if(Math.abs(esCompanyLifeIndex.getPlatformPenetrateRatio()) < 1e-6){
                    //V1.6.4 如果指数为0，排名直接赋值0
                    platformPenetrateRatio.setIndustryRank(new BigDecimal(0));
                }else {
                    BigDecimal platformPenetrateRatioRank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "platform_penetrate_ratio",
                            esCompanyLifeIndex.getPlatformPenetrateRatio(), "platform_penetrate_ratio", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                    platformPenetrateRatio.setIndustryRank(platformPenetrateRatioRank);
                }
            }

            // 企业扩张力-渠道覆盖率  当渠道覆盖率为100%时，行业排名直接为优于100%企业
            BigDecimal channelCoverRatioAverage = countIndustryAverage(esCompanyLifeIndex, "channel_cover_ratio");
            channelCoverRatio.setIndustryAverage(channelCoverRatioAverage.multiply(new BigDecimal(100)));
            if (esCompanyLifeIndex.getChannelCoverRatio() != null) {
                if (Math.abs(esCompanyLifeIndex.getChannelCoverRatio() - 100.0) < 1e-6){
                    channelCoverRatio.setIndustryRank(new BigDecimal(100));
                }else if(Math.abs(esCompanyLifeIndex.getChannelCoverRatio()) < 1e-6){
                    //V1.6.4 如果指数为0，排名直接赋值0
                    channelCoverRatio.setIndustryRank(new BigDecimal(0));
                }else {
                    BigDecimal channelCoverRatioRank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "channel_cover_ratio",
                            esCompanyLifeIndex.getChannelCoverRatio(), "channel_cover_ratio", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                    channelCoverRatio.setIndustryRank(channelCoverRatioRank);
                }
            }

            // 行业多样性  当分类多样性为100%时，行业排名直接为优于100%企业
            BigDecimal industryMultipleAverage = countIndustryAverage(esCompanyLifeIndex, "industry_multiple");
            industryMultiple.setIndustryAverage(industryMultipleAverage.multiply(new BigDecimal(100)));
            if (esCompanyLifeIndex.getIndustryMultiple() != null) {
                if (Math.abs(esCompanyLifeIndex.getIndustryMultiple() - 100.0) < 1e-6){
                    industryMultiple.setIndustryRank(new BigDecimal(100));
                }else if(Math.abs(esCompanyLifeIndex.getIndustryMultiple()) < 1e-6){
                    //V1.6.4 如果指数为0，排名直接赋值0
                    industryMultiple.setIndustryRank(new BigDecimal(0));
                }else {
                    BigDecimal industryMultipleRatioRank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "industry_multiple",
                            esCompanyLifeIndex.getIndustryMultiple(), "industry_multiple", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                    industryMultiple.setIndustryRank(industryMultipleRatioRank);
                }
            }

            // number_assets_matrix_size 数字资产规模矩阵
            BigDecimal numberAssetsMatrixSizeAverage = countIndustryAverage(esCompanyLifeIndex, "number_assets_matrix_size");
            numberAssetsMatrixSize.setIndustryAverage(numberAssetsMatrixSizeAverage);
            if (esCompanyLifeIndex.getNumberAssetsMatrixSize() != null) {
                double numberAssetsMatrixSizes = BigDecimal.valueOf(esCompanyLifeIndex.getNumberAssetsMatrixSize()).doubleValue();
                //V1.6.4 如果指数为0，排名直接赋值0
                if (Math.abs(numberAssetsMatrixSizes) < 1e-6){
                    numberAssetsMatrixSize.setIndustryRank(new BigDecimal(0));
                }else {
                    BigDecimal numberAssetsMatrixSizeRatioRank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "number_assets_matrix_size",
                            numberAssetsMatrixSizes, "number_assets_matrix_size", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                    numberAssetsMatrixSize.setIndustryRank(numberAssetsMatrixSizeRatioRank);
                }
            }
        }

        int count = tensionIndexVos.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRank())).collect(Collectors.toList()).size();
        BigDecimal companyIndexBigDecimal = tensionIndexVos.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRank()))
                .map(TensionIndexVo::getIndustryRank)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal companyIndexAgv = null;
        if(count > 0 && companyIndexBigDecimal.compareTo(BigDecimal.ZERO) >= 0){
            companyIndexAgv = companyIndexBigDecimal.divide(new BigDecimal(count), 4, RoundingMode.HALF_UP);
        }
        // 获取出tensionIndexs中的企业指数 / 4
        BigDecimal otherCompanyIndexAgv = tensionIndexVos.stream()
                .filter(item -> Objects.nonNull(item.getEnterpriseIndex()))
                .map(TensionIndexVo::getEnterpriseIndex)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(tensionIndexVos.size()), 4, RoundingMode.HALF_UP);
        // 根据排名获取出行业均值 /4
        BigDecimal companyRankAverage = tensionIndexVos.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRank()))
                .map(TensionIndexVo::getIndustryRank).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(tensionIndexVos.size()), 4, RoundingMode.HALF_UP);
        // 计算排名的
        String modifyTime = DateUtil.buildUpdateTime(esCompanyLifeIndex.getModifyTime());

        TensionIndexsVo tensionIndexsVo=TensionIndexsVo.builder()
                .tensionIndexVos(tensionIndexVos)
                .tensionIndexAverage(otherCompanyIndexAgv)
                .companyRankAverage(companyRankAverage)
                .tensionIndexDivide(companyIndexAgv)
                .modifyTime(modifyTime)
                .build();
        tensionIndexsVo.setAiInterpretation(getAiInterpretation(tensionIndexsVo,esCompanyLifeIndex.getId()));
        return tensionIndexsVo;
    }
    //获取ai 解读
    public String getAiInterpretation(TensionIndexsVo tensionIndexsVo,String companyInfoId) {
        Long userId= UserContextHolder.getUserId();
        try {
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            if (Objects.isNull(booleanBaseResponse.getData())) {
                booleanBaseResponse.setData(false);
            }
            //查询渠道应用数量
            PlatformPenetrateRatioDto platformPenetrateRatioDto=new PlatformPenetrateRatioDto();
            platformPenetrateRatioDto.setCompanyId(companyInfoId);
            PlatformAssetsNumVo platformAssetsNumVo= iAppSearchService.platformPenetrateRatio(platformPenetrateRatioDto);
            //
            StringBuilder platform=new StringBuilder();
            String platformString="";
            int platformNum=0;
            if (Objects.nonNull(platformAssetsNumVo)){
                if (platformAssetsNumVo.getAndroidAssetsNum() > 0){
                    platform.append("Android、");
                    platformNum++;
                }
                if (platformAssetsNumVo.getIosAssetsNum() > 0){
                    platform.append("iOS、");
                    platformNum++;
                }
                if (platformAssetsNumVo.getMiniAssetsNum() > 0){
                    platform.append("小程序、");
                    platformNum++;
                }
                if (platformAssetsNumVo.getPubAssetsNum() > 0){
                    platform.append("公众号");
                    platformNum++;
                }
            }
            if (platformNum > 0){
                platformString="在"+platform+platformNum+"个";
            }
            String aiInterpretation = "当前企业数字资产平台渗透率为%s%%，表示该企业%s平台都有布局。作为对比，行业内企业的平均平台渗透率为%s%%。该企业的渠道覆盖率为%s%%，即已上架%s%%的主流应用市场，而行业平均渠道覆盖率为%s%%。在分类多样性上，该企业覆盖了市场全部应用分类的%s%%，行业平均水平则为%s%%。数字资产规模上，该企业目前共有%s款正在运营的应用，行业平均数字资产规模为%s款。";
            //获取平台渗透率
            TensionIndexVo tensionindexvoPenetrationRate = tensionIndexsVo.getTensionIndexVos().stream().filter(item -> IndexType.PENETRATION_RATE.equals(item.getIndexType())).findFirst().orElse(null);
            TensionIndexVo tensionindexvoChannelCoverage = tensionIndexsVo.getTensionIndexVos().stream().filter(item -> IndexType.CHANNEL_COVERAGE.equals(item.getIndexType())).findFirst().orElse(null);
            TensionIndexVo tensionindexvoIndustryDiversity = tensionIndexsVo.getTensionIndexVos().stream().filter(item -> IndexType.INDUSTRY_DIVERSITY.equals(item.getIndexType())).findFirst().orElse(null);
            TensionIndexVo tensionindexvoNumberAssetsMatrixScale = tensionIndexsVo.getTensionIndexVos().stream().filter(item -> IndexType.NUMBER_ASSETS_MATRIX_SCALE.equals(item.getIndexType())).findFirst().orElse(null);
            String enterpriseIndexPenetrationRate = "--";
            String enterpriseIndexChannelCoverage = "--";
            String enterpriseIndexIndustryDiversity = "--";
            String enterpriseIndexNumberAssetsMatrixScale = "--";
            String industryAveragePenetrationRate = "--";
            String industryAverageChannelCoverage = "--";
            String industryAverageIndustryDiversity = "--";
            String industryAverageNumberAssetsMatrixScale = "--";
            if (Objects.nonNull(tensionindexvoPenetrationRate)) {
                enterpriseIndexPenetrationRate = tensionindexvoPenetrationRate.getEnterpriseIndex().setScale(2, RoundingMode.HALF_UP).toString();
                if (Objects.nonNull(tensionindexvoPenetrationRate.getIndustryAverage())){
                    industryAveragePenetrationRate = tensionindexvoPenetrationRate.getIndustryAverage().setScale(2, RoundingMode.HALF_UP).toString();
                }

            }
            if (Objects.nonNull(tensionindexvoChannelCoverage)) {
                enterpriseIndexChannelCoverage = tensionindexvoChannelCoverage.getEnterpriseIndex().setScale(2, RoundingMode.HALF_UP).toString();
                if (Objects.nonNull(tensionindexvoChannelCoverage.getIndustryAverage())){
                    industryAverageChannelCoverage = tensionindexvoChannelCoverage.getIndustryAverage().setScale(2, RoundingMode.HALF_UP).toString();

                }
            }
            if (Objects.nonNull(tensionindexvoIndustryDiversity)) {
                enterpriseIndexIndustryDiversity = tensionindexvoIndustryDiversity.getEnterpriseIndex().setScale(2, RoundingMode.HALF_UP).toString();
                if (Objects.nonNull(tensionindexvoIndustryDiversity.getIndustryAverage())){
                    industryAverageIndustryDiversity = tensionindexvoIndustryDiversity.getIndustryAverage().setScale(2, RoundingMode.HALF_UP).toString();

                }
            }
            if (Objects.nonNull(tensionindexvoNumberAssetsMatrixScale)) {
                enterpriseIndexNumberAssetsMatrixScale = tensionindexvoNumberAssetsMatrixScale.getEnterpriseIndex().setScale(2, RoundingMode.HALF_UP).toString();
                if (Objects.nonNull(tensionindexvoNumberAssetsMatrixScale.getIndustryAverage())){
                    industryAverageNumberAssetsMatrixScale = tensionindexvoNumberAssetsMatrixScale.getIndustryAverage().setScale(2, RoundingMode.HALF_UP).toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                industryAveragePenetrationRate = "{{##}}";
                industryAverageChannelCoverage = "{{##}}";
                industryAverageIndustryDiversity = "{{##}}";
                industryAverageNumberAssetsMatrixScale = "{{##}}";
            }

            return String.format(aiInterpretation, enterpriseIndexPenetrationRate,platformString, industryAveragePenetrationRate, enterpriseIndexChannelCoverage,enterpriseIndexChannelCoverage, industryAverageChannelCoverage, enterpriseIndexIndustryDiversity, industryAverageIndustryDiversity, enterpriseIndexNumberAssetsMatrixScale, industryAverageNumberAssetsMatrixScale);
        } catch (Exception e) {
            logger.error("getTensionIndexNew--",e);
            return null;
        }

    }


    /**
     * 获取企业影响力指数图表
     *
     * @param influenceDto
     * @return
     * @throws Exception
     */
    @Override
    public InfluenceInfoVo getInfluenceIndex(InfluenceDto influenceDto) throws Exception {
        // step1 根据企业id查询企业的离线信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(influenceDto.getCompanyName());
        if (null == esCompanyLifeIndex){
            return null;
        }
        List<InfluenceVo> influenceVos = new ArrayList<>(4);

        // 构建品牌曝光的InfluenceVo
        BigDecimal brandExposureInfluenceIndex = BigDecimal.ZERO;
        BigDecimal influenceIndexDivide = null;

        //获取代表性应用
        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();

        //数字资产影响力
        InfluenceVo brandExposureInfluenceVo = InfluenceVo.builder()
                .influenceType(InfluenceType.BRAND_EXPOSURE)
                .influenceIndex(esCompanyLifeIndex.getBrandExposureCount())
                .build();
        influenceVos.add(brandExposureInfluenceVo);
        if (null != companyIndexRepresentativeAppList && companyIndexRepresentativeAppList.size() > 0) {
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp = companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.BRAND_EXPOSURE.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null != companyIndexRepresentativeApp){
                EsAppLifeIndex esAppLifeIndex = findAppchaAppById(companyIndexRepresentativeApp.getAppId());
                if (null != esAppLifeIndex && null != esAppLifeIndex.getEconomyIndustryInfo()){
                    // 查询数字资产影响力-行业均值
                    BigDecimal brandExposureAverage = calculateCompanyAvg(esAppLifeIndex,"app_brand_exposure.eve_month_brand_exposure");
                    brandExposureInfluenceVo.setIndustryAverage(brandExposureAverage);
                    if (esCompanyLifeIndex.getBrandExposureCount() != null) {
                        // 查询数字资产影响力-行业超过多少企业 占比
                        BigDecimal brandExposureRank;
                        if (esCompanyLifeIndex.getBrandExposureCount() == 0L) {
                            //V1.6.4 如果指数为0，排名直接赋值0
                            brandExposureRank = new BigDecimal(0);
                        }else {
                            brandExposureRank = calculateCompanyRanking(esAppLifeIndex,"app_brand_exposure.eve_month_brand_exposure",
                                    BigDecimal.valueOf(esCompanyLifeIndex.getBrandExposureCount()));
                        }
                        brandExposureInfluenceVo.setIndustryRanking(brandExposureRank);
                        brandExposureInfluenceIndex = brandExposureInfluenceIndex.add(brandExposureRank);
                    }
                }
            }
        }


        // 用户口碑
        InfluenceVo companyUserFeeling = InfluenceVo.builder()
                .influenceType(InfluenceType.USER_FEELING)
                .influenceIndex(esCompanyLifeIndex.getCompanyUserEvaluateScore())
                .build();
        influenceVos.add(companyUserFeeling);
        if (null != companyIndexRepresentativeAppList && companyIndexRepresentativeAppList.size() > 0) {
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp = companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.USER_FEELING.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null != companyIndexRepresentativeApp){
                EsAppLifeIndex esAppLifeIndex = findAppchaAppById(companyIndexRepresentativeApp.getAppId());
                if (null != esAppLifeIndex && null != esAppLifeIndex.getEconomyIndustryInfo()){
                    // 查询用户口碑-行业均值
                    BigDecimal companyUserEvaluateAverage = calculateCompanyAvg(esAppLifeIndex,"app_brand_exposure.eve_month_user_evaluate_score");
                    companyUserFeeling.setIndustryAverage(companyUserEvaluateAverage);
                    if (esCompanyLifeIndex.getCompanyUserEvaluateScore() != null) {
                        // 查询用户口碑-行业均值 -行业超过多少企业 占比
                        BigDecimal companyUserEvaluateRank;
                        //V1.6.3 用户口碑为100分时，行业排名直接为优于100%企业
                        if (Math.abs(esCompanyLifeIndex.getCompanyUserEvaluateScore() - 100.0) < 1e-6) {
                            companyUserEvaluateRank = new BigDecimal(100);
                        }else if (Math.abs(esCompanyLifeIndex.getCompanyUserEvaluateScore()) < 1e-6) {
                            //V1.6.4 如果指数为0，排名直接赋值0
                            companyUserEvaluateRank = new BigDecimal(0);
                        }else {
                            companyUserEvaluateRank = calculateCompanyRanking(esAppLifeIndex,"app_brand_exposure.eve_month_user_evaluate_score",
                                    BigDecimal.valueOf(esCompanyLifeIndex.getCompanyUserEvaluateScore()));
                        }
                        companyUserFeeling.setIndustryRanking(companyUserEvaluateRank);
                        brandExposureInfluenceIndex = brandExposureInfluenceIndex.add(companyUserEvaluateRank);
                    }
                }
            }
        }

        // 企业口碑
        /*InfluenceVo companyReputationResult = InfluenceVo.builder()
                .influenceType(InfluenceType.COMPANY_KOWLEDGE)
                .influenceIndex(esCompanyLifeIndex.getCompanyReputationScore())
                .build();
        influenceVos.add(companyReputationResult);*/


        // 构建企业曝光的InfluenceVo
        InfluenceVo companyExposureInfluenceVo = InfluenceVo.builder()
                .influenceType(InfluenceType.COMPANY_EXPOSURE)
                .influenceIndex(esCompanyLifeIndex.getCompanyExposureCount())
                .build();
        influenceVos.add(companyExposureInfluenceVo);


        //  如果 esCompanyLifeIndex 为空,或者，行业为空，或者二级行业id为空，返回空值
        if (Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo()) && Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())) {
            String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();

            // 查询品牌影响力-行业均值
            BigDecimal companyExposureAverage = countIndustryAverage(esCompanyLifeIndex, "company_exposure_count");
            // 品牌影响力-行业均值 -行业超过多少企业 占比
            companyExposureInfluenceVo.setIndustryAverage(companyExposureAverage);
            if (esCompanyLifeIndex.getCompanyExposureCount() != null) {
                BigDecimal companyExposureRank;
                if (esCompanyLifeIndex.getCompanyExposureCount() == 0L) {
                    //V1.6.4 如果指数为0，排名直接赋值0
                    companyExposureRank = new BigDecimal(0);
                }else {
                    companyExposureRank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "company_exposure_count", esCompanyLifeIndex.getCompanyExposureCount(), "company_exposure_count", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                }
                companyExposureInfluenceVo.setIndustryRanking(companyExposureRank);
                brandExposureInfluenceIndex = brandExposureInfluenceIndex.add(companyExposureRank);
            }

            // 企业口碑-行业均值  V1.6.3版本注释
           /* BigDecimal companyReputationAverage = countIndustryAverage(esCompanyLifeIndex, "company_reputation_score");
            companyReputationResult.setIndustryAverage(companyReputationAverage);
            if (esCompanyLifeIndex.getCompanyReputationScore() != null) {
                // 查询企业曝光-行业均值 -行业超过多少企业 占比
                BigDecimal companyReputationRank = esCommonAvgService.calculateRankSelectIndustry(industrySecondId, "company_reputation_score", esCompanyLifeIndex.getCompanyReputationScore(), "company_reputation_score", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_COMPANY_LIFE_INDEX, Boolean.TRUE);
                companyReputationResult.setIndustryRanking(companyReputationRank);
                brandExposureInfluenceIndex = brandExposureInfluenceIndex.add(companyReputationRank);
                conut++;
            }*/

        }

        //赋值最后修改时间
        String modifyTime = DateUtil.buildUpdateTime(esCompanyLifeIndex.getModifyTime());
        InfluenceInfoVo influenceInfoVo = InfluenceInfoVo.builder()
                .influenceVos(influenceVos)
                //.influenceIndexAverage(averageScore)
                //.influenceIndexDivide(influenceIndexDivide)
                .modifyTime(modifyTime)
                .build();

        // 计算总评分
        influenceIndexDivide = brandExposureInfluenceIndex.divide(BigDecimal.valueOf(3), 4, RoundingMode.HALF_UP);
        influenceInfoVo.setInfluenceIndexDivide(influenceIndexDivide);

        // 计算平均分超过多少企业 的平均分 = (brandExposureRank + companyExposureRank + companyUserEvaluateRank + companyReputationRank) /4
        int count = influenceVos.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRanking())).collect(Collectors.toList()).size();

        BigDecimal averageScore = influenceVos.stream()
                .filter(item -> Objects.nonNull(item.getIndustryRanking()))
                .map(InfluenceVo::getIndustryRanking)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (averageScore.doubleValue() > 0 && count > 0) {
            influenceInfoVo.setInfluenceIndexAverage(averageScore.divide(new BigDecimal(count), 4, BigDecimal.ROUND_HALF_UP));
        }
        //

        getaIInterpretation(esCompanyLifeIndex.getId(),influenceInfoVo);
        return influenceInfoVo;
    }

    private void getaIInterpretation(String companyInfoId, InfluenceInfoVo influenceInfoVo) {
        Long userId= UserContextHolder.getUserId();
        try {
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            if (Objects.isNull(booleanBaseResponse.getData())){
                booleanBaseResponse.setData(false);
            }

            List<CompanyRepresentAppVo> companyRepresentAppVoList = iEdviAiInterpretationService.getAiInterpretation(companyInfoId, CompanyIndexTypeEnum.getInfluenceIndexValues());
            //数字资产影响力 NumberFormatUtil
            String brandExposurestring = "当前企业数字资产影响力为%s，这表示该企业旗下代表性应用“%s”在互联网的曝光量为%s次。作为对比，行业内应用的平均水平为%s次。";
            List<InfluenceVo> influenceVos= influenceInfoVo.getInfluenceVos();
            InfluenceVo influenceVo=influenceVos.stream().filter(influenceVoTemp ->"BRAND_EXPOSURE".equals(influenceVoTemp.getInfluenceType())).findFirst().orElse(null);
            String appName = "--";
            String companyIndex = "--";
            String average = "--";
            if (Objects.nonNull(influenceVo)){
                CompanyRepresentAppVo companyRepresentAppVo=companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp ->CompanyIndexTypeEnum.BRAND_EXPOSURE.getValue().equals(companyRepresentAppVoTemp.getIndexType())).findFirst().orElse(null);
                if (Objects.isNull(companyRepresentAppVo)){
                    appName=companyRepresentAppVo.getAppName();
                }
                companyIndex=NumberFormatUtil.formatNumber(influenceVo.getInfluenceIndex().toString());
                average=NumberFormatUtil.formatNumber(influenceVo.getIndustryAverage().toString());
            }
            if (!booleanBaseResponse.getData()){
                average = "{{##}}";
            }
            brandExposurestring=String.format(brandExposurestring, companyIndex,appName,companyIndex,average);
            companyIndex = "--";
            average = "--";
            String companyExposureString = "品牌影响力为%s，这表示该企业的品牌在互联网的曝光量为%s次。作为对比，行业内企业的平均水平为%s次。";
            InfluenceVo companyExposureVo=influenceVos.stream().filter(influenceVoTemp ->"COMPANY_EXPOSURE".equals(influenceVoTemp.getInfluenceType())).findFirst().orElse(null);
            if (Objects.nonNull(companyExposureVo)){
                companyIndex=NumberFormatUtil.formatNumber(companyExposureVo.getInfluenceIndex().toString());
                average=NumberFormatUtil.formatNumber(companyExposureVo.getIndustryAverage().toString());
            }
            if (!booleanBaseResponse.getData()){
                average = "{{##}}";
            }
            companyExposureString=String.format(companyExposureString, companyIndex,companyIndex,average);

            //用户口碑
            String userFeelingstring = "用户口碑为%s分，这表示该企业旗下代表性应用“%s”在市场的用户口碑为%s分，满分为100分。作为对比，行业内应用的平均水平为%s分。";
            InfluenceVo userFeelingVo = influenceVos.stream().filter(influenceVoTemp -> "USER_FEELING".equals(influenceVoTemp.getInfluenceType())).findFirst().orElse(null);
            appName = "--";
            companyIndex = "--";
            if (Objects.nonNull(userFeelingVo)){
                CompanyRepresentAppVo companyRepresentAppVo=companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp ->CompanyIndexTypeEnum.USER_FEELING.getValue().equals(companyRepresentAppVoTemp.getIndexType())).findFirst().orElse(null);
                if (Objects.nonNull(companyRepresentAppVo)){
                    appName=companyRepresentAppVo.getAppName();
                }
                companyIndex=NumberFormatUtil.formatNumber(userFeelingVo.getInfluenceIndex().toString());
                average=NumberFormatUtil.formatNumber(userFeelingVo.getIndustryAverage().toString());
            }
            if (!booleanBaseResponse.getData()){
                average = "{{##}}";
            }
            userFeelingstring=String.format(userFeelingstring, companyIndex,appName,companyIndex,average);
            influenceInfoVo.setAiInterpretation(brandExposurestring+companyExposureString+userFeelingstring);
        }catch (Exception e){
            logger.error("获取ai解读失败",e);
        }



    }


    private BigDecimal calculateCompanyAvg(EsAppLifeIndex esAppLifeIndex, String field) throws IOException {
        LocalDate today = LocalDate.now();
        LocalDate localDate = today.minusMonths(1);
        int lastMonth = localDate.getMonth().getValue();
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(0);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .filter(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId()))
                .filter(QueryBuilders.termQuery("app_type.keyword", esAppLifeIndex.getAppType()));
        sourceBuilder.query(boolQuery);
        NestedAggregationBuilder nestedAgg = AggregationBuilders
                .nested("nested_avg", "app_brand_exposure")
                .subAggregation(
                        AggregationBuilders.filter(
                                "month_filter",
                                QueryBuilders.termQuery("app_brand_exposure.month", lastMonth)
                        ).subAggregation(
                                AggregationBuilders.avg("avg_value")
                                        .field(field)
                        ));
        sourceBuilder.aggregation(nestedAgg);
        SearchRequest request = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        request.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
        Nested nested = response.getAggregations().get("nested_avg");
        Filter filter = nested.getAggregations().get("month_filter");
        Avg avg = filter.getAggregations().get("avg_value");
        if (avg != null) {
            double value = avg.getValue();
            if (!Double.isInfinite(value) && !Double.isNaN(value)) {
                return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateCompanyRanking(EsAppLifeIndex esAppLifeIndex, String field,BigDecimal index) throws IOException {
        LocalDate today = LocalDate.now();
        LocalDate localDate = today.minusMonths(1);
        int lastMonth = localDate.getMonth().getValue();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
        boolQuery.must(QueryBuilders.termQuery("app_type", esAppLifeIndex.getAppType()));
        boolQuery.must(QueryBuilders.termQuery("economy_industry_info.id", esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId()));
        //查询总数量
        Query query = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .build();
        long count = elasticsearchRestTemplate.count(query, EsAppLifeIndex.class);

        boolQuery.must(
                QueryBuilders.nestedQuery(
                        "app_brand_exposure",
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.termQuery("app_brand_exposure.month", lastMonth))
                                .must(QueryBuilders.rangeQuery(field).gt(index)),
                        ScoreMode.None
                )
        );
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        countRequest.query(boolQuery);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        long higherCount = countResponse.getCount();
        long rank = higherCount + 1;

        return (BigDecimal.ONE.subtract(BigDecimal.valueOf(rank).divide(BigDecimal.valueOf(count), 4, RoundingMode.HALF_UP))).multiply(new BigDecimal(100));
    }

    /**
     * 企业曝光-月份维度展示
     *
     * @param enterpriseExposureDto
     * @return
     * @throws Exception
     */
    @Override
    public EnterpriseExposureVo getEnterpriseExposureIndex(EnterpriseExposureDto enterpriseExposureDto) throws Exception {
        return buildEnterpriseBaseInfo(enterpriseExposureDto, "eve_month_company_exposure", "company_eve_month_index_info");
    }

    /**
     * 企业口碑-月份维度展示
     *
     * @param enterpriseExposureDto
     * @return
     * @throws Exception
     */
    @Override
    public EnterpriseExposureVo getEnterpriseOpinions(EnterpriseExposureDto enterpriseExposureDto) throws Exception {
        return buildEnterpriseBaseInfo(enterpriseExposureDto, "eve_month_reputation_score", "company_eve_month_index_info");
    }

    private EnterpriseExposureVo buildEnterpriseBaseInfo(EnterpriseExposureDto enterpriseExposureDto, String avgField, String baseField) throws Exception {
        // 查询企业信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndex(enterpriseExposureDto.getCompanyName());
        // 获取 企业平均,最优,按照月份维度
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 构造二级行业的条件
        if (Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, enterpriseExposureDto.getIndustryId()));
        }

        String modifyTime = DateUtil.buildUpdateTime(esCompanyLifeIndex.getModifyTime());

        // 新增条件,当询结果为空时,返回空
        if (CollectionUtils.isEmpty(esCompanyLifeIndex.getCompanyEveMonthIndexInfo())) {
            return EnterpriseExposureVo.builder()
                    .modifyTime(modifyTime)
                    .build();
        }

        Map<Integer, MonthAggregationData> monthAggregationDataMap = new HashMap<>();

        if (Objects.nonNull(enterpriseExposureDto.getIndustryId())) {
            List<MonthAggregationData> monthAggregationDatas = esCommonQueryService.fetchSafeRiskAverageData(avgField,
                    baseField, "month", EsInfoConstant.FILED_COMPANY_LIFE_INDEX, boolQueryBuilder);

            // monthAggregationDatas 基于 month进行转map
            monthAggregationDataMap = monthAggregationDatas.stream().collect(Collectors.toMap(MonthAggregationData::getMonth, monthAggregationData1 -> monthAggregationData1));
        }

        List<CompanyEveMonthIndexInfo> companyEveMonthIndexInfoList = esCompanyLifeIndex.getCompanyEveMonthIndexInfo();
        List<MonthAggregationData> monthAggregationDataList = new ArrayList<>();
        for (CompanyEveMonthIndexInfo companyEveMonthIndexInfo : companyEveMonthIndexInfoList) {
            MonthAggregationData monthAggregationData = monthAggregationDataMap.get(companyEveMonthIndexInfo.getMonth());
            BigDecimal baseValue;
            if ("eve_month_company_exposure".equals(avgField)) {
                baseValue = Objects.isNull(companyEveMonthIndexInfo.getEveMonthCompanyExposure()) ? null : BigDecimal.valueOf(companyEveMonthIndexInfo.getEveMonthCompanyExposure());
            } else {
                baseValue = Objects.isNull(companyEveMonthIndexInfo.getEveMonthReputationScore()) ? null : BigDecimal.valueOf(companyEveMonthIndexInfo.getEveMonthReputationScore());
            }
            if (Objects.isNull(monthAggregationData)) {
                monthAggregationData = MonthAggregationData.builder()
                        .month(companyEveMonthIndexInfo.getMonth())
                        .avg(null)
                        .max(null)
                        .build();
            }
            monthAggregationData.setBaseValue(baseValue);
            monthAggregationDataList.add(monthAggregationData);
        }

        return EnterpriseExposureVo.builder()
                .monthAggregationDatas(monthAggregationDataList)
                .modifyTime(modifyTime)
                .build();
    }

    private List<MonthAggregationData> buildEnterpriseAppIndustry(String industryId, String appType, String avgField, String baseField) throws Exception {
        // 查询企业信息
        // 获取 企业平均,最优,按照月份维度
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 构造二级行业的条件
        boolQueryBuilder.must(QueryBuilders.nestedQuery(baseField, QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery("company_app_industry.industryId", industryId))
                        .must(QueryBuilders.termsQuery("company_app_industry.app_type", appType)),
                ScoreMode.None));
        return esCommonQueryService.fetchSafeRiskAverageData(avgField,
                baseField, "month", EsInfoConstant.FILED_COMPANY_LIFE_INDEX, boolQueryBuilder);

    }


    /**
     * 查询同行企业的信息
     *
     * @param esCompanyLifeIndex
     * @return
     * @throws ServiceException
     */
    private List<EsCompanyLifeIndex> queryOtherCompanyLifeIndicesBySecond(EsCompanyLifeIndex esCompanyLifeIndex) throws ServiceException {
        String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 基于二级行业查询出对应的企业
        BoolQueryBuilder queryIndustryBuilder = QueryBuilders.boolQuery();
        queryIndustryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(queryIndustryBuilder)
                .build();
        return super.queryForListData(searchQuery, EsCompanyLifeIndex.class);
    }

    /**
     * 统计二级行业相关指标的均值
     */
    public BigDecimal countIndustryAverage(EsCompanyLifeIndex esCompanyLifeIndex, String field) {
        String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 基于二级行业查询出对应的企业
        BoolQueryBuilder queryIndustryBuilder = QueryBuilders.boolQuery();
        queryIndustryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        queryIndustryBuilder.must(QueryBuilders.existsQuery(field));

        // 添加平均值聚合 - 使用传入的field参数
        AvgAggregationBuilder avgAgg = AggregationBuilders.avg("avg_agg").field(field);

        // 设置搜索索引（重要）
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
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
                logger.warn("avg aggregation result is invalid: {}", rawValue);
                return BigDecimal.ZERO;
            }
            logger.info("Average——value:{} ", avg.getValue());
            // 增加空值检查
            return avg != null ? BigDecimal.valueOf(avg.getValue()).setScale(4, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        } catch (IOException | org.elasticsearch.ElasticsearchException e) {
            // 建议添加日志记录
            return BigDecimal.ZERO;
        }
    }

    /**
     * 基于 IndexType 4个维度升序排序
     *
     * @param otherCompanyLifeIndices 需要升序排序的公司
     * @return 返回4个维度的升序排序结果
     */
    private Map<IndexType, List<EsCompanyLifeIndex>> otherSortedCompanyLifeIndices(List<EsCompanyLifeIndex> otherCompanyLifeIndices) {
        // 循环遍历 IndexType这个枚举
        Map<IndexType, List<EsCompanyLifeIndex>> otherCompanyLifeIndicesMap = new HashMap<>();
        for (IndexType indexType : IndexType.values()) {
            switch (indexType) {
                case PENETRATION_RATE:
                    otherCompanyLifeIndicesMap.put(indexType, otherCompanyLifeIndices.stream()
                            .sorted(Comparator.comparing(EsCompanyLifeIndex::getPlatformPenetrateRatio))
                            .collect(Collectors.toList()));
                    break;
                case NUMBER_ASSETS_MATRIX_SCALE:
                    otherCompanyLifeIndicesMap.put(indexType, otherCompanyLifeIndices.stream()
                            .sorted(Comparator.comparing(EsCompanyLifeIndex::getNumberAssetsMatrixSize))
                            .collect(Collectors.toList()));
                    break;
                case INDUSTRY_DIVERSITY:
                    otherCompanyLifeIndicesMap.put(indexType, otherCompanyLifeIndices.stream()
                            .sorted(Comparator.comparing(EsCompanyLifeIndex::getIndustryMultiple))
                            .collect(Collectors.toList()));
                    break;
                case CHANNEL_COVERAGE:
                    otherCompanyLifeIndicesMap.put(indexType, otherCompanyLifeIndices.stream()
                            .sorted(Comparator.comparing(EsCompanyLifeIndex::getChannelCoverRatio))
                            .collect(Collectors.toList()));

            }
        }
        return otherCompanyLifeIndicesMap;
    }

    /**
     * 设置相关的行业均值
     */
    private void buildTensionIndexBaseInfo(List<EsCompanyLifeIndex> otherCompanyLifeIndices, List<TensionIndexVo> tensionIndexVos) {
        //  计算出 otherCompanyLifeIndices 维度下的 平台渗透率 均值
        BigDecimal platformPenetrateRatioAvg = otherCompanyLifeIndices.stream()
                .map(item -> BigDecimal.valueOf(item.getPlatformPenetrateRatio()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(otherCompanyLifeIndices.size()), 4, RoundingMode.HALF_UP);
        //  计算出 otherCompanyLifeIndices 维度下的 渠道覆盖率 均值
        BigDecimal channelCoverRatioAvg = otherCompanyLifeIndices.stream()
                .map(item -> BigDecimal.valueOf(item.getChannelCoverRatio()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(otherCompanyLifeIndices.size()), 4, RoundingMode.HALF_UP);
        //  计算出 otherCompanyLifeIndices 维度下的 行业多样性 均值
        BigDecimal industryDiversityAvg = otherCompanyLifeIndices.stream()
                .map(item -> BigDecimal.valueOf(item.getIndustryMultiple()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(otherCompanyLifeIndices.size()), 4, RoundingMode.HALF_UP);
        //  计算出 otherCompanyLifeIndices 维度下的 数字资产矩阵规模	 均值
        BigDecimal numberAssetsMatrixSizeAvg = otherCompanyLifeIndices.stream()
                .map(item -> BigDecimal.valueOf(item.getNumberAssetsMatrixSize()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(otherCompanyLifeIndices.size()), 4, RoundingMode.HALF_UP);
        // 设置行业均值
        for (TensionIndexVo tensionIndexVo : tensionIndexVos) {
            switch (tensionIndexVo.getIndexType()) {
                // 设置 渠道覆盖率
                case CHANNEL_COVERAGE:
                    tensionIndexVo.setIndustryRank(channelCoverRatioAvg);
                    break;
                // 平台渗透率
                case PENETRATION_RATE:
                    tensionIndexVo.setIndustryRank(platformPenetrateRatioAvg);
                    break;
                //行业多样性
                case INDUSTRY_DIVERSITY:
                    tensionIndexVo.setIndustryRank(industryDiversityAvg);
                    break;
                //数字资产矩阵规模
                case NUMBER_ASSETS_MATRIX_SCALE:
                    tensionIndexVo.setIndustryRank(numberAssetsMatrixSizeAvg);
                    break;
            }
        }

    }

    private List<EsCompanyLifeIndex> queryCompanyLifeIndexByIndustrySecondId(String industrySecondId) throws ServiceException {
        // 根据 industrySecondId 查询出 List<EsCompanyLifeIndex>
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("economy_industry_info.industry_second_id", industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id"}, null))
                .build();
        return super.queryForListData(searchQuery, EsCompanyLifeIndex.class);
    }


    /**
     * 查询公司的索引信息
     *
     * @param companyName
     * @return
     * @throws Exception
     */
    private EsCompanyLifeIndex querySingeCompanyLifeIndex(String companyName) throws Exception {
        // step 1: 查询初企业的信息
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        logger.info("查询初企业的信息 {}", companyName);
        boolQueryBuilder.must(QueryBuilders.termQuery("name.keyword", companyName));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        List<EsCompanyLifeIndex> companyLifeIndices = super.queryForListData(searchQuery, EsCompanyLifeIndex.class);
        if (CollectionUtils.isEmpty(companyLifeIndices)) {
            // 初始化默认的内容
            return null;
        }
        return companyLifeIndices.get(0);
    }

    /**
     * 根据公司id查询
     *
     * @param companyId
     * @return
     * @throws Exception
     */
    public EsCompanyLifeIndex querySingeCompanyLifeIndexById(String companyId) throws Exception {
        // step 1: 查询初企业的信息
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        logger.info("查询初企业的信息 {}", companyId);
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        List<EsCompanyLifeIndex> companyLifeIndices = super.queryForListData(searchQuery, EsCompanyLifeIndex.class);
        if (CollectionUtils.isEmpty(companyLifeIndices)) {
            // 初始化默认的内容
            return null;
        }
        return companyLifeIndices.get(0);
    }

    /**
     * 构造 企业指数的相关指标
     *
     * @param esCompanyLifeIndex
     * @return
     */
    private List<TensionIndexVo> buildTensionIndexBaseInfo(EsCompanyLifeIndex esCompanyLifeIndex) {
        List<TensionIndexVo> tensionIndexVos = new ArrayList<>();
        // 构造平台渗透率指数
        TensionIndexVo platformPenetrateRatioVo = TensionIndexVo.builder()
                .indexType(IndexType.PENETRATION_RATE)
                .enterpriseIndex(esCompanyLifeIndex.queryPlatformPenetrateRatio())
                // 设置默认值，防止没有同行
                .industryAverage(esCompanyLifeIndex.queryPlatformPenetrateRatio())
                // 默认100
                .industryRank(BigDecimal.valueOf(100))
                .build();
        tensionIndexVos.add(platformPenetrateRatioVo);
        // 构造 渠道覆盖率
        TensionIndexVo channelCoverageVo = TensionIndexVo.builder()
                .indexType(IndexType.CHANNEL_COVERAGE)
                .enterpriseIndex(esCompanyLifeIndex.queryChannelCoverRatio())
                // 设置默认值，防止没有同行
                .industryAverage(esCompanyLifeIndex.queryChannelCoverRatio())
                // 默认100
                .industryRank(BigDecimal.valueOf(100))
                .build();
        tensionIndexVos.add(channelCoverageVo);
        // 行业多样性
        TensionIndexVo industryDiversityVo = TensionIndexVo.builder()
                .indexType(IndexType.INDUSTRY_DIVERSITY)
                .enterpriseIndex(esCompanyLifeIndex.queryIndustryMultiple())
                // 设置默认值，防止没有同行
                .industryAverage(esCompanyLifeIndex.queryIndustryMultiple())
                // 默认100
                .industryRank(BigDecimal.valueOf(100))
                .build();
        tensionIndexVos.add(industryDiversityVo);
        // 数字资产矩阵规模
        TensionIndexVo numberAssetsMatrixSizeVo = TensionIndexVo.builder()
                .indexType(IndexType.NUMBER_ASSETS_MATRIX_SCALE)
                .enterpriseIndex(esCompanyLifeIndex.queryNumberAssetsMatrixSize())
                // 设置默认值，防止没有同行
                .industryAverage(esCompanyLifeIndex.queryNumberAssetsMatrixSize())
                // 默认100
                .industryRank(BigDecimal.valueOf(100))
                .build();
        tensionIndexVos.add(numberAssetsMatrixSizeVo);
        return tensionIndexVos;
    }

    /**
     * 企业各项指标雷达图总结
     *
     * @param companyDetailDto
     * @return
     * @throws Exception
     */
    @Override
    public CompanyVariousIndicatorsVo getCompanyVariousIndicators(CompanyDetailDto companyDetailDto) throws Exception {
        CompanyVariousIndicatorsVo companyVariousIndicatorsVo = new CompanyVariousIndicatorsVo();
        LocalDate localDate = LocalDate.now();
        int lastMonth = localDate.getMonth().getValue() > 1 ? localDate.getMonth().getValue() - 1 : 12;
        int year = localDate.getMonth().getValue() > 1 ? localDate.getYear() : localDate.getYear() - 1;

        String companyId = companyDetailDto.getCompanyInfoId();
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("id", companyId);
        queryWrapper.eq("month", lastMonth);
        queryWrapper.eq("year", year);
        queryWrapper.last("limit 1");
        CompanyMonthVariousIndicatorsScore companyMonthVariousIndicatorsScore = companyMonthVariousIndicatorsScoreMapper.selectOne(queryWrapper);
        if (companyMonthVariousIndicatorsScore != null) {
            //行业下企业数
            QueryWrapper industryQueryWrapper = new QueryWrapper();
            industryQueryWrapper.eq("month", lastMonth);
            industryQueryWrapper.eq("year", year);
            industryQueryWrapper.eq("industry_id", companyMonthVariousIndicatorsScore.getIndustryId());
            Long companyTotal = companyMonthVariousIndicatorsScoreMapper.selectCount(industryQueryWrapper);
            companyVariousIndicatorsVo.setCompanyLifeConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyLifeScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_life_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastMonth, year));
            companyVariousIndicatorsVo.setCompanyRiskConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyRiskScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_risk_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastMonth, year));
            companyVariousIndicatorsVo.setCompanyDigitalTensionConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyDigitalTensionScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_digital_tension_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastMonth, year));
            companyVariousIndicatorsVo.setCompanyInfluenceConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyInfluenceScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_influence_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastMonth, year));
            companyVariousIndicatorsVo.setCompanyCompetitivenessConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyCompetitivenessScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_competitiveness_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastMonth, year));
        } else {
            int lastLastMonth = localDate.getMonth().getValue() > 2 ? localDate.getMonth().getValue() - 2 : (localDate.getMonth().getValue() > 1 ? 12 : 11);
            int oldYear = localDate.getMonth().getValue() > 2 ? localDate.getYear() : localDate.getYear() - 1;
            QueryWrapper lastMonthQueryWrapper = new QueryWrapper();
            lastMonthQueryWrapper.eq("id", companyId);
            lastMonthQueryWrapper.eq("month", lastLastMonth);
            lastMonthQueryWrapper.eq("year", oldYear);
            lastMonthQueryWrapper.last("limit 1");
            companyMonthVariousIndicatorsScore = companyMonthVariousIndicatorsScoreMapper.selectOne(lastMonthQueryWrapper);
            if (companyMonthVariousIndicatorsScore != null) {
                //行业下企业数
                QueryWrapper industryQueryWrapper = new QueryWrapper();
                industryQueryWrapper.eq("month", lastLastMonth);
                industryQueryWrapper.eq("year", oldYear);
                industryQueryWrapper.eq("industry_id", companyMonthVariousIndicatorsScore.getIndustryId());
                Long companyTotal = companyMonthVariousIndicatorsScoreMapper.selectCount(industryQueryWrapper);
                companyVariousIndicatorsVo.setCompanyLifeConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyLifeScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_life_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastLastMonth, oldYear));
                companyVariousIndicatorsVo.setCompanyRiskConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyRiskScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_risk_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastLastMonth, oldYear));
                companyVariousIndicatorsVo.setCompanyDigitalTensionConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyDigitalTensionScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_digital_tension_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastLastMonth, oldYear));
                companyVariousIndicatorsVo.setCompanyInfluenceConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyInfluenceScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_influence_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastLastMonth, oldYear));
                companyVariousIndicatorsVo.setCompanyCompetitivenessConclusion(safeCalculate(companyMonthVariousIndicatorsScore.getCompanyCompetitivenessScore(), companyMonthVariousIndicatorsScore.getIndustryId(), "company_competitiveness_score", companyTotal, companyMonthVariousIndicatorsScore.getRegisterTime(), lastLastMonth, oldYear));
            }
        }
        return companyVariousIndicatorsVo;
    }

    @Override
    public List<EsCompanyLifeIndex> getSameIndustryCompanyList(String companyId) throws Exception {
        // 基于 companyId 查询出企业信息
        EsCompanyLifeIndex esCompanyLifeIndex = querySingeCompanyLifeIndexById(companyId);
        EconomyIndustryEntity economyIndustryEntity = esCompanyLifeIndex.getEconomyIndustryInfo();
        // 获取 economyIndustryEntity 中的二级行业id
        String industrySecondId = economyIndustryEntity.getIndustrySecondId();
        // 基于 industrySecondId 行业id 查询EsInfoConstant.FILED_COMPANY_LIFE_INDEX 这个索引获取所有的公司
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // id != companyId
        // 设置条件必须包含 economy_industry_info
        boolQueryBuilder.must(QueryBuilders.termQuery("economy_industry_info.industry_second_id", industrySecondId));
        // 只获取id与那么出来
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "name"}, null))
                .build();
        // 查询出EsCompanyLifeIndex
        return super.queryForListData(searchQuery, EsCompanyLifeIndex.class);
    }

    /**
     * 计算指标结论
     *
     * @param IndicatorsScore
     * @param industryId
     * @param IndicatorsName
     * @param companyTotal
     * @param registerTime
     * @param month
     * @param year
     * @return
     */
    public String calculatorIndicatorsRanking(Double IndicatorsScore, String industryId, String IndicatorsName, Long companyTotal, LocalDateTime registerTime, int month, int year) {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("industry_id", industryId);
        queryWrapper.eq("month", month);
        queryWrapper.eq("year", year);
        queryWrapper.gt(IndicatorsName, IndicatorsScore);

        Long companyRanking = companyMonthVariousIndicatorsScoreMapper.selectCount(queryWrapper);
        companyRanking = companyRanking + 1;

        if (registerTime != null) {
            QueryWrapper sameQueryWrapper = new QueryWrapper();
            sameQueryWrapper.eq("industry_id", industryId);
            sameQueryWrapper.eq("month", month);
            sameQueryWrapper.eq("year", year);
            sameQueryWrapper.eq(IndicatorsName, IndicatorsScore);
            sameQueryWrapper.lt("register_time", registerTime);
            companyRanking = companyRanking + companyMonthVariousIndicatorsScoreMapper.selectCount(sameQueryWrapper);
        }
        double percentage = (1 - (companyRanking - 1.0) / companyTotal) * 100;
        return String.format("优于%s的同行", Math.round(percentage * 100.0) / 100.0 + "%");
    }

    private String safeCalculate(Double score, String industryId, String fieldName,
                                 Long companyTotal, LocalDateTime registerTime, int lastMonth, int year) {
        if (score == null) {
            return null;
        }
        return calculatorIndicatorsRanking(score, industryId, fieldName, companyTotal, registerTime, lastMonth, year);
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
}
