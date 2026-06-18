package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.doris.AppDownloadMonthDetail;
import cn.ijiami.appcha.entity.statistics.AppEveMonthIndexInfo;
import cn.ijiami.appcha.entity.statistics.CompanyIndexRepresentativeApp;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.mapper.doris.AppDownloadMonthDetailMapper;
import cn.ijiami.appcha.mapper.doris.AppMonthMarketShareMapper;
import cn.ijiami.appcha.mapper.doris.AppMonthNumberAssetsLifetimeMapper;
import cn.ijiami.appcha.mapper.doris.AppMonthUserAddSpeedMapper;
import cn.ijiami.appcha.service.EsCommonQueryService;
import cn.ijiami.appcha.service.ICompetitivenessService;
import cn.ijiami.appcha.service.edvi.IEdviAiInterpretationService;
import cn.ijiami.appcha.util.MonthUtil;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.common.vo.CompanyRepresentAppVo;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessDetailVo;
import cn.ijiami.common.vo.company.detail.chart.CompetitivenessVo;
import cn.ijiami.common.vo.company.detail.chart.InterpretationCompanyCompetitivenessVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserVipService;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.index.query.*;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.IdsQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilder;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.metrics.*;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2025-5-16 10:53
 */
@Slf4j
@Service
public class CompetitivenessServiceImpl implements ICompetitivenessService {

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private EsCommonQueryService esCommonQueryService;
    @Autowired
    private AppMonthMarketShareMapper appMonthMarketShareMapper;

    @Autowired
    private AppMonthNumberAssetsLifetimeMapper appMonthNumberAssetsLifetimeMapper;

