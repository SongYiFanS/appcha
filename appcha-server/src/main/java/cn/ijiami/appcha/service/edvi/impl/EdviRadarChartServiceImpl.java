package cn.ijiami.appcha.service.edvi.impl;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.statistics.CompanyIndexRepresentativeApp;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.edvi.IEdviAiInterpretationService;
import cn.ijiami.appcha.service.edvi.IEdviRadarChartService;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.CompanyRepresentAppVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarChartVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviTableVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserVipService;
import lombok.extern.slf4j.Slf4j;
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
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

import static cn.ijiami.appcha.util.edvi.DynamicSortUtils.calculatePercentage;

/**
 * 雷达图模块数据实现逻辑
 *
 * @author mxn
 * @date 9:53 2025/2/28
 **/
@Slf4j
@Service
public class EdviRadarChartServiceImpl implements IEdviRadarChartService {
    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    IEdviAiInterpretationService iEdviAiInterpretationService;
    @Autowired
    IUserVipService iUserVipService;


    @Override
    public CompanyEdviRadarSetVo getEdviAccountInfo(CompanyDetailDto companyDetailDto) throws Exception {
        CompanyEdviRadarSetVo resultVo = new CompanyEdviRadarSetVo();
        //主企业信息
        EsCompanyLifeIndex esCompanyLifeIndex = new EsCompanyLifeIndex();
        esCompanyLifeIndex.setId(companyDetailDto.getCompanyInfoId());
        EsCompanyLifeIndex companyInfo = companyLifeIndexService.getById(esCompanyLifeIndex, EsCompanyLifeIndex.class);
        if (companyInfo == null) {
            return null;
        }
        //更新时间
        resultVo.setDataUpdateTime(companyInfo.getModifyTime());
        //公司总数
        int companyTotal = companyLifeIndexService.calculateTotal(companyInfo.getEconomyIndustryInfo().getIndustrySecondId(), null);
        //获取表格内容
        List<CompanyEdviTableVo> edviTableVoList = cleanEdviTableData(companyInfo, companyTotal);
        resultVo.setCompanyEdviTableVoList(edviTableVoList);
        //生成雷达图数据
        CompanyEdviRadarChartVo radarChartVo = cleanEdviRadarChart(companyInfo, edviTableVoList);
        resultVo.setCompanyEdviRadarChartVo(radarChartVo);
        //将ai 解读的 使用一个方法
        resultVo.setAiInterpretation(getAiInterpretation(companyDetailDto.getCompanyInfoId(), edviTableVoList));
        return resultVo;
    }

