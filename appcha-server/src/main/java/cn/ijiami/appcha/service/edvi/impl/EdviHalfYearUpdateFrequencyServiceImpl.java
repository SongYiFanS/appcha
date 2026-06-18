package cn.ijiami.appcha.service.edvi.impl;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.entity.statistics.EveryMonthUpdateFrequency;
import cn.ijiami.appcha.entity.statistics.NumberAssetsCompanyIndustryRanking;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviHalfYearUpdateFrequencyService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.company.detail.CompanyFrequencyLineChartVo;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import cn.ijiami.common.vo.company.detail.common.EdviChartParmeterVo;
import cn.zyn.framework.web.page.PageList;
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
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Max;
import org.elasticsearch.search.aggregations.metrics.MinAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ijiami.appcha.util.edvi.DynamicSortUtils.calculatePercentage;

/**
 * @author moxiaoning
 * @date 2025/2/26
 * @description$
 */
@Service
public class EdviHalfYearUpdateFrequencyServiceImpl implements IEdviHalfYearUpdateFrequencyService {
    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;
    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Override
    public CompanyFrequencyLineChartVo getFrequencyLineChart(CompanyDetailDto companyDetailDto) throws Exception {
        CompanyFrequencyLineChartVo resultVo = new CompanyFrequencyLineChartVo();
        //企业信息
        EsCompanyLifeIndex selfCompanyInfo = companyLifeIndexService.getSelfCompanyInfo(companyDetailDto);
        //获取本企业的应用集合
        List<EsAppLifeIndex> selfAppList = appLifeIndexService.getSelfAppList(companyDetailDto);
        if (selfAppList == null || selfAppList.size() == 0 || selfCompanyInfo == null) {
            return null;
        }
        //折线集合
        Map<String, List<EdviChartParmeterVo>> lineChartData = new LinkedHashMap<>();
        for (EsAppLifeIndex index : selfAppList) {
            List<EveryMonthUpdateFrequency> everyMonthList = index.getNumberAssetsUpdateFrequency().getEveryMonthUpdateFrequencyList();
            List<EdviChartParmeterVo> parmeterList = new ArrayList<>();
            for (EveryMonthUpdateFrequency frequency : everyMonthList) {
                EdviChartParmeterVo vo = new EdviChartParmeterVo(frequency.getMonth(), frequency.getNumberAssetsEveryMonthUpdateFrequency());
                vo.setSuspectedToBe(index.getSuspectedToBe());
                parmeterList.add(vo);
            }
            lineChartData.put(index.getName(), parmeterList);
        }

        resultVo.setLineChartData(lineChartData);

        //计算行业均值
        //PageList<EsAppLifeIndex> pageAppList = appLifeIndexService.getSelfAppPageList(companyDetailDto);
        //List<EsAppLifeIndex> sameIndutrysAppList = pageAppList.getList();

        //计算行业均值行业最优
        if(StringUtils.isNotEmpty(companyDetailDto.getIndustrySecondId())){
            HashMap<Integer,Double> monthlyAvg = aggsEsAvgMin(companyDetailDto);
            // 使用 LinkedHashMap 保持分组顺序
       /* Map<Integer, Double> monthlyAvg = sameIndutrysAppList.stream()
                .flatMap(item -> Optional.ofNullable(item.getNumberAssetsUpdateFrequency())
                        .map(f -> f.getEveryMonthUpdateFrequencyList())
                        .orElseGet(Collections::emptyList)
                        .stream())
                .filter(monthly -> monthly != null && monthly.getMonth() != null)
                .collect(Collectors.groupingBy(
                        EveryMonthUpdateFrequency::getMonth,
                        LinkedHashMap::new,
                        Collectors.averagingDouble(EveryMonthUpdateFrequency::getNumberAssetsEveryMonthUpdateFrequency)
                ));*/
            LinkedHashMap<Integer, Double> sortMap = sortByRecentMonthDesc(monthlyAvg);

            // 直接遍历有序Map生成结果列表
            List<EdviChartParmeterVo> resultList = sortMap.entrySet().stream()
                    .map(entry -> new EdviChartParmeterVo(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());
            lineChartData.put("行业均值", resultList);

        }


        //计算结论,v1.1.1需求优化：半年更新频率-企业指数在行业中的排名（前端处理，这里废弃）
//        Integer frequencyRanking;
//        double frequencyPercentage;
//        String industrySecondName = "--";
//        double numberAssetsHalfYearUpdateFrequency = 0.0;
//        List<NumberAssetsCompanyIndustryRanking> numberAssetsCompanyIndustryRankingList = selfCompanyInfo.getNumberAssetsCompanyIndustryRankingList();
//        for (NumberAssetsCompanyIndustryRanking info : numberAssetsCompanyIndustryRankingList) {
//            if (info.getIndustryId().equals(companyDetailDto.getIndustrySecondId())) {
//                numberAssetsHalfYearUpdateFrequency = info.getNumberAssetsHalfYearUpdateFrequency();
//                industrySecondName = info.getIndustryName();
//                break;
//            }
//        }
//        frequencyRanking = companyLifeIndexService.calculateRankByAppIndustry(companyDetailDto.getIndustrySecondId(), "number_assets_half_year_update_frequency", numberAssetsHalfYearUpdateFrequency);
//        int total = companyLifeIndexService.calculateTotalByAppIndustry(companyDetailDto.getIndustrySecondId(), "number_assets_half_year_update_frequency");
//        frequencyPercentage = calculatePercentage(frequencyRanking, total);
//        resultVo.setRankValue(frequencyPercentage);
//        resultVo.setRankLevel(RankLevelEnum.evaluatePerformance(frequencyPercentage));
//        resultVo.setIndustryRank(String.format("企业数字资产半年更新频率在%s行业中排名优于%s企业，排名情况%s", industrySecondName, frequencyPercentage + "%", resultVo.getRankLevel().getName()));

        //设置更新时间
        resultVo.setDataUpdateTime(selfCompanyInfo.getModifyTime());
        return resultVo;
    }


    private HashMap<Integer,Double> aggsEsAvgMin(CompanyDetailDto companyDetailDto) throws IOException {
        HashMap<Integer,Double> resultMap = new HashMap<>();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .filter(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()))
                .filter(QueryBuilders.termQuery("app_type.keyword", companyDetailDto.getAppTypeEnum().getValue()));
        //TODO 因为默认等于0，所以这里过滤数据等于0的
        //组装桶聚合
    	NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("exposure_nested", "number_assets_update_frequency.every_month_update_frequency");
    	TermsAggregationBuilder terms = AggregationBuilders.terms("by_month").field("number_assets_update_frequency.every_month_update_frequency.month");
    	nestedAgg.subAggregation(terms);
    	AvgAggregationBuilder avg = AggregationBuilders.avg("avg").field("number_assets_update_frequency.every_month_update_frequency.number_assets_every_month_update_frequency");
    	terms.subAggregation(avg);
//    	MinAggregationBuilder min = AggregationBuilders.min("min").field("number_assets_update_frequency.every_month_update_frequency.number_assets_every_month_update_frequency");
//    	terms.subAggregation(min);
    	
        // 构造搜索请求
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQuery);
        sourceBuilder.aggregation(nestedAgg);
        sourceBuilder.size(0);

        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        searchRequest.source(sourceBuilder);
        System.out.println(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Nested nested = response.getAggregations().get("exposure_nested");
        if(null != nested) {
        	Terms byMonth = nested.getAggregations().get("by_month");
        	if(null != byMonth) {
        		for (Terms.Bucket bucket : byMonth.getBuckets()) {
                    String month = bucket.getKeyAsString();
                    Avg avgAgg = bucket.getAggregations().get("avg");
                    if (!Double.isNaN(avgAgg.getValue())) {
                        resultMap.put(Integer.parseInt(month),formatTo4DecimalsIfNeeded(avgAgg.getValue()));
                    } else {
                        resultMap.put(Integer.parseInt(month),0.0);
                    }
                }
        	}
        }
        
        
        return resultMap;
    }

    public LinkedHashMap<Integer, Double> sortByRecentMonthDesc(Map<Integer, Double> inputMap) {
        int baseMonth = LocalDate.now().minusMonths(1).getMonthValue(); // 上月作为基准

        List<Map.Entry<Integer, Double>> list = new ArrayList<>(inputMap.entrySet());

        list.sort(Comparator.comparingInt(e -> {
            int month = e.getKey();
            int diff = baseMonth - month;
            return diff >= 0 ? diff : diff + 12; // 计算与基准的偏移量
        }));

        // 倒序
        Collections.reverse(list);
        // 解决数据超过半年的问题，只取最近6个月数据 超过后，移除最早的数据
        if(list.size() > 6){
            list.remove(0);
        }

        LinkedHashMap<Integer, Double> result = new LinkedHashMap<>();
        for (Map.Entry<Integer, Double> entry : list) {
            result.put(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public double formatTo4DecimalsIfNeeded(Double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        BigDecimal original = new BigDecimal(String.valueOf(value));
        if (original.scale() > 4) {
            return original.setScale(4, RoundingMode.HALF_UP).doubleValue();
        } else {
            return value;
        }
    }
}