    @Autowired
    private AppMonthUserAddSpeedMapper appMonthUserAddSpeedMapper;
    @Autowired
    private IEdviAiInterpretationService iEdviAiInterpretationService;
    @Autowired
    IUserVipService iUserVipService;
    private final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public List<CompanyCompetitivenessVo> companyChart(CompetitivenessDto competitivenessDto) throws IOException {
        List<CompanyCompetitivenessVo> resultList = new ArrayList<>();
        //根据企业id查询
        EsCompanyLifeIndex companyLifeIndex = elasticsearchRestTemplate.get(competitivenessDto.getCompanyId(), EsCompanyLifeIndex.class);
        if (companyLifeIndex == null){
            return null;
        }
        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = companyLifeIndex.getCompanyIndexRepresentativeApp();
        //赋值
        CompanyCompetitivenessVo vo1 = new CompanyCompetitivenessVo();
        vo1.setIndex(companyLifeIndex.getCompanyMarketShare() != null ? companyLifeIndex.getCompanyMarketShare() : null);
        vo1.setIndexType("1");
        vo1.setAvg(0.0);
        resultList.add(vo1);
        CompanyCompetitivenessVo vo2 = new CompanyCompetitivenessVo();
        vo2.setIndex(companyLifeIndex.getCompanyNumberAssetsLifetime() != null ? companyLifeIndex.getCompanyNumberAssetsLifetime() : null);
        vo2.setIndexType("2");
        vo2.setAvg(0.0);
        resultList.add(vo2);
        CompanyCompetitivenessVo vo3 = new CompanyCompetitivenessVo();
        vo3.setIndex(companyLifeIndex.getCompanyUserAddSpeed() != null ? companyLifeIndex.getCompanyUserAddSpeed() : null);
        vo3.setIndexType("3");
        vo3.setAvg(0.0);
        resultList.add(vo3);
        CompanyCompetitivenessVo vo4 = new CompanyCompetitivenessVo();
        vo4.setIndex(companyLifeIndex.getCompanyCompetitiveness() != null ? companyLifeIndex.getCompanyCompetitiveness() : null);
        vo4.setIndexType("4");
        resultList.add(vo4);
        for (CompanyCompetitivenessVo vo : resultList) {
            switch (vo.getIndexType()) {
                case "1":
                    calculateCompanyAvgAndRanking(companyIndexRepresentativeAppList,vo);
                    break;
                case "2":
                    // 当存在行业的情况下，生存力才进行计算
                    if(Objects.nonNull(companyLifeIndex.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(companyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())){
                        //计算均值
                        BigDecimal avg = esCommonQueryService.countIndustryAverage(companyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),EsInfoConstant.FILED_COMPANY_LIFE_INDEX,"company_number_assets_lifetime",4);
                        vo.setAvg(avg.doubleValue());
                        //计算排名
                        calculateCompanyRanking(companyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),
                                companyLifeIndex.getRegisterTime(),vo);
                    }
                    break;
                case "3":
                    calculateCompanyAvgAndRanking(companyIndexRepresentativeAppList,vo);
                    break;
                case "4":
                    //计算排名
                    if (Objects.nonNull(companyLifeIndex.getEconomyIndustryInfo())){
                        calculateCompanyRanking(companyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),
                                companyLifeIndex.getRegisterTime(),vo);
                    }
                    break;
            }
        }

        return resultList;
    }

    @Override
    public InterpretationCompanyCompetitivenessVo  interpretationCompanyChart(CompetitivenessDto competitivenessDto) throws IOException {
        List<CompanyCompetitivenessVo> resultList = companyChart(competitivenessDto);
        InterpretationCompanyCompetitivenessVo interpretationCompanyCompetitivenessVo=new InterpretationCompanyCompetitivenessVo();
        interpretationCompanyCompetitivenessVo.setCompanyCompetitivenessVos(resultList);
        interpretationCompanyCompetitivenessVo.setAiInterpretation(getAIInterpretation(competitivenessDto.getCompanyId(),resultList));
        //设置ai解读
        return interpretationCompanyCompetitivenessVo;
    }

    public String getAIInterpretation(String companyId, List<CompanyCompetitivenessVo> resultList) {
        Long userId= UserContextHolder.getUserId();
        try {
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            if (Objects.isNull(booleanBaseResponse.getData())){
                booleanBaseResponse.setData(false);
            }
            List<CompanyRepresentAppVo> companyRepresentAppVoList = iEdviAiInterpretationService.getAiInterpretation(companyId, CompanyIndexTypeEnum.getCompetitiveIndexValues());
            //评价市场份额
            String marketShareString = "当前企业市场份额为%s%%，表示该企业旗下代表性应用“%s”市场份额在同类市场中占%s%%。作为对比，行业内应用的平均水平为%s%%。";
            String appName = "--";
            String companyIndex = "--";
            String average = "--";
            //获取市场份额
            CompanyCompetitivenessVo companyCompetitivenessVo = resultList.stream().filter(vo -> "1".equals(vo.getIndexType())).findFirst().orElse(null);
            if (Objects.nonNull(companyCompetitivenessVo)) {
                //获取代表性应用
                CompanyRepresentAppVo companyRepresentAppVo = companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp -> companyRepresentAppVoTemp.getIndexType().equals(CompanyIndexTypeEnum.COMPANY_MARKET_SHARE.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyRepresentAppVo)) {
                    appName = companyRepresentAppVo.getAppName();

                }
                if (Objects.nonNull(companyCompetitivenessVo.getIndex())) {
                    companyIndex = companyCompetitivenessVo.getIndex().toString();
                }
                if (Objects.nonNull(companyCompetitivenessVo.getAvg())) {
                    average = companyCompetitivenessVo.getAvg().toString();
                }

            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }

            marketShareString = String.format(marketShareString, companyIndex, appName, companyIndex, average);
            appName = "--";
            companyIndex = "--";
            average = "--";
            //获取数字资产生存力
            String digitalAssetViabilityString = "数字资产生存力为%s分，表示该企业旗下所有应用综合表现评估得分为%s分，满分为100分。作为对比，行业内企业的平均水平为%s分。";
            //获取数字资产生存力
            CompanyCompetitivenessVo digitalAssetViabilityVo = resultList.stream().filter(vo -> "2".equals(vo.getIndexType())).findFirst().orElse(null);
            if (Objects.nonNull(digitalAssetViabilityVo)) {
                if (Objects.nonNull(digitalAssetViabilityVo.getIndex())) {
                    companyIndex = digitalAssetViabilityVo.getIndex().toString();
                }
                if (Objects.nonNull(digitalAssetViabilityVo.getAvg())) {
                    average = digitalAssetViabilityVo.getAvg().toString();
                }

            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            digitalAssetViabilityString = String.format(digitalAssetViabilityString, companyIndex, companyIndex, average);
            companyIndex = "--";
            average = "--";
            //用户增长速度
            String userAddSpeedString = "用户增长速度为%s%%，表示该企业旗下代表性应用“%s”最近一月的用户增长速度是%s%%。作为对比，行业内应用的平均水平为%s%%。";
            CompanyCompetitivenessVo userAddSpeedVo = resultList.stream().filter(vo -> "3".equals(vo.getIndexType())).findFirst().orElse(null);
            if (Objects.nonNull(userAddSpeedVo)) {
                //获取代表性应用
                CompanyRepresentAppVo companyRepresentAppVo = companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp -> companyRepresentAppVoTemp.getIndexType().equals(CompanyIndexTypeEnum.COMPANY_USER_ADD_SPEED.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyRepresentAppVo)){
                    appName=companyRepresentAppVo.getAppName();
                }
                if (Objects.nonNull(userAddSpeedVo.getIndex())){
                    companyIndex = userAddSpeedVo.getIndex().toString();
                }
                if (Objects.nonNull(userAddSpeedVo.getAvg())){
                    average = userAddSpeedVo.getAvg().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            userAddSpeedString = String.format(userAddSpeedString, companyIndex, appName,companyIndex, average);
            return marketShareString+digitalAssetViabilityString+userAddSpeedString;
        }catch (Exception e){
            log.error("获取企业风险信息失败",e);
            return null;
        }

    }

    private void calculateCompanyRanking(String industryId, String registerTime, CompanyCompetitivenessVo vo) throws IOException {
        if (vo.getIndex() == null){
            vo.setRanking(null);
            return;
        }
        String field;
        switch (vo.getIndexType()) {
            case "2": field = "company_number_assets_lifetime"; break;
            case "4": field = "company_competitiveness"; break;
            default: return;
        }
        //V1.6.3  市场份额为100%时，数字资产生存力为100分时  行业排名直接为优于100%企业
        if ("company_number_assets_lifetime".equals(field)){
            if (Math.abs(vo.getIndex() - 100.0) < 1e-6) {
                vo.setRanking(100.0);
                return;
            }
        }
        //V1.6.4 如果指数为0，排名直接赋值0
        if (Math.abs(vo.getIndex()) < 1e-6){
            vo.setRanking(0.0);
            return;
        }

        // 查询当前行业企业总数
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(
                        EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                .must(QueryBuilders.existsQuery(field)); // 去除行业内空值，空值不参与计算

        Query query = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .build();
        long count = elasticsearchRestTemplate.count(query, EsCompanyLifeIndex.class);


        // Step 1: 指标值大于当前企业的数量
        BoolQueryBuilder gtQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                .must(QueryBuilders.rangeQuery(field).gt(vo.getIndex()));

        CountRequest gtCountRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
        gtCountRequest.query(gtQuery);
        long gtCount = restHighLevelClient.count(gtCountRequest, RequestOptions.DEFAULT).getCount();

        // Step 2: 指标值等于当前企业 且 注册时间更早 的企业数量
        long eqEarlierCount = 0;
        if (registerTime != null && !registerTime.trim().isEmpty()) {
            BoolQueryBuilder eqEarlierQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId))
                    .must(QueryBuilders.termQuery(field, vo.getIndex()))
                    .must(QueryBuilders.rangeQuery("register_time").lt(registerTime));

            CountRequest eqEarlierRequest = new CountRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
            eqEarlierRequest.query(eqEarlierQuery);
            eqEarlierCount = restHighLevelClient.count(eqEarlierRequest, RequestOptions.DEFAULT).getCount();
        }
        long rank = gtCount + eqEarlierCount + 1;
        vo.setRanking(calculateAdvantagePercent(rank, count));
    }

    private void calculateCompanyAvgAndRanking(List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList,CompanyCompetitivenessVo vo) throws IOException {
        if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
            return;
        }
        String field = null;
        CompanyIndexRepresentativeApp companyIndexRepresentativeApp = null;
        if ("1".equals(vo.getIndexType())){
            companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.COMPANY_MARKET_SHARE.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            field = "app_brand_exposure.eve_month_market_share";
        }else if ("3".equals(vo.getIndexType())){
            companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.COMPANY_USER_ADD_SPEED.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            field = "app_brand_exposure.eve_month_user_add_speed";
        }
        if (null == companyIndexRepresentativeApp){
            return;
        }
        //获取代表性应用
        EsAppLifeIndex esAppLifeIndex = findAppchaAppById(companyIndexRepresentativeApp.getAppId());
        if (null == esAppLifeIndex || null == esAppLifeIndex.getEconomyIndustryInfo()){
            return;
        }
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
                vo.setAvg(formatBigDecimal(value,4));
            }
            //计算排名
            calculateCompanyRanking1(esAppLifeIndex,field,lastMonth,vo);
        }
    }

    private void calculateCompanyRanking1(EsAppLifeIndex esAppLifeIndex, String field,int month,CompanyCompetitivenessVo vo) throws IOException {
        if (vo.getIndex() == null){
            vo.setRanking(null);
            return;
        }
        //V1.6.3  市场份额为100%时，数字资产生存力为100分时  行业排名直接为优于100%企业
        if ("app_brand_exposure.eve_month_market_share".equals(field)){
            if (Math.abs(vo.getIndex() - 100.0) < 1e-6) {
                vo.setRanking(100.0);
                return;
            }
        }
        //V1.6.4 如果指数为0，排名直接赋值0
        if (Math.abs(vo.getIndex()) < 1e-6){
            vo.setRanking(0.0);
            return;
        }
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
                                .must(QueryBuilders.termQuery("app_brand_exposure.month", month))
                                .must(QueryBuilders.rangeQuery(field).gt(vo.getIndex())),
                        ScoreMode.None
                )
        );
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        countRequest.query(boolQuery);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        long higherCount = countResponse.getCount();
        long rank = higherCount + 1;

        vo.setRanking(calculateAdvantagePercent(rank, count));
    }

    @Override
    public List<CompetitivenessVo> userAddSpeedChart(CompetitivenessDto competitivenessDto) throws IOException{
        //获取当前月份-1
        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int lastMonth = lastMonthDate.getMonthValue();

        // 获取当前月份倒推6个月
        List<Integer> last6Months = MonthUtil.getLast6Months();
        // 判断是否存在行业- 如果没有行业，不需要计算最大值，最小值
        List<CompetitivenessVo> resultList = new ArrayList<>();
        if(StringUtils.isNotEmpty(competitivenessDto.getIndustrySecondId())){
            resultList = getMaxAndAvg(competitivenessDto,"app_brand_exposure.eve_month_user_add_speed");
        }else {
            // 构造6个月的CompetitivenessVo值并且添加到resultList中
            for (Integer month : last6Months) {
                CompetitivenessVo vo = new CompetitivenessVo();
                vo.setMonth(month);
                vo.setIndustryAvg(0.0);
                vo.setIndustryMax(0.0);
                resultList.add(vo);
            }
        }
        //获取6个月平均值和最大值
        //根据资产集合查询资产
        List<EsAppLifeIndex> appLifeIndexList = getAppLifeIndexList(competitivenessDto.getAppIds());
        //组装数据
        for (CompetitivenessVo vo : resultList) {
            List<CompetitivenessDetailVo> detailVoList = new ArrayList<>();
            for (EsAppLifeIndex appLifeIndex : appLifeIndexList) {
                List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = appLifeIndex.getAppEveMonthIndexInfo();
                //如果没有数据直接赋值0
                if (appEveMonthIndexInfoList == null){
                    CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                    detailVo.setAppId(appLifeIndex.getId());
                    detailVo.setAppName(appLifeIndex.getName());
                    detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                    detailVo.setValue(null);
                    detailVoList.add(detailVo);
                    continue;
                }
                for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
                    if (appEveMonthIndexInfo.getMonth().equals(vo.getMonth())) {
                        CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                        detailVo.setAppId(appLifeIndex.getId());
                        detailVo.setAppName(appLifeIndex.getName());
                        detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                        detailVo.setValue(appEveMonthIndexInfo.getEveMonthUserAddSpeed());
                        if (vo.getMonth() == lastMonth){
                            if (appLifeIndex.getModifyTime() != null){
                                detailVo.setModifyTime(appLifeIndex.getModifyTime());
                            }else {
                                detailVo.setModifyTime(SDF.format(new Date()));
                            }
                        }
                        detailVoList.add(detailVo);
                    }
                }
            }
            vo.setDetailVoList(detailVoList);
        }
        //排序
        sortByRecentMonthDesc(resultList);
        return resultList;
    }


    /**
     * @param competitivenessDto
     * @return
     * @throws IOException
     */
    @Override
    public List<CompetitivenessVo> marketShareChart(CompetitivenessDto competitivenessDto) throws IOException{
        //获取当前月份-1
        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int lastMonth = lastMonthDate.getMonthValue();


        // 获取当前月份倒推6个月
        List<Integer> last6Months = MonthUtil.getLast6Months();
        // 判断是否存在行业- 如果没有行业，不需要计算最大值，最小值
        List<CompetitivenessVo> resultList = new ArrayList<>();
        if(StringUtils.isNotEmpty(competitivenessDto.getIndustrySecondId())){
            resultList = getMaxAndAvg(competitivenessDto,"app_brand_exposure.eve_month_market_share");
        }else {
            // 构造6个月的CompetitivenessVo值并且添加到resultList中
            for (Integer month : last6Months) {
                CompetitivenessVo vo = new CompetitivenessVo();
                vo.setMonth(month);
                vo.setIndustryAvg(0.0);
                vo.setIndustryMax(0.0);
                resultList.add(vo);
            }
        }
        //获取6个月平均值和最大值
        //根据资产集合查询资产
        List<EsAppLifeIndex> appLifeIndexList = getAppLifeIndexList(competitivenessDto.getAppIds());
        //组装数据
        for (CompetitivenessVo vo : resultList) {
            List<CompetitivenessDetailVo> detailVoList = new ArrayList<>();
            for (EsAppLifeIndex appLifeIndex : appLifeIndexList) {
                List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = appLifeIndex.getAppEveMonthIndexInfo();
                //如果没有数据直接赋值0
                if (appEveMonthIndexInfoList == null){
                    CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                    detailVo.setAppId(appLifeIndex.getId());
                    detailVo.setAppName(appLifeIndex.getName());
                    detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                    if (appLifeIndex.getEconomyIndustryInfo() != null){
                        detailVo.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                        detailVo.setIndustrySecondName(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                    }
                    detailVo.setValue(null);
                    detailVoList.add(detailVo);
                    continue;
                }
                for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
                    if (appEveMonthIndexInfo.getMonth().equals(vo.getMonth())) {
                        CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                        detailVo.setAppId(appLifeIndex.getId());
                        detailVo.setAppName(appLifeIndex.getName());
                        detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                        if (appLifeIndex.getEconomyIndustryInfo() != null){
                            detailVo.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                            detailVo.setIndustrySecondName(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                        }
                        detailVo.setValue(appEveMonthIndexInfo.getEveMonthMarketShare());
                        if (vo.getMonth() == lastMonth){
                            if (appLifeIndex.getModifyTime() != null){
                                detailVo.setModifyTime(appLifeIndex.getModifyTime());
                            }else {
                                detailVo.setModifyTime(SDF.format(new Date()));
                            }
                        }
                        detailVoList.add(detailVo);
                    }
                }
            }
            vo.setDetailVoList(detailVoList);
        }
        //排序
        sortByRecentMonthDesc(resultList);
        return resultList;
    }

    /**
     * 生存力=下载量标准得分*60%+存活时间标准得分*10%+上月搜索指数标准得分*30%
     * @param competitivenessDto
     * @return
     */
    @Override
    //@Cacheable(value = "userCache", key = "#userId")
    public List<CompetitivenessVo> digitalAssetViability(CompetitivenessDto competitivenessDto) throws IOException {

        //6个月月份集合
        /*LocalDate now = LocalDate.now();
        List<Integer> months = IntStream.range(1, 7)
                .mapToObj(i -> now.minusMonths(i).getMonthValue())
                .collect(Collectors.toList());*/

        //过滤掉生存力为空的数据，如果为空需要计算
        /*List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = appLifeIndex.getAppEveMonthIndexInfo().
                stream().filter(appEveMonthIndexInfo -> appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime() != null)
                .collect(Collectors.toList());*/

        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int lastMonth = lastMonthDate.getMonthValue();
        // 获取当前月份倒推6个月
        List<Integer> last6Months = MonthUtil.getLast6Months();
        List<CompetitivenessVo> resultList = new ArrayList<>();
        if(StringUtils.isNotEmpty(competitivenessDto.getIndustrySecondId())){
            resultList = getMaxAndAvg(competitivenessDto,"app_brand_exposure.eve_month_number_assets_lifetime");

        }else {
            // 构造6个月的CompetitivenessVo值并且添加到resultList中
            for (Integer month : last6Months) {
                CompetitivenessVo vo = new CompetitivenessVo();
                vo.setMonth(month);
                vo.setIndustryAvg(0.0);
                vo.setIndustryMax(0.0);
                resultList.add(vo);
            }
        }

        //获取6个月平均值和最大值
        //根据资产集合查询资产
        List<EsAppLifeIndex> appLifeIndexList = getAppLifeIndexList(competitivenessDto.getAppIds());
        //组装数据
        for (CompetitivenessVo vo : resultList) {
            //如果是上个月，则自己计算生存力
            if (vo.getMonth() == lastMonth){
                calculateSurvivability(vo,competitivenessDto,appLifeIndexList);
                continue;
            }
            List<CompetitivenessDetailVo> detailVoList = new ArrayList<>();
            for (EsAppLifeIndex appLifeIndex : appLifeIndexList) {
                List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = appLifeIndex.getAppEveMonthIndexInfo();
                //如果没有数据直接赋值0
                if (appEveMonthIndexInfoList == null){
                    CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                    detailVo.setAppId(appLifeIndex.getId());
                    detailVo.setAppName(appLifeIndex.getName());
                    detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                    if (appLifeIndex.getEconomyIndustryInfo() != null){
                        detailVo.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                        detailVo.setIndustrySecondName(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                    }
                    detailVo.setValue(null);
                    detailVoList.add(detailVo);
                    continue;
                }
                for (AppEveMonthIndexInfo appEveMonthIndexInfo : appEveMonthIndexInfoList) {
                    if (appEveMonthIndexInfo.getMonth().equals(vo.getMonth())) {
                        CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
                        detailVo.setAppId(appLifeIndex.getId());
                        detailVo.setAppName(appLifeIndex.getName());
                        detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
                        if (appLifeIndex.getEconomyIndustryInfo() != null){
                            detailVo.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                            detailVo.setIndustrySecondName(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                        }
                        detailVo.setValue(appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime());
                        detailVoList.add(detailVo);
                    }
                }
            }
            vo.setDetailVoList(detailVoList);
        }
        //排序
        sortByRecentMonthDesc(resultList);
        return resultList;
    }

    private void calculateSurvivability(CompetitivenessVo vo,CompetitivenessDto competitivenessDto,List<EsAppLifeIndex> appLifeIndexList) throws IOException {
        LocalDate now = LocalDate.now();
        LocalDate lastMonthDate = now.minusMonths(1);
        int year = lastMonthDate.getYear();
        int month = lastMonthDate.getMonthValue();
        //appDownloadMonthDetailMapper
        List<CompetitivenessDetailVo> detailVoList = new ArrayList<>();
        for (EsAppLifeIndex appLifeIndex : appLifeIndexList) {
            CompetitivenessDetailVo detailVo = new CompetitivenessDetailVo();
            detailVo.setAppId(appLifeIndex.getId());
            detailVo.setAppName(appLifeIndex.getName());
            detailVo.setSuspectedToBe(appLifeIndex.getSuspectedToBe());
            if (appLifeIndex.getEconomyIndustryInfo() != null){
                detailVo.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                detailVo.setIndustrySecondName(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
            }

            // 生存力组成分数
            BigDecimal downloadScore = BigDecimal.ZERO;
            BigDecimal lifetimeScore = BigDecimal.ZERO;
            BigDecimal searchIndexScore = BigDecimal.ZERO;

            if(Objects.isNull(appLifeIndex.getEconomyIndustryInfo())){
                detailVo.setValue(null);
                detailVo.setModifyTime(SDF.format(new Date()));
                detailVoList.add(detailVo);
                continue;
            }

            //1.获取下载量并计算下载量标准得分   两种方案：1：取原数据的下载量，但是存在数据误算    2：取dorios的数据，存在数据缺失
            //Map<String,Long> downloadMap = getMaxAndMin(appLifeIndex.getId(),competitivenessDto);
            CompetitivenessDto competitivenessDtoNew = new CompetitivenessDto();
            // competitivenessDto的属性copy给新的competitivenessDtoNew
            BeanUtils.copyProperties(competitivenessDto,competitivenessDtoNew);
            if(StringUtils.isEmpty(competitivenessDtoNew.getIndustrySecondId()) && Objects.nonNull(appLifeIndex.getEconomyIndustryInfo())){
                competitivenessDtoNew.setIndustrySecondId(appLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
            }

            QueryWrapper<AppDownloadMonthDetail> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("id",appLifeIndex.getId());
            queryWrapper.eq("industry_id",competitivenessDtoNew.getIndustrySecondId());
            queryWrapper.eq("year",year);
            queryWrapper.eq("month",month);
            AppDownloadMonthDetail appDownloadMonthDetail =  appDownloadMonthDetailMapper.selectOne(queryWrapper);
            if (null != appDownloadMonthDetail && 0 != appDownloadMonthDetail.getTotalDownloadCount() && StringUtils.isNotEmpty(competitivenessDtoNew.getIndustrySecondId())) {
                //根据行业查询app下载量最大值和最小值
                Map<String, Long> map = appDownloadMonthDetailMapper.findMaxAndMinByIndustryId(competitivenessDtoNew.getIndustrySecondId(),year,month);
                downloadScore = BigDecimal.valueOf(calculateScore(appDownloadMonthDetail.getTotalDownloadCount(), map));
            }

            //2.获取存活时间并计算存活时间标准得分
            if (appLifeIndex.getNumberAssetsLifetime() != null && StringUtils.isNotEmpty(competitivenessDtoNew.getIndustrySecondId())) {
                Map<String,Long> numberAssetsLifetimMap = getMaxAndMin1(competitivenessDtoNew,"number_assets_lifetime");
                lifetimeScore = BigDecimal.valueOf(calculateScore(appLifeIndex.getNumberAssetsLifetime().longValue(), numberAssetsLifetimMap));
            }

            //3.获取搜索指数并计算搜索指数标准得分
            if (appLifeIndex.getAppSearchIndex() != null && StringUtils.isNotEmpty(competitivenessDtoNew.getIndustrySecondId())) {
                Map<String,Long> searchIndexMap = getMaxAndMin1(competitivenessDtoNew,"app_search_index");
                searchIndexScore = BigDecimal.valueOf(calculateScore(appLifeIndex.getAppSearchIndex(), searchIndexMap));
            }

            //4.计算生存力  单月生存力=下载量标准得分*60%+存活时间标准得分*10%+上月搜索指数标准得分*30%
            BigDecimal totalScore = downloadScore.multiply(BigDecimal.valueOf(0.9))
                    .add(lifetimeScore.multiply(BigDecimal.valueOf(0.05)))
                    .add(searchIndexScore.multiply(BigDecimal.valueOf(0.05)))
                    .setScale(4, RoundingMode.HALF_UP);
            detailVo.setValue(totalScore.doubleValue());
            detailVo.setModifyTime(SDF.format(new Date()));
            detailVoList.add(detailVo);
        }
        vo.setDetailVoList(detailVoList);
    }

    public double calculateScore(long currentValue,Map<String, Long> map) {
        long min = map.getOrDefault("minValue", 0L);
        long max = map.getOrDefault("maxValue", 0L);
        if (max == min || currentValue == 0) {
            // 避免除以0，分母为0时默认返回100或0（可根据业务调整）
            return 0;
        }
        // 使用 BigDecimal 保证精度并四舍五入保留 4 位小数
        BigDecimal numerator = BigDecimal.valueOf(currentValue - min);
        BigDecimal denominator = BigDecimal.valueOf(max - min);
        BigDecimal score = numerator
                .divide(denominator, 10, RoundingMode.HALF_UP) // 先保留足够精度
                .multiply(BigDecimal.valueOf(100))
                .setScale(4, RoundingMode.HALF_UP); // 再保留4位小数
        return score.doubleValue();
    }

    /**
     * 根据ids查询app指标
     * @param ids
     * @return
     */
    private List<EsAppLifeIndex> getAppLifeIndexList(List<String> ids){
        IdsQueryBuilder idsQuery = QueryBuilders.idsQuery().addIds(ids.toArray(new String[0]));
        // 构建查询对象
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(idsQuery)
                .withMaxResults(ids.size())
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "suspected_to_be", "app_type", "name", "economy_industry_info","app_brand_exposure"}, null))
                .build();
        SearchHits<EsAppLifeIndex> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        return searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    /**
     * 获取每个月最大值和平均值
     * @param competitivenessDto
     * @param fileId
     * @return
     * @throws IOException
     */
    private List<CompetitivenessVo> getMaxAndAvg(CompetitivenessDto competitivenessDto,String fileId) throws IOException {
        List<CompetitivenessVo> resultList = new ArrayList<>();
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .filter(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, competitivenessDto.getIndustrySecondId()))
                .filter(QueryBuilders.termQuery("app_type.keyword", competitivenessDto.getAppTypeEnum().getValue()));
        NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("exposure_nested", "app_brand_exposure")
                .subAggregation(
                        AggregationBuilders.terms("by_month")
                                .field("app_brand_exposure.month")
                                .size(6)
                                .subAggregation(AggregationBuilders.avg("avg").field(fileId))
                                .subAggregation(AggregationBuilders.max("max").field(fileId)));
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
            CompetitivenessVo vo = new CompetitivenessVo();
            vo.setMonth(Integer.parseInt(month));
            if (!Double.isNaN(avgAgg.getValue())) {
                if ("eve_month_user_add_speed".equals(fileId)){
                    vo.setIndustryAvg(formatBigDecimal(avgAgg.getValue(),8));
                }else {
                    vo.setIndustryAvg(formatBigDecimal(avgAgg.getValue(),4));
                }
            } else {
                vo.setIndustryAvg(0.0);
            }
            vo.setIndustryMax(!Double.isNaN(maxAgg.getValue()) ? maxAgg.getValue() : 0.0);
            resultList.add(vo);
        }
        return resultList;
    }


    /**
     * 取行业最大值最小值，取zy_masp_appcha_app表数据
     * @param competitivenessDto
     * @param field
     * @return
     * @throws IOException
     */
    private Map<String,Long> getMaxAndMin1(CompetitivenessDto competitivenessDto,String field) throws IOException {
        Map<String,Long> resultMap = new HashMap<>();

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder()
                .size(0)
                .query(QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, competitivenessDto.getIndustrySecondId()))
                        .must(QueryBuilders.termQuery("app_type", competitivenessDto.getAppTypeEnum().getValue()))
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
        resultMap.put("maxValue",maxValue);
        resultMap.put("minValue",minValue);
        return resultMap;
    }

    /**
     * 按“当前时间的上一个月”为基准，对 CompetitivenessVo 列表按月份倒序排序（支持跨年）
     * @param data 原始列表
     */
    public void sortByRecentMonthDesc(List<CompetitivenessVo> data) {
        int baseMonth = LocalDate.now().minusMonths(1).getMonthValue(); // 上月作为基准
        data.sort(Comparator.comparingInt(vo -> {
            int month = vo.getMonth();
            int diff = baseMonth - month;
            return diff >= 0 ? diff : diff + 12; // 距离越小，排得越前
        }));
        Collections.reverse(data); // 倒序
    }

    /**
     * 如果小数位大于4，保留4位小数
     * @param value
     * @return
     */
    public double formatBigDecimal(Double value,int scale) {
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


    /**
     * 计算优于同行的百分比
     * 公式：(1 - (rank - 1) / total) * 100%
     *
     * @param rank  行业排名（第1名就是1）
     * @param total 同行业企业总数
     * @return 百分比，保留两位小数（0~100）
     */
    public static double calculateAdvantagePercent(long rank, long total) {
        if (total <= 0 || rank <= 0) {
            return 0.0;
        }
        BigDecimal rankMinusOne = BigDecimal.valueOf(rank - 1);
        BigDecimal totalDecimal = BigDecimal.valueOf(total);
        // (1 - (rank - 1) / total)
        BigDecimal fraction = BigDecimal.ONE.subtract(rankMinusOne.divide(totalDecimal, 10, RoundingMode.HALF_UP));
        BigDecimal percent = fraction.multiply(BigDecimal.valueOf(100));
        // 保留两位小数
        return percent.setScale(2, RoundingMode.HALF_UP).doubleValue();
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