    private String getAiInterpretation(String companyInfoId, List<CompanyEdviTableVo> edviTableVoList) {
        Long userId= UserContextHolder.getUserId();
        try {
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            if (Objects.isNull(booleanBaseResponse.getData())){
                booleanBaseResponse.setData(false);
            }
            List<CompanyRepresentAppVo> companyRepresentAppVos = iEdviAiInterpretationService.getAiInterpretation(companyInfoId, CompanyIndexTypeEnum.getVitalityIndexValues());
            //组装ai 解读信息
            String aiInterpretation = "数字资产存活率为%s，表示该企业所有已上线的应用目前保持%s正常运行。作为对比，行业内企业的平均数字资产存活率为%s%%。";
            String companyRepresentAppVoNumberAssetsLifetimeString = "当前企业数字资产的寿命为%s个月，表示该企业旗下代表性应用“%s”自上线以来已持续运营%s个月。作为对比，行业内应用的平均寿命为%s个月。";
            //获取数字资产寿命的代表性应用 从companyRepresentAppVos中
            CompanyRepresentAppVo companyRepresentAppVoNumberAssetsLifetime = companyRepresentAppVos.stream().filter(companyRepresentAppVoNumberAssetsLifetimeTemp -> companyRepresentAppVoNumberAssetsLifetimeTemp.getIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue())).findFirst().orElse(null);
            String appName = "--";
            String companyIndex = "--";
            String average = "--";
            if (Objects.nonNull(companyRepresentAppVoNumberAssetsLifetime)) {
                //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
                appName = companyRepresentAppVoNumberAssetsLifetime.getAppName();
                CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyEdviTableVo)) {
                    companyIndex = companyEdviTableVo.getCompanyIndex();
                    average = companyEdviTableVo.getIndustryAvg().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            companyRepresentAppVoNumberAssetsLifetimeString=String.format(companyRepresentAppVoNumberAssetsLifetimeString,companyIndex,appName,companyIndex,average);
            appName = "--";
            companyIndex = "--";
            companyIndex = "--";
            //获取数字资产更新间隔的代表性应用
            String companyRepresentAppVoNumberAssetsUpdateIntervalString = "数字资产更新间隔为%s天，表示该企业旗下代表性应用“%s”自上线以来已持续运营%s个月。作为对比，行业内应用的平均更新间隔为%s天。";
            CompanyRepresentAppVo companyRepresentAppVoNumberAssetsUpdateInterval = companyRepresentAppVos.stream().filter(companyRepresentAppVoNumberAssetsUpdateIntervalTemp -> companyRepresentAppVoNumberAssetsUpdateIntervalTemp.getIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue())).findFirst().orElse(null);
            if (Objects.nonNull(companyRepresentAppVoNumberAssetsUpdateInterval)) {
                //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
                appName = companyRepresentAppVoNumberAssetsUpdateInterval.getAppName();
                CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyEdviTableVo)) {
                    companyIndex=companyEdviTableVo.getCompanyIndex();
                    average=companyEdviTableVo.getIndustryAvg().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            companyRepresentAppVoNumberAssetsUpdateIntervalString=String.format(companyRepresentAppVoNumberAssetsUpdateIntervalString,companyIndex,appName,companyIndex,average);
            appName = "--";
            average = "--";
            //获取数字资产生态依赖度的代表
            CompanyRepresentAppVo companyRepresentAppVoNumberAssetsImplantSdkApi = companyRepresentAppVos.stream().filter(companyRepresentAppVoNumberAssetsImplantSdkApiTemp -> companyRepresentAppVoNumberAssetsImplantSdkApiTemp.getIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue())).findFirst().orElse(null);
            if (Objects.nonNull(companyRepresentAppVoNumberAssetsImplantSdkApi)) {
                //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
                appName = companyRepresentAppVoNumberAssetsImplantSdkApi.getAppName();
                CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyEdviTableVo)) {
                    companyIndex=companyEdviTableVo.getCompanyIndex();
                    average=companyEdviTableVo.getIndustryAvg().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            String companyRepresentAppVoNumberAssetsImplantSdkApiString = "数字资产生态依赖度为%s个，说明该企业旗下代表性应用“%s”总共接入了%s个第三方SDK。行业平均每个应用接入的SDK数量为%s个。";
            companyRepresentAppVoNumberAssetsImplantSdkApiString=String.format(companyRepresentAppVoNumberAssetsImplantSdkApiString,companyIndex,appName,companyIndex,average);
            appName = "--";
            average = "--";
            companyIndex = "--";
            //获取数字资产生态依赖度的代表
            String companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequencyString = "数字资产近半年的更新频率为%s天/次，即该企业旗下代表性应用“%s”最近半年每%s天更新1次版本。行业内应用近半年的平均更新频率为每%s天更新1次版本。";
            CompanyRepresentAppVo companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequency = companyRepresentAppVos.stream().filter(companyRepresentAppVoNumberAssetsImplantSdkApiTemp -> companyRepresentAppVoNumberAssetsImplantSdkApiTemp.getIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue())).findFirst().orElse(null);
            if (Objects.nonNull(companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequency)) {
                //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
                appName = companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequency.getAppName();
                CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals(CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue())).findFirst().orElse(null);
                if (Objects.nonNull(companyEdviTableVo)) {
                    companyIndex=companyEdviTableVo.getCompanyIndex();
                    average=companyEdviTableVo.getIndustryAvg().toString();
                }
            }
            companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequencyString=String.format(companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequencyString,companyIndex,appName,companyIndex,average);
            average = "--";
            companyIndex = "--";
            //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
            CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals("number_assets_survival_rate")).findFirst().orElse(null);
            if (Objects.nonNull(companyEdviTableVo)) {
                companyIndex = companyEdviTableVo.getCompanyIndex();
                average = companyEdviTableVo.getIndustryAvg().toString();
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            aiInterpretation = String.format(aiInterpretation, companyIndex, companyIndex, average);
            return companyRepresentAppVoNumberAssetsLifetimeString+companyRepresentAppVoNumberAssetsUpdateIntervalString+companyRepresentAppVoNumberAssetsImplantSdkApiString+companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequencyString+aiInterpretation;
        }catch (Exception e){
            log.error("edvi表格数据清洗异常",e);
            return null;
        }
    }


    /**
     * edvi表格数据清洗
     *
     * @param companyInfo 企业主体
     * @return java.util.List<cn.ijiami.common.vo.company.detail.edvi.CompanyEdviTableVo>
     * @author mxn
     * @date 12:14 2025/2/26
     **/
    public List<CompanyEdviTableVo> cleanEdviTableData(EsCompanyLifeIndex companyInfo, int companyTotal) throws IOException {

        //数字资产寿命(月)
        String companyIndex = null == companyInfo.getNumberAssetsLifetime() ? null : String.valueOf(companyInfo.getNumberAssetsLifetime());
        Double companyIndexValue = null == companyInfo.getNumberAssetsLifetime() ? null : Double.valueOf(companyInfo.getNumberAssetsLifetime());
        CompanyEdviTableVo lifeTimeEntity = new CompanyEdviTableVo("数字资产寿命(月)", companyIndex,companyIndexValue,CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue());
        //获取均值和排名
        getAvgAndRank(companyInfo,CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue(),lifeTimeEntity,"number_assets_lifetime");

        //数字资产更新间隔(天)
        String updateIntervalEntityIndex = null == companyInfo.getNumberAssetsUpdateInterval() ? null : String.valueOf(companyInfo.getNumberAssetsUpdateInterval());
        Double updateIntervalEntityIndexValue = null == companyInfo.getNumberAssetsUpdateInterval() ? null : companyInfo.getNumberAssetsUpdateInterval();
        CompanyEdviTableVo updateIntervalEntity = new CompanyEdviTableVo("数字资产更新间隔(天)", updateIntervalEntityIndex,updateIntervalEntityIndexValue,CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue());
        //获取均值和排名
        getAvgAndRank(companyInfo,CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue(),updateIntervalEntity,"number_assets_update_interval");

        //数字资产生态依赖度(个)
        String implantEntityIndex = null == companyInfo.getNumberAssetsImplantSdkApi() ? null : String.valueOf(companyInfo.getNumberAssetsImplantSdkApi());
        Double implantEntityIndexValue = null == companyInfo.getNumberAssetsImplantSdkApi() ? null : Double.valueOf(companyInfo.getNumberAssetsImplantSdkApi());
        CompanyEdviTableVo implantEntity = new CompanyEdviTableVo("数字资产生态依赖度(个)", implantEntityIndex,implantEntityIndexValue,CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue());
        //获取均值和排名
        getAvgAndRank(companyInfo,CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue(),implantEntity,"number_assets_implant_sdk_api");

        //数字资产半年更新频率(次/月)
        String frequencyEntityIndex = null == companyInfo.getNumberAssetsHalfYearUpdateFrequency() ? null : String.valueOf(companyInfo.getNumberAssetsHalfYearUpdateFrequency());
        Double frequencyEntityIndexValue = null == companyInfo.getNumberAssetsHalfYearUpdateFrequency() ? null : companyInfo.getNumberAssetsHalfYearUpdateFrequency();
        CompanyEdviTableVo frequencyEntity = new CompanyEdviTableVo("数字资产半年更新频率(次/月)", frequencyEntityIndex,frequencyEntityIndexValue,CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue());
        //获取均值和排名
        getAvgAndRank(companyInfo,CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue(),frequencyEntity,"number_assets_every_month_update_frequency");

        //数字资产存活率
        Double survivalRate = companyInfo.getNumberAssetsSurvivalRate();
        if (Objects.nonNull(survivalRate)) {
            BigDecimal result = BigDecimal.valueOf(survivalRate)
                    .multiply(BigDecimal.valueOf(100))
                    .setScale(0, RoundingMode.HALF_UP);
            survivalRate = result.doubleValue();
        }
        Double survivalEntityIndexValue = survivalRate;
        CompanyEdviTableVo survivalRateEntity = new CompanyEdviTableVo("数字资产存活率",null == survivalRate ? null : (String.valueOf(survivalRate) + "%"),survivalEntityIndexValue,"number_assets_survival_rate");
        if(Objects.nonNull(companyInfo.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(companyInfo.getEconomyIndustryInfo().getIndustrySecondId())) {
            BigDecimal avgSurvivalRate = companyLifeIndexService.countAvgByField(companyInfo.getEconomyIndustryInfo().getIndustrySecondId(), "number_assets_survival_rate");
            survivalRateEntity.setIndustryAvg(NumberUtil.mul(DoubleToBigDecimalUtil.formatToBigDecimal(avgSurvivalRate.doubleValue(), 4), 100));
            //名次
            //V1.3.2如果企业指数为空，直接返回null  当数字资产存活率为100%时，行业排名直接为优于100%企业
            if(null != companyInfo.getNumberAssetsSurvivalRate()) {
                if (Math.abs(companyInfo.getNumberAssetsSurvivalRate() - 100.0) < 1e-6){
                    survivalRateEntity.setRanking(100);
                    survivalRateEntity.setRankValue(100.0);
                    survivalRateEntity.setIndustryRank(String.format("优于%s同行", 100 + "%"));
                    survivalRateEntity.setRankLevel(RankLevelEnum.evaluatePerformance(100.0));
                }else if(Math.abs(companyInfo.getNumberAssetsSurvivalRate()) < 1e-6){
                    //V1.6.4 如果指数为0，排名直接赋值0
                    survivalRateEntity.setRanking(0);
                    survivalRateEntity.setRankValue(0.0);
                    survivalRateEntity.setIndustryRank(String.format("优于%s同行", 0 + "%"));
                    survivalRateEntity.setRankLevel(RankLevelEnum.evaluatePerformance(0.0));
                }else {
                    Integer survivalRateRanking = companyLifeIndexService.calculateRank(companyInfo.getEconomyIndustryInfo().getIndustrySecondId(), "number_assets_survival_rate", companyInfo.getNumberAssetsSurvivalRate(),"register_time",companyInfo.getRegisterTime());
                    survivalRateEntity.setRanking(survivalRateRanking);
                    double survivalRatePercentage = calculatePercentage(survivalRateRanking, companyTotal);
                    survivalRateEntity.setRankValue(survivalRatePercentage);
                    survivalRateEntity.setIndustryRank(String.format("优于%s同行", survivalRatePercentage + "%"));
                    survivalRateEntity.setRankLevel(RankLevelEnum.evaluatePerformance(survivalRatePercentage));
                }
            }
        }

        return Arrays.asList(lifeTimeEntity, updateIntervalEntity, implantEntity, frequencyEntity, survivalRateEntity);
    }

    /**
     * edvi雷达图
     *
     * @param companyInfo     主企业信息对象
     * @param edviTableVoList 总计列表对象
     * @return cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarChartVo
     * @author mxn
     * @date 18:16 2025/2/26
     **/
    public CompanyEdviRadarChartVo cleanEdviRadarChart(EsCompanyLifeIndex companyInfo, List<CompanyEdviTableVo> edviTableVoList) {
        CompanyEdviRadarChartVo edviRadarChartVo = new CompanyEdviRadarChartVo();
        Map<String, Integer> radarDataMap = new HashMap<>();
        double totalScore = 0;
        double rankPercentage = 0;
        for (CompanyEdviTableVo obj : edviTableVoList) {
            //计算得分
            radarDataMap.put(obj.getIndexName(), null);

            if(null != obj.getRanking()) {
                double score = obj.getRankValue();
                totalScore = totalScore + score;
                if(Objects.nonNull(obj.getRankLevel())){
                    rankPercentage = rankPercentage + obj.getRankValue();
                }
                radarDataMap.put(obj.getIndexName(), (int)Math.round(score));
            }
        }

        edviRadarChartVo.setResultMap(radarDataMap);
        edviRadarChartVo.setRadarScore((int)Math.round(totalScore / 5));
        //计算百分比 结果保留两位小数
        rankPercentage = Math.round(rankPercentage / 5);
        edviRadarChartVo.setConclusion(String.format("优于%s的同行", rankPercentage + "%"));

        return edviRadarChartVo;
    }


    private void getAvgAndRank(EsCompanyLifeIndex companyInfo,String indexType,CompanyEdviTableVo vo,String fieIdKey) throws IOException {
        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = companyInfo.getCompanyIndexRepresentativeApp();
        if (null != companyIndexRepresentativeAppList && companyIndexRepresentativeAppList.size() > 0){
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> indexType.equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null != companyIndexRepresentativeApp){
                EsAppLifeIndex esAppLifeIndex = appLifeIndexService.findById(companyIndexRepresentativeApp.getAppId());
                if (null != esAppLifeIndex && null != esAppLifeIndex.getEconomyIndustryInfo()){

                    //获取代表性应用的 分类总数
                    int total = appLifeIndexService.calculateTotal(esAppLifeIndex.getAppType(), esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(), fieIdKey);

                    //数字资产半年更新频率需要单独计算
                    if (CompanyIndexTypeEnum.NUMBER_ASSETS_HALF_YEAR_UPDATE_FREQUENCY.getValue().equals(indexType)){
                        //数字资产半年更新频率获取均值
                        getNumberAssetsUpdateIntervalAvg(esAppLifeIndex,vo);
                        //V1.3.2如果企业指数为空，直接返回null
                        if(null == companyInfo.getNumberAssetsHalfYearUpdateFrequency()) {
                            return;
                        }
                        //V1.6.4 如果指数为0，排名直接赋值0
                        if (Math.abs(companyInfo.getNumberAssetsHalfYearUpdateFrequency()) < 1e-6){
                            vo.setRanking(0);
                            vo.setRankValue(0.0);
                            vo.setIndustryRank(String.format("优于%s同行", 0 + "%"));
                            //排名情况
                            vo.setRankLevel(RankLevelEnum.evaluatePerformance(0.0));
                            return;
                        }
                        //排名
                        getNumberAssetsUpdateIntervalRank(esAppLifeIndex,vo);
                        return;
                    }

                    //行业均值
                    BigDecimal avgLifeTime = appLifeIndexService.countAvgByField(esAppLifeIndex.getAppType(),esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(), fieIdKey);
                    if (null != avgLifeTime){
                        vo.setIndustryAvg(DoubleToBigDecimalUtil.formatToBigDecimal(avgLifeTime.doubleValue(), 2));
                    }

                    Double value = null;
                    if (CompanyIndexTypeEnum.NUMBER_ASSETS_LIFETIME.getValue().equals(indexType)){
                        //V1.3.2如果企业指数为空，直接返回null
                        if(null == companyInfo.getNumberAssetsLifetime()) {
                            return;
                        }
                        value = Double.valueOf(esAppLifeIndex.getNumberAssetsLifetime());
                    }
                    if (CompanyIndexTypeEnum.NUMBER_ASSETS_UPDATE_INTERVAL.getValue().equals(indexType)){
                        //V1.3.2如果企业指数为空，直接返回null
                        if(null == companyInfo.getNumberAssetsUpdateInterval()) {
                            return;
                        }
                        value = esAppLifeIndex.getNumberAssetsUpdateInterval();
                    }
                    if (CompanyIndexTypeEnum.NUMBER_ASSETS_IMPLANT_SDK_API.getValue().equals(indexType)){
                        //V1.3.2如果企业指数为空，直接返回null  当数字资产生态依赖度为0个时，行业排名直接优于100%企业
                        if(null == companyInfo.getNumberAssetsImplantSdkApi()) {
                            return;
                        }
                        if (0 == companyInfo.getNumberAssetsImplantSdkApi()){
                            vo.setRanking(100);
                            vo.setRankValue(100.0);
                            vo.setIndustryRank(String.format("优于%s同行", 100 + "%"));
                            vo.setRankLevel(RankLevelEnum.evaluatePerformance(100.0));
                            return;
                        }
                        value = Double.valueOf(esAppLifeIndex.getNumberAssetsImplantSdkApi());
                    }

                    //V1.6.4 如果指数为0，排名直接赋值0
                    if (value != null && Math.abs(value) < 1e-6){
                        vo.setRanking(0);
                        vo.setRankValue(0.0);
                        vo.setIndustryRank(String.format("优于%s同行", 0 + "%"));
                        //排名情况
                        vo.setRankLevel(RankLevelEnum.evaluatePerformance(0.0));
                    }

                    Integer lifetimeRanking = appLifeIndexService.calculateRank(esAppLifeIndex.getAppType(),esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(), fieIdKey,
                            value,"first_publish_time",esAppLifeIndex.getFirstPublishTime());
                    vo.setRanking(lifetimeRanking);
                    double lifetimePercentage = calculatePercentage(lifetimeRanking, total);
                    vo.setRankValue(lifetimePercentage);
                    vo.setIndustryRank(String.format("优于%s同行", lifetimePercentage + "%"));
                    //排名情况
                    vo.setRankLevel(RankLevelEnum.evaluatePerformance(lifetimePercentage));
                }
            }
        }
    }

    private void getNumberAssetsUpdateIntervalAvg(EsAppLifeIndex esAppLifeIndex,CompanyEdviTableVo vo) throws IOException {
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
                .nested("nested_avg", "number_assets_update_frequency.every_month_update_frequency")
                .subAggregation(
                        AggregationBuilders.filter(
                                "month_filter",
                                QueryBuilders.termQuery("number_assets_update_frequency.every_month_update_frequency.month", lastMonth)
                        ).subAggregation(
                                AggregationBuilders.avg("avg_value")
                                        .field("number_assets_update_frequency.every_month_update_frequency.number_assets_every_month_update_frequency")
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
                vo.setIndustryAvg(DoubleToBigDecimalUtil.formatToBigDecimal(value, 2));
            }
        }

    }

    private void getNumberAssetsUpdateIntervalRank(EsAppLifeIndex esAppLifeIndex,CompanyEdviTableVo vo) throws IOException {
        if (vo.getCompanyIndexValue() == null){
            vo.setRanking(null);
            return;
        }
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
                        "number_assets_update_frequency.every_month_update_frequency",
                        QueryBuilders.boolQuery()
                                .must(QueryBuilders.termQuery("number_assets_update_frequency.every_month_update_frequency.month", lastMonth))
                                .must(QueryBuilders.rangeQuery("number_assets_update_frequency.every_month_update_frequency.number_assets_every_month_update_frequency").gt(vo.getCompanyIndexValue())),
                        ScoreMode.None
                )
        );
        CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        countRequest.query(boolQuery);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        long higherCount = countResponse.getCount();
        long rank = higherCount + 1;
        vo.setRanking((int) rank);
        double lifetimePercentage = calculatePercentage((int) rank,(int) count);
        vo.setRankValue(lifetimePercentage);
        vo.setIndustryRank(String.format("优于%s同行", lifetimePercentage + "%"));
        //排名情况
        vo.setRankLevel(RankLevelEnum.evaluatePerformance(lifetimePercentage));
    }
}
