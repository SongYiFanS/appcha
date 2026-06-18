package cn.ijiami.appcha.service.impl;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import cn.ijiami.appcha.entity.statistics.CompanyIndexRepresentativeApp;
import cn.ijiami.appcha.service.edvi.IEdviAiInterpretationService;
import cn.ijiami.auth.user.UserContextHolder;
import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.common.vo.CompanyRepresentAppVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviTableVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.user.openfeign.IUserVipService;
import org.apache.commons.collections4.CollectionUtils;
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
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.constant.StrConstant;
import cn.ijiami.appcha.entity.EsPackageInfo;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.IEntDigRiskService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.company.detail.DigitalAssetDTO;
import cn.ijiami.common.enums.YesNoEnum;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.enums.company.detail.RankLevelEnum;
import cn.ijiami.common.vo.CompanyMetricsVo;
import cn.ijiami.common.vo.EntDigRiskRadarChartVo;
import cn.ijiami.common.vo.company.detail.DigitalAssetVo;
import cn.ijiami.common.vo.company.detail.UnifiedMetricResponseVo;
import cn.ijiami.framework.common.pager.CommonPageInfo;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageList;
import io.searchbox.core.SearchResult;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liwei
 * @since 2025/02/25
 * @version 1.0
 * <p>
 *     EntDigRiskServiceImpl
 * </p>
 */
@Service
@Slf4j
public class EntDigRiskServiceImpl extends EsBaseServiceImpl<EsCompanyLifeIndex> implements  IEntDigRiskService{

    private static final Logger logger = LoggerFactory.getLogger(EntDigRiskServiceImpl.class);

    @Autowired
    private IElasticSearchDao elasticSearchDao;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private IAppLifeIndexService appLifeIndexService;
    @Autowired
    private IEdviAiInterpretationService iEdviAiInterpretationService;
    @Autowired
    IUserVipService iUserVipService;

    @Override
    public EntDigRiskRadarChartVo calculateRadarValues(String id) {
        return calculateRadarValues(id);
    }


    /**
     *  计算企业指标
     * @param id
     * @return
     */
    @Override
    public Map<String, Object> calculateCompanyMetrics(String id) throws ServiceException, ParseException {
        // 创建一个存储最终响应的 Map
        Map<String, Object> response = new HashMap<>();

        // 创建一个存储指标响应的列表
        List<UnifiedMetricResponseVo> metricList = new ArrayList<>();

        // 第一步：查询出企业指数
        EsCompanyLifeIndex esCompanyLifeIndex = queryCompanyIndex(id);
        if (null == esCompanyLifeIndex) {
            log.warn("Company not found for ID:{}", id);
            Map<String, String> radarChartMetrics=new HashMap<>();
            response.put("list", metricList);
            response.put("radarChartMetrics", radarChartMetrics);
            //数据更新时间
            response.put("modifyTime",null);
            // 返回最终响应
            return response;
            //throw new ServiceException("Company not found for ID: " + id);
        }

        // 创建一个临时的 CompanyMetricsVo 对象来存储提取的值
        CompanyMetricsVo tempResult = new CompanyMetricsVo();

        // 第二步：从搜索结果中提取企业指数
        extractCompanyIndices(tempResult, esCompanyLifeIndex);

        // 创建并填充 UnifiedMetricResponse 对象
        UnifiedMetricResponseVo safetyRiskMetric = new UnifiedMetricResponseVo();
        safetyRiskMetric.setName("安全风险评分（100）");
        safetyRiskMetric.setUnit("个");
        safetyRiskMetric.setId("1");
        safetyRiskMetric.setAttr1(tempResult.getSafetyRiskIndex());
        //安全检测评分平均值
        queryIndustryAveragesSafeRisk(safetyRiskMetric, esCompanyLifeIndex);
        // 计算安全风险指数的行业排名百分比   安全风险为100分时，行业排名直接为优于100%企业
        if (null != esCompanyLifeIndex.getSafeRiskCount() && 100 == esCompanyLifeIndex.getSafeRiskCount()){
            safetyRiskMetric.setAttr3(100.0);
        }else if(null != esCompanyLifeIndex.getSafeRiskCount() && 0 == esCompanyLifeIndex.getSafeRiskCount()){
            //V1.6.4 如果指数为0，排名直接赋值0
            safetyRiskMetric.setAttr3(0.0);
        }else {
            safetyRiskMetric.setAttr3(calculateRankingPercentageSafeRisk(esCompanyLifeIndex, esCompanyLifeIndex.getSafeRiskCount()));
        }
        safetyRiskMetric.setAttr4(determineRankLevel(safetyRiskMetric.getAttr3()));

        tempResult.setSafetyRiskIndustryRank(safetyRiskMetric.getAttr3());
        metricList.add(safetyRiskMetric);

        // 添加负面评价比例指标
        UnifiedMetricResponseVo negativeReviewRatioMetric = new UnifiedMetricResponseVo();
        negativeReviewRatioMetric.setName("负面评价占比");
        negativeReviewRatioMetric.setId("3");
        negativeReviewRatioMetric.setUnit("评分");
        negativeReviewRatioMetric.setAttr1(tempResult.getNegativeReviewRatioIndex());
        //负面评价平均值
        queryIndustryAveragesNegativeEvaluationRatio(negativeReviewRatioMetric, esCompanyLifeIndex);
        // 计算负面评价占比指数的行业排名百分比  负面评价占比为0%时，行业排名直接为优于100%企业
        if (null != esCompanyLifeIndex.getNegativeEvaluationRatio() && Math.abs(esCompanyLifeIndex.getNegativeEvaluationRatio()) < 1e-6){
            negativeReviewRatioMetric.setAttr3(100.0);
        }else {
            negativeReviewRatioMetric.setAttr3(calculateRankingPercentageNegativeReviewRatio(esCompanyLifeIndex));
        }
        negativeReviewRatioMetric.setAttr4(determineRankLevel(safetyRiskMetric.getAttr3()));

        tempResult.setNegativeReviewRatioIndustryRank(negativeReviewRatioMetric.getAttr3());
        metricList.add(negativeReviewRatioMetric);


        UnifiedMetricResponseVo complianceRiskMetric = new UnifiedMetricResponseVo();
        complianceRiskMetric.setName("合规评分（100）");
        complianceRiskMetric.setId("2");
        complianceRiskMetric.setUnit("评分");
        complianceRiskMetric.setAttr1(tempResult.getComplianceRiskIndex());
        metricList.add(complianceRiskMetric);

        // 添加数字可信度指标
        UnifiedMetricResponseVo digitalCredibilityMetric = new UnifiedMetricResponseVo();
        digitalCredibilityMetric.setName("可信度评分（100）");
        digitalCredibilityMetric.setId("4");
        digitalCredibilityMetric.setAttr1(tempResult.getDigitalCredibilityIndex());

        if(Objects.nonNull(esCompanyLifeIndex.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId())){
            // 第三步：查询行业均值
            queryIndustryAverages(tempResult, esCompanyLifeIndex);

            // 第四步：计算各个指数的行业排名并设置排名情况
            calculateIndustryRankings(tempResult, esCompanyLifeIndex);

            /*safetyRiskMetric.setAttr2(tempResult.getSafetyRiskIndustryAvg());
            safetyRiskMetric.setAttr3(tempResult.getSafetyRiskIndustryRank());
            safetyRiskMetric.setAttr4(tempResult.getSafetyRiskRankStatus());*/

            complianceRiskMetric.setAttr2(tempResult.getComplianceRiskIndustryAvg());
            complianceRiskMetric.setAttr3(tempResult.getComplianceRiskIndustryRank());
            complianceRiskMetric.setAttr4(tempResult.getComplianceRiskRankStatus());

            /*negativeReviewRatioMetric.setAttr2(tempResult.getNegativeReviewRatioIndustryAvg());
            negativeReviewRatioMetric.setAttr3(tempResult.getNegativeReviewRatioIndustryRank());
            negativeReviewRatioMetric.setAttr4(tempResult.getNegativeReviewRatioRankStatus());*/

            digitalCredibilityMetric.setAttr2(tempResult.getDigitalCredibilityIndustryAvg());
            digitalCredibilityMetric.setAttr3(tempResult.getDigitalCredibilityIndustryRank());
            digitalCredibilityMetric.setAttr4(tempResult.getDigitalCredibilityRankStatus());
        }


        // 第五步：计算雷达图各分值并获取雷达图指标
        Map<String, String> radarChartMetrics = calculateRadarChartValues(tempResult, esCompanyLifeIndex);

        metricList.add(digitalCredibilityMetric);

        // 将指标列表和雷达图指标添加到响应中
        response.put("list", metricList);
        response.put("radarChartMetrics", radarChartMetrics);
        //数据更新时间
        response.put("modifyTime", tempResult.getUpdateTime());
        response.put("aiInterpretation", getaIInterpretation(metricList,id));
        // 返回最终响应
        return response;
    }

    private String getaIInterpretation(List<UnifiedMetricResponseVo> metricList, String companyInfoId) {
        Long userId= UserContextHolder.getUserId();
        try {
            BaseResponse<Boolean> booleanBaseResponse= iUserVipService.checkUserVip(userId);
            if (Objects.isNull(booleanBaseResponse.getData())){
                booleanBaseResponse.setData(false);
            }

            List<CompanyRepresentAppVo> companyRepresentAppVoList = iEdviAiInterpretationService.getAiInterpretation(companyInfoId, CompanyIndexTypeEnum.getSafeRiskIndexValues());
            //获取安全风险评分
            String appName = "--";
            String companyIndex = "--";
            String average = "--";
            //企业安全风险字符串
            String companySafeRiskScore = "当前企业安全风险评分为%s分，表示该企业旗下代表性应用“%s”安全性评估得分为%s分，满分为100分；作为对比，行业内应用的平均水平为%s分。";
            UnifiedMetricResponseVo unifiedMetricResponseVo = metricList.stream().filter(metric -> metric.getId().equals("1")).findFirst().orElse(null);
            if (Objects.nonNull(unifiedMetricResponseVo)) {
                CompanyRepresentAppVo companyRepresentAppVo = companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp -> companyRepresentAppVoTemp.getIndexType().equals(CompanyIndexTypeEnum.SAFE_RISK_COUNT.getValue())).findFirst().orElse(null);
                //获取代表性应用
                if (Objects.nonNull(companyRepresentAppVo)) {
                    appName = companyRepresentAppVo.getAppName();
                }
                if(Objects.nonNull(unifiedMetricResponseVo.getAttr2())){
                    average = unifiedMetricResponseVo.getAttr2().toString();
                }
                companyIndex = unifiedMetricResponseVo.getAttr1().toString();
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            companySafeRiskScore = String.format(companySafeRiskScore, companyIndex, appName, companyIndex, average);
            companyIndex = "--";
            average = "--";
            //设置合规
            String companyComplianceScore = "数字合规评分为%s分，表示该企业旗下所有应用合规性评估分的平均值为%s分，满分为100分；作为对比，行业内企业的平均水平为%s分。";
            UnifiedMetricResponseVo complianceUnifiedMetricResponseVo = metricList.stream().filter(metric -> metric.getId().equals("2")).findFirst().orElse(null);
            if (Objects.nonNull(complianceUnifiedMetricResponseVo)) {
                if (Objects.nonNull(complianceUnifiedMetricResponseVo.getAttr2())){
                    average = complianceUnifiedMetricResponseVo.getAttr2().toString();
                }
                if(Objects.nonNull(complianceUnifiedMetricResponseVo.getAttr1())){
                    companyIndex = complianceUnifiedMetricResponseVo.getAttr1().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            companyComplianceScore = String.format(companyComplianceScore, companyIndex, companyIndex, average);
            appName = "--";
            companyIndex = "--";
            average = "--";
            //设置负面评价占比
            String negativeEvaluation="负面评价占比为%s%%，表示该企业旗下代表性应用“%s”的负面评价在所有用户评价中占比%s%%；作为对比，行业内应用的平均水平为%s%%。";
            UnifiedMetricResponseVo negativeEvaluationUnifiedMetricResponseVo = metricList.stream().filter(metric -> metric.getId().equals("3")).findFirst().orElse(null);
            if (Objects.nonNull(negativeEvaluationUnifiedMetricResponseVo)) {
                CompanyRepresentAppVo companyRepresentAppVo = companyRepresentAppVoList.stream().filter(companyRepresentAppVoTemp -> companyRepresentAppVoTemp.getIndexType().equals(CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO.getValue())).findFirst().orElse(null);
                //获取代表性应用
                if (Objects.nonNull(companyRepresentAppVo)) {
                    appName = companyRepresentAppVo.getAppName();
                }
                if (Objects.nonNull(negativeEvaluationUnifiedMetricResponseVo.getAttr2())){
                    average = negativeEvaluationUnifiedMetricResponseVo.getAttr2().toString();
                }
                if(Objects.nonNull(negativeEvaluationUnifiedMetricResponseVo.getAttr1())){
                    companyIndex = negativeEvaluationUnifiedMetricResponseVo.getAttr1().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            negativeEvaluation = String.format(negativeEvaluation, companyIndex, appName, companyIndex, average);
            companyIndex = "--";
            average = "--";
            //设置数字可信度
            String companyDigitalCredibilityScore = "数字可信度评分为%s分，表示该企业旗下所有应用可信度评估分的平均值为%s分，满分为100分；作为对比，行业内企业的平均水平为%s分。";
            UnifiedMetricResponseVo companyDigitalCredibilityScoreVO = metricList.stream().filter(metric -> metric.getId().equals("4")).findFirst().orElse(null);
            if (Objects.nonNull(companyDigitalCredibilityScoreVO)) {
                if(Objects.nonNull(companyDigitalCredibilityScoreVO.getAttr2())){
                    average = companyDigitalCredibilityScoreVO.getAttr2().toString();
                }
                if(Objects.nonNull(companyDigitalCredibilityScoreVO.getAttr1())){
                    companyIndex = companyDigitalCredibilityScoreVO.getAttr1().toString();
                }
            }
            if (!booleanBaseResponse.getData()) {
                average = "{{##}}";
            }
            companyDigitalCredibilityScore = String.format(companyComplianceScore, companyIndex, companyIndex, average);
            return companySafeRiskScore+companyComplianceScore+companyDigitalCredibilityScore+companySafeRiskScore+negativeEvaluation;
        }catch (Exception e){
            log.error("获取企业风险信息失败",e);
            return null;
        }
    }


    private String getAiInterpretation(List<CompanyRepresentAppVo> companyRepresentAppVos, List<CompanyEdviTableVo> edviTableVoList) {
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
                companyIndex=companyEdviTableVo.getCompanyIndex();
                average=companyEdviTableVo.getIndustryAvg().toString();
            }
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
        companyRepresentAppVoNumberAssetsUpdateIntervalString=String.format(companyRepresentAppVoNumberAssetsUpdateIntervalString,companyIndex,appName,companyIndex,average);
        appName = "--";
        companyIndex = "--";
        companyIndex = "--";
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
        String companyRepresentAppVoNumberAssetsImplantSdkApiString = "数字资产生态依赖度为%s个，说明该企业旗下代表性应用“%s”总共接入了%s个第三方SDK。行业平均每个应用接入的SDK数量为%s个。";
        companyRepresentAppVoNumberAssetsImplantSdkApiString=String.format(companyRepresentAppVoNumberAssetsImplantSdkApiString,companyIndex,appName,companyIndex,average);
        appName = "--";
        companyIndex = "--";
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
        appName = "--";
        companyIndex = "--";
        companyIndex = "--";
        //从edviTableVoList 中获取NUMBER_ASSETS_LIFETIME 数据
        CompanyEdviTableVo companyEdviTableVo = edviTableVoList.stream().filter(companyEdviTableVo1 -> companyEdviTableVo1.getCompanyIndexType().equals("number_assets_survival_rate")).findFirst().orElse(null);
        if (Objects.nonNull(companyEdviTableVo)) {
            companyIndex = companyEdviTableVo.getCompanyIndex();
            average = companyEdviTableVo.getIndustryAvg().toString();
        }
        aiInterpretation = String.format(aiInterpretation, companyIndex, companyIndex, average);
        return companyRepresentAppVoNumberAssetsLifetimeString+companyRepresentAppVoNumberAssetsUpdateIntervalString+companyRepresentAppVoNumberAssetsImplantSdkApiString+companyRepresentAppVoNumbeAssetsHalfYearUpdateFrequencyString+aiInterpretation;
    }


    /**
     * 根据文件MD5关联APK查询版本和发布时间
     */
    private EsPackageInfo selectPackageInfoAppVersionPublishTime(String packageMd5) {
        if(StringUtils.isBlank(packageMd5)) {
            return null;
        }
        BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("package_md5.keyword", packageMd5));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"app_version", "publish_time"}, null)).build();

        SearchHits<EsPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsPackageInfo.class);
        if (searchHits.hasSearchHits()) {
            return searchHits.getSearchHit(0).getContent();
        }
        return null;
    }


    /**
     * 获取总条数
     * @param searchResult
     * @return
     */
    private int getTotalHits(SearchResult searchResult) {
        JsonObject jsonObject = searchResult.getJsonObject();
        if (jsonObject.has("hits") && jsonObject.get("hits").isJsonObject()) {
            JsonObject hitsObject = jsonObject.getAsJsonObject("hits");
            if (hitsObject.has("hits") && hitsObject.get("hits").isJsonArray()) {
                JsonArray hitsArray = hitsObject.getAsJsonArray("hits");
                return hitsArray.size();
            }
        }
        throw new UnsupportedOperationException("Hits array is not present or not a JSON array");
    }


    /**
     * 获取合规风险列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的合规风险列表
     * @throws ServiceException 如果在获取合规风险列表时发生错误
     */
    @Override
    public Map<String, Object> getComplianceRiskList(DigitalAssetDTO digitalAssetDTO) throws Exception{
        //获取自身待清晰app集合数据
        PageList<EsAppLifeIndex> selfAppPageList = appLifeIndexService.getSelfAppPageList(digitalAssetDTO);

        // 将查询结果映射到 DigitalAssetVo
        List<DigitalAssetVo> digitalAssetVoList = new ArrayList<>();

        String latestModifyTime = null;
        
        List<EsAppLifeIndex> dataList = selfAppPageList.getList();
        
        if(!CollectionUtils.isEmpty(dataList)) {
            for (EsAppLifeIndex esAppLifeIndex : dataList) {

                DigitalAssetVo digitalAssetVo = new DigitalAssetVo();
                digitalAssetVo.setAppId(esAppLifeIndex.getId());
                digitalAssetVo.setName(esAppLifeIndex.getName());
                AppTypeEnum appTypeEnum = AppTypeEnum.getItem(Integer.parseInt(esAppLifeIndex.getAppType()));
                digitalAssetVo.setAssetType(appTypeEnum);
                digitalAssetVo.setVersion(esAppLifeIndex.getAppVersion());
                digitalAssetVo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
                if(esAppLifeIndex.getEconomyIndustryInfo() != null) {
                    digitalAssetVo.setIndustry(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                }

                if (latestModifyTime == null || esAppLifeIndex.getModifyTime().compareTo(latestModifyTime) > 0) {
                    latestModifyTime = esAppLifeIndex.getModifyTime();
                }
                
                EsPackageInfo selectPackageInfoAppVersionPublishTime = selectPackageInfoAppVersionPublishTime(esAppLifeIndex.getPrivacyDetectPackageMd5());
                
                if(null != selectPackageInfoAppVersionPublishTime) {
                    digitalAssetVo.setVersion(selectPackageInfoAppVersionPublishTime.getAppVersion());
                    digitalAssetVo.setUpdateTime(DateUtils.dateFormatConvert(selectPackageInfoAppVersionPublishTime.getPublishTime()));
                    YesNoEnum fromValue;
                    if (null != esAppLifeIndex.getSecurityComplianceRisks()){
                        fromValue = YesNoEnum.fromValue(esAppLifeIndex.getSecurityComplianceRisks());
                        if(null != fromValue) {
                            digitalAssetVo.setSecurityComplianceRisks(fromValue.getDescription());
                        }
                    }
                    fromValue = YesNoEnum.fromValue(esAppLifeIndex.getIsIllegalCollection());
                    if(null != fromValue) {
                        digitalAssetVo.setIllegalCollection(fromValue.getDescription());
                    }
                }
                //监管通报默认为安全
                digitalAssetVo.setRegulatoryBulletin(StrConstant.STR_NOT_EXIST_BULLETIN);
                if(null != esAppLifeIndex.getIsBulletin() && YesNoEnum.YES.getValue() == esAppLifeIndex.getIsBulletin()) {
                    digitalAssetVo.setRegulatoryBulletin(StrConstant.STR_EXIST_BULLETIN);
                }
                digitalAssetVoList.add(digitalAssetVo);
            }
        }

        // 将结果封装到 CommonPageInfo
        CommonPageInfo<DigitalAssetVo> pageInfo = new CommonPageInfo<>();
        pageInfo.setList(digitalAssetVoList);
        pageInfo.setPageNum(digitalAssetDTO.getRows().intValue());
        pageInfo.setPageSize(digitalAssetDTO.getPage().intValue());
        pageInfo.setTotal(selfAppPageList.getTotal());

        // 创建一个包含分页信息和 modifyTime 的 Map
        Map<String, Object> result = new HashMap<>();
        result.put("pageInfo", pageInfo);
        result.put("modifyTime", null == latestModifyTime ? LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : latestModifyTime);

        return result;
    
    }

    /**
     * 获取数字可信度列表
     *
     * @param digitalAssetDTO 数字资产数据传输对象
     * @return 分页的数字可信度列表
     * @throws ServiceException 如果在获取数字可信度列表时发生错误
     */
    @Override
    public Map<String, Object> getDigitalCredibilityList(DigitalAssetDTO digitalAssetDTO) throws Exception {

        //获取自身待清晰app集合数据
        PageList<EsAppLifeIndex> selfAppPageList = appLifeIndexService.getSelfAppPageList(digitalAssetDTO);

        // 将查询结果映射到 DigitalAssetVo
        List<DigitalAssetVo> digitalAssetVoList = new ArrayList<>();

        String latestModifyTime = null;
        
        List<EsAppLifeIndex> dataList = selfAppPageList.getList();
        
        if(!CollectionUtils.isEmpty(dataList)) {
            for (EsAppLifeIndex esAppLifeIndex : dataList) {

                DigitalAssetVo digitalAssetVo = new DigitalAssetVo();
                digitalAssetVo.setAppId(esAppLifeIndex.getId());
                digitalAssetVo.setName(esAppLifeIndex.getName());
                AppTypeEnum appTypeEnum = AppTypeEnum.getItem(Integer.parseInt(esAppLifeIndex.getAppType()));
                digitalAssetVo.setAssetType(appTypeEnum);
                digitalAssetVo.setVersion(esAppLifeIndex.getAppVersion());
                digitalAssetVo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
                if(esAppLifeIndex.getEconomyIndustryInfo() != null){
                    digitalAssetVo.setIndustry(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
                }

                if (latestModifyTime == null || esAppLifeIndex.getModifyTime().compareTo(latestModifyTime) > 0) {
                    latestModifyTime = esAppLifeIndex.getModifyTime();
                }
                
                EsPackageInfo selectPackageInfoAppVersionPublishTime = selectPackageInfoAppVersionPublishTime(esAppLifeIndex.getSafeDetectPackageMd5());
                
                if(null != selectPackageInfoAppVersionPublishTime) {
                    digitalAssetVo.setVersion(selectPackageInfoAppVersionPublishTime.getAppVersion());
                    digitalAssetVo.setUpdateTime(DateUtils.dateFormatConvert(selectPackageInfoAppVersionPublishTime.getPublishTime()));
                }
                digitalAssetVo.setCounterfeit(StrConstant.STR_NOT_FOUND);
                if(null != esAppLifeIndex.getIsCounterfeit() && YesNoEnum.YES.getValue() == esAppLifeIndex.getIsCounterfeit()) {
                    digitalAssetVo.setCounterfeit(StrConstant.STR_EXIST_COUNTERFEIT);
                }
                digitalAssetVo.setPiracy(StrConstant.STR_NOT_FOUND);
                if(null != esAppLifeIndex.getIsPiracy() && YesNoEnum.YES.getValue() == esAppLifeIndex.getIsPiracy()) {
                    digitalAssetVo.setPiracy(StrConstant.STR_EXIST_PIRACY);
                }
                digitalAssetVo.setSignUsurp(StrConstant.STR_NOT_FOUND);
                if(null != esAppLifeIndex.getIsSignUsurp() && YesNoEnum.YES.getValue() == esAppLifeIndex.getIsSignUsurp()) {
                    digitalAssetVo.setSignUsurp(StrConstant.STR_EXIST_SIGNUSURP);
                }
                digitalAssetVoList.add(digitalAssetVo);
            }
        }

        // 将结果封装到 CommonPageInfo
        CommonPageInfo<DigitalAssetVo> pageInfo = new CommonPageInfo<>();
        pageInfo.setList(digitalAssetVoList);
        pageInfo.setPageNum(digitalAssetDTO.getRows().intValue());
        pageInfo.setPageSize(digitalAssetDTO.getPage().intValue());
        pageInfo.setTotal(selfAppPageList.getTotal());

        // 创建一个包含分页信息和 modifyTime 的 Map
        Map<String, Object> result = new HashMap<>();
        result.put("pageInfo", pageInfo);
        result.put("modifyTime", null == latestModifyTime ? LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : latestModifyTime);

        return result;
    }

    // 计算雷达图各分值
    private Map<String, String> calculateRadarChartValues(CompanyMetricsVo result, EsCompanyLifeIndex esCompanyLifeIndex) throws ServiceException {

        Map<String, String> radarChartMetrics = new HashMap<>();
        radarChartMetrics.put("safetyRiskScore", null);
        radarChartMetrics.put("complianceRiskScore", null);
        radarChartMetrics.put("negativeReviewScore", null);
        radarChartMetrics.put("trustworthinessScore", null);
        radarChartMetrics.put("totalScore", null);

        EntDigRiskRadarChartVo radarChartVo = new EntDigRiskRadarChartVo();
        //计算4个指数的分值，由于分值的计算公式与列表中当前app超越了同行也得百分比计算公式相同，这里直接拿来用即可
        List<Integer> tempList = new ArrayList<>();
        if(null != result.getSafetyRiskIndustryRank()) {
            radarChartVo.setSafetyRiskScore(result.getSafetyRiskIndustryRank().intValue());
            radarChartMetrics.put("safetyRiskScore", String.valueOf(radarChartVo.getSafetyRiskScore()));
            tempList.add(radarChartVo.getSafetyRiskScore());
        }
        if(null != result.getComplianceRiskIndustryRank()) {
            radarChartVo.setComplianceRiskScore(result.getComplianceRiskIndustryRank().intValue());
            radarChartMetrics.put("complianceRiskScore", String.valueOf(radarChartVo.getComplianceRiskScore()));
            tempList.add(radarChartVo.getComplianceRiskScore());
        }
        if(null != result.getNegativeReviewRatioIndustryRank()) {
            radarChartVo.setNegativeReviewScore(result.getNegativeReviewRatioIndustryRank().intValue());
            radarChartMetrics.put("negativeReviewScore", String.valueOf(radarChartVo.getNegativeReviewScore()));
            tempList.add(radarChartVo.getNegativeReviewScore());
        }
        if(null != result.getDigitalCredibilityIndustryRank()) {
            radarChartVo.setTrustworthinessScore(result.getDigitalCredibilityIndustryRank().intValue());
            radarChartMetrics.put("trustworthinessScore", String.valueOf(radarChartVo.getTrustworthinessScore()));
            tempList.add(radarChartVo.getTrustworthinessScore());
        }
        result.setEntDigRiskRadarChartVo(radarChartVo);
        //计算总分时，排除null值
        if(tempList.size() > 0) {
            int totalScore = (int) tempList.stream().mapToDouble(Integer::intValue).average().getAsDouble();
            radarChartVo.setTotalScore(totalScore);
            radarChartMetrics.put("totalScore", String.valueOf(totalScore));
        }
//        BigDecimal div = NumberUtil.div(NumberUtil.add(result.getSafetyRiskIndustryRank(), result.getComplianceRiskIndustryRank(), result.getNegativeReviewRatioIndustryRank(), result.getDigitalCredibilityIndustryRank())
//        		, 4, 2);
//        radarChartMetrics.put("description", "优于" + div.floatValue() + "%的同行");
        return radarChartMetrics;
    }

    // 查询企业指数详情
    private EsCompanyLifeIndex queryCompanyIndex(String id) {
        BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("id.keyword", id));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool).build();

        SearchHits<EsCompanyLifeIndex> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        if (searchHits.hasSearchHits()) {
            return searchHits.getSearchHit(0).getContent();
        }
        return null;
    }

    // 提取企业指数
    private void extractCompanyIndices(CompanyMetricsVo result, EsCompanyLifeIndex esCompanyLifeIndex) throws ParseException {
        if(null != esCompanyLifeIndex.getSafeRiskCount()) {
            result.setSafetyRiskIndex(Double.valueOf(esCompanyLifeIndex.getSafeRiskCount()));
        }
        if(null != esCompanyLifeIndex.getPrivacyRiskScore()) {
            result.setComplianceRiskIndex(Double.valueOf(esCompanyLifeIndex.getPrivacyRiskScore()));
        }
        if(null != esCompanyLifeIndex.getNegativeEvaluationRatio()) {
            result.setNegativeReviewRatioIndex(esCompanyLifeIndex.getNegativeEvaluationRatio());
        }
        if(null != esCompanyLifeIndex.getCredibilityScore()) {
            result.setDigitalCredibilityIndex(Double.valueOf(esCompanyLifeIndex.getCredibilityScore()));
        }
        if(StringUtils.isBlank(esCompanyLifeIndex.getModifyTime())) {
            result.setUpdateTime(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        }else {
            result.setUpdateTime(esCompanyLifeIndex.getModifyTime());
        }
    }

    // 查询行业均值
    private void queryIndustryAverages(CompanyMetricsVo result, EsCompanyLifeIndex esCompanyLifeIndex) {
        try {
            BoolQueryBuilder industryQuery = QueryBuilders.boolQuery();
            industryQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID,esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId()));

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                    .query(industryQuery)
//            		.aggregation(AggregationBuilders.avg("avgSafeRiskCount").field("safe_risk_count"))
                    .aggregation(AggregationBuilders.avg("avgPrivacyRiskScore").field("privacy_risk_score"))
                    //.aggregation(AggregationBuilders.avg("avgNegativeEvaluationRatio").field("negative_evaluation_ratio"))
                    .aggregation(AggregationBuilders.avg("avgCredibilityScore").field("credibility_score"))
                    .size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_COMPANY_LIFE_INDEX).source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();

//            Avg avgSafeRiskCount = aggregations.get("avgSafeRiskCount");
//            if(null != avgSafeRiskCount) {
//            	result.setSafetyRiskIndustryAvg(
//            			DoubleToBigDecimalUtil.formatToBigDecimal(avgSafeRiskCount.getValue(), 2)
//            			);
//            }
            Avg avgPrivacyRiskScore = aggregations.get("avgPrivacyRiskScore");
            if(null != avgPrivacyRiskScore) {
                // 检查是否为无限值
                double value = avgPrivacyRiskScore.getValue();
                if (!Double.isInfinite(value) && !Double.isNaN(value)) {
                    result.setComplianceRiskIndustryAvg(
                            DoubleToBigDecimalUtil.formatToBigDecimal(avgPrivacyRiskScore.getValue(), 2)
                    );
                }
            }
            /*Avg avgNegativeEvaluationRatio = aggregations.get("avgNegativeEvaluationRatio");
            if(null != avgNegativeEvaluationRatio) {
            	// 检查是否为无限值
            	double value = avgNegativeEvaluationRatio.getValue();
                if (!Double.isInfinite(value) && !Double.isNaN(value)) {
                	result.setNegativeReviewRatioIndustryAvg(
                			NumberUtil.mul(DoubleToBigDecimalUtil.formatToBigDecimal(value, 4), 100)
                			);
                }
            }*/
            Avg avgCredibilityScore = aggregations.get("avgCredibilityScore");
            if(null != avgCredibilityScore) {
                // 检查是否为无限值
                double value = avgCredibilityScore.getValue();
                if (!Double.isInfinite(value) && !Double.isNaN(value)) {
                    result.setDigitalCredibilityIndustryAvg(DoubleToBigDecimalUtil.formatToBigDecimal(avgCredibilityScore.getValue(), 2));
                }
            }
        } catch (Exception e) {
            logger.error("企业风险指数图表获取均值异常：", e);
        }

    }
    

    private void queryIndustryAveragesSafeRisk(UnifiedMetricResponseVo result, EsCompanyLifeIndex esCompanyLifeIndex) {
        try {
            List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
            if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
                return;
            }
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.SAFE_RISK_COUNT.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null == companyIndexRepresentativeApp){
                return;
            }
            EsAppLifeIndex findById = appLifeIndexService.findById(companyIndexRepresentativeApp.getAppId());
            if(null == findById || null == findById.getEconomyIndustryInfo() || StrUtil.isBlank(findById.getEconomyIndustryInfo().getIndustrySecondId())) {
                return;
            }

            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, findById.getEconomyIndustryInfo().getIndustrySecondId()));

            //组装桶聚合
            AvgAggregationBuilder avg = AggregationBuilders.avg("avg").field("safe_risk.safe_risk_count");

            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                    .query(boolQueryBuilder)
                    .aggregation(avg)
                    .size(0);

            SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX).source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();

            Avg aggsAvg = aggregations.get("avg");
            if (null != aggsAvg) {
                result.setAttr2(
                        DoubleToBigDecimalUtil.formatToBigDecimal(aggsAvg.getValue(), 2)
                );
            }
        } catch (IOException e) {
            logger.error("企业风险指数图表获取均值异常：", e);
        }
    }

    private void queryIndustryAveragesNegativeEvaluationRatio(UnifiedMetricResponseVo result, EsCompanyLifeIndex esCompanyLifeIndex) {
        try {
            List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
            if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
                return;
            }
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null == companyIndexRepresentativeApp){
                return;
            }
            EsAppLifeIndex findById = appLifeIndexService.findById(companyIndexRepresentativeApp.getAppId());
            if(null == findById || null == findById.getEconomyIndustryInfo() || StrUtil.isBlank(findById.getEconomyIndustryInfo().getIndustrySecondId())) {
                return;
            }

            LocalDate today = LocalDate.now();
            LocalDate localDate = today.minusMonths(1);
            int lastMonth = localDate.getMonth().getValue();

            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
            sourceBuilder.size(0);
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                    .filter(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, findById.getEconomyIndustryInfo().getIndustrySecondId()))
                    .filter(QueryBuilders.termQuery("app_type.keyword", findById.getAppType()));
            sourceBuilder.query(boolQuery);
            NestedAggregationBuilder nestedAgg = AggregationBuilders
                    .nested("nested_avg", "app_brand_exposure")
                    .subAggregation(
                            AggregationBuilders.filter(
                                    "month_filter",
                                    QueryBuilders.termQuery("app_brand_exposure.month", lastMonth)
                            ).subAggregation(
                                    AggregationBuilders.avg("avg_value")
                                            .field("app_brand_exposure.eve_month_negative_evaluation_ratio")
                            ));
            sourceBuilder.aggregation(nestedAgg);
            SearchRequest request = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
            request.source(sourceBuilder);
            SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);
            Nested nested = response.getAggregations().get("nested_avg");
            Filter filter = nested.getAggregations().get("month_filter");
            Avg avg = filter.getAggregations().get("avg_value");
            if (null != avg) {
                double value = avg.getValue();
                if (!Double.isInfinite(value) && !Double.isNaN(value)) {
                    result.setAttr2(
                            DoubleToBigDecimalUtil.formatToBigDecimal(value, 2)
                    );
                }
            }
        } catch (IOException e) {
            logger.error("企业风险指数图表获取均值异常：", e);
        }
    }


        // 计算各个指数的行业排名
    private void calculateIndustryRankings(CompanyMetricsVo companyMetricsVo, EsCompanyLifeIndex esCompanyLifeIndex) throws ServiceException {
            // 获取行业企业总数
        long totalCompanies = getTotalCompaniesInIndustry(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());

        // 计算合规风险指数的行业排名百分比   数字合规评分为100分时，行业排名直接为优于100%企业
        if (null != esCompanyLifeIndex.getPrivacyRiskScore() && 100 == esCompanyLifeIndex.getPrivacyRiskScore()){
            companyMetricsVo.setComplianceRiskIndustryRank(100.0);
        }else if(null != esCompanyLifeIndex.getPrivacyRiskScore() && 0 == esCompanyLifeIndex.getPrivacyRiskScore()){
            //V1.6.4 如果指数为0，排名直接赋值0
            companyMetricsVo.setComplianceRiskIndustryRank(0.0);
        }else {
            companyMetricsVo.setComplianceRiskIndustryRank(calculateRankingPercentage("privacy_risk_score", companyMetricsVo.getComplianceRiskIndex(), totalCompanies, esCompanyLifeIndex));
        }

        // 计算数字可信度指数的行业排名百分比  数字可信度评分为100分时，行业排名直接为优于100%企业
        if (null != esCompanyLifeIndex.getCredibilityScore() && 100 == esCompanyLifeIndex.getCredibilityScore()){
            companyMetricsVo.setDigitalCredibilityIndustryRank(100.0);
        }else if(null != esCompanyLifeIndex.getCredibilityScore() && 0 == esCompanyLifeIndex.getCredibilityScore()){
            //V1.6.4 如果指数为0，排名直接赋值0
            companyMetricsVo.setDigitalCredibilityIndustryRank(0.0);
        }else {
            companyMetricsVo.setDigitalCredibilityIndustryRank(calculateRankingPercentage("credibility_score", companyMetricsVo.getDigitalCredibilityIndex(), totalCompanies, esCompanyLifeIndex));
        }

        // 设置排名情况
        setRankingStatus(companyMetricsVo);
    }

    private Double calculateRankingPercentageSafeRisk(EsCompanyLifeIndex esCompanyLifeIndex, Integer safeRiskCount) {
        List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
        if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
            return null;
        }
        CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.SAFE_RISK_COUNT.getValue().equals(e.getIndexType()))
                .findFirst().orElse(null);
        if (null == companyIndexRepresentativeApp){
            return null;
        }
            EsAppLifeIndex findById = appLifeIndexService.findById(companyIndexRepresentativeApp.getAppId());
            if(null == findById || null == findById.getEconomyIndustryInfo() || StrUtil.isBlank(findById.getEconomyIndustryInfo().getIndustrySecondId())) {
                return null;
            }

            // 计算单个指数的行业排名
        long rank = calculateRankingSafeRisk(findById, safeRiskCount);
        long totalCompanies = calculateRankingSafeRiskTotal(findById, safeRiskCount);
        // 计算行业排名百分比
            //排名第一直接返回超越了100%
            if(rank == 1) {
                return (double) 100;
            }else {
                return NumberUtil.mul(NumberUtil.sub(1, NumberUtil.div(rank - 1, totalCompanies, 6)), 100);
            }
    }

    private Double calculateRankingPercentageNegativeReviewRatio(EsCompanyLifeIndex esCompanyLifeIndex) {
        try {
            if (null == esCompanyLifeIndex.getNegativeEvaluationRatio()){
                return null;
            }
            //获取代表应用
            List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList = esCompanyLifeIndex.getCompanyIndexRepresentativeApp();
            if (null == companyIndexRepresentativeAppList || companyIndexRepresentativeAppList.size() == 0){
                return null;
            }
            CompanyIndexRepresentativeApp companyIndexRepresentativeApp =  companyIndexRepresentativeAppList.stream().filter(e -> CompanyIndexTypeEnum.NEGATIVE_EVALUATION_RATIO.getValue().equals(e.getIndexType()))
                    .findFirst().orElse(null);
            if (null == companyIndexRepresentativeApp){
                return null;
            }
            EsAppLifeIndex findById = appLifeIndexService.findById(companyIndexRepresentativeApp.getAppId());
            if(null == findById || null == findById.getEconomyIndustryInfo() || StrUtil.isBlank(findById.getEconomyIndustryInfo().getIndustrySecondId())) {
                return null;
            }
            LocalDate today = LocalDate.now();
            LocalDate localDate = today.minusMonths(1);
            int lastMonth = localDate.getMonth().getValue();

            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            boolQuery.must(QueryBuilders.termQuery("app_type", findById.getAppType()));
            boolQuery.must(QueryBuilders.termQuery("economy_industry_info.id", findById.getEconomyIndustryInfo().getIndustrySecondId()));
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
                                    .must(QueryBuilders.rangeQuery("app_brand_exposure.eve_month_negative_evaluation_ratio").gt(esCompanyLifeIndex.getNegativeEvaluationRatio())),
                            ScoreMode.None
                    )
            );
            CountRequest countRequest = new CountRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
            countRequest.query(boolQuery);
            CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
            long higherCount = countResponse.getCount();
            long rank = higherCount + 1;
            // 计算行业排名百分比
            //排名第一直接返回超越了100%
            if(rank == 1) {
                return (double) 100;
            }else {
                return NumberUtil.mul(NumberUtil.sub(1, NumberUtil.div(rank - 1, count, 6)), 100);
            }
        } catch (IOException e) {
            logger.error("企业风险指数图表获取均值异常：", e);
        }
        return null;
    }


        private long calculateRankingSafeRiskTotal(EsAppLifeIndex findById, Integer safeRiskCount) {
            //企业安全风险指数排名，在应用分类中从大到小排序，如果企业安全风险指数相同则按照应用下载量从大到小排序
            BoolQueryBuilder countQuery = QueryBuilders.boolQuery();
            //相同行业
            countQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID,findById.getEconomyIndustryInfo().getIndustrySecondId()));
            //指数字段为空的不参与排名
            countQuery.must(QueryBuilders.existsQuery("safe_risk.safe_risk_count"));

            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(countQuery).build();
            return elasticsearchRestTemplate.count(searchQuery, EsAppLifeIndex.class);
        }


        private long calculateRankingSafeRisk(EsAppLifeIndex findById, Integer safeRiskCount) {
            //企业安全风险指数排名，在应用分类中从大到小排序，如果企业安全风险指数相同则按照应用下载量从大到小排序
            BoolQueryBuilder countQuery = QueryBuilders.boolQuery();
            //相同行业
            countQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID,findById.getEconomyIndustryInfo().getIndustrySecondId()));

        countQuery.must(QueryBuilders.existsQuery("safe_risk.safe_risk_count"));
        BoolQueryBuilder worseQuery = QueryBuilders.boolQuery();
        worseQuery.should(QueryBuilders.rangeQuery("safe_risk.safe_risk_count").gt(safeRiskCount));

        //分数相同安装下载量排序
        BoolQueryBuilder sameRiskLowerDownload = QueryBuilders.boolQuery();
        sameRiskLowerDownload.must(QueryBuilders.termQuery("safe_risk.safe_risk_count", safeRiskCount));
        sameRiskLowerDownload.must(QueryBuilders.rangeQuery("download_count").gt(findById.getDownloadCount()));
        worseQuery.should(sameRiskLowerDownload);
        worseQuery.minimumShouldMatch(1);
        countQuery.must(worseQuery);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(countQuery).build();

            long count = elasticsearchRestTemplate.count(searchQuery, EsAppLifeIndex.class);
        if (count == 0){
            return 1L;
        }
            return count;
        }


        // 设置排名情况
    private void setRankingStatus(CompanyMetricsVo result) {
        result.setSafetyRiskRankStatus(determineRankLevel(result.getSafetyRiskIndustryRank()));
        result.setComplianceRiskRankStatus(determineRankLevel(result.getComplianceRiskIndustryRank()));
        result.setNegativeReviewRatioRankStatus(determineRankLevel(result.getNegativeReviewRatioIndustryRank()));
        result.setDigitalCredibilityRankStatus(determineRankLevel(result.getDigitalCredibilityIndustryRank()));
    }

    // 确定排名情况
    public String determineRankLevel(Double ranking) {
        if (ranking == null) {
            return null;
        }
        if (ranking >= 90.00) {
            return RankLevelEnum.EXCELLENT.getName();
        } else if (ranking >= 80.00) {
            return RankLevelEnum.GOOD.getName();
        } else if (ranking >= 60.00) {
            return RankLevelEnum.GENERAL.getName();
        } else {
            return RankLevelEnum.POOR.getName();
        }
    }

    // 计算单个指数的行业排名百分比
    private Double calculateRankingPercentage(String field, Double value, long totalCompanies, EsCompanyLifeIndex esCompanyLifeIndex) throws ServiceException {
            if(null == value) {
                return null;
            }
        // 计算单个指数的行业排名
        long rank = calculateRanking(field, value, esCompanyLifeIndex);
        // 计算行业排名百分比
            //排名第一直接返回超越了100%
            if(rank == 1) {
                return (double) 100;
            }else {
                return NumberUtil.mul(NumberUtil.sub(1, NumberUtil.div(rank - 1, totalCompanies, 6)), 100);
            }
    }

    // 计算单个指数的行业排名
    private long calculateRanking(String field, Double value, EsCompanyLifeIndex esCompanyLifeIndex) throws ServiceException {
            BoolQueryBuilder countQuery = QueryBuilders.boolQuery();
            //相同行业
            countQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID,esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId()));
            //排除自身
            countQuery.mustNot(QueryBuilders.termQuery("id.keyword",esCompanyLifeIndex.getId()));

            // 企业注册时间从小到大排序
            BoolQueryBuilder eQuery = QueryBuilders.boolQuery();
            eQuery.must(QueryBuilders.termQuery(field, value));
            if(StringUtils.isBlank(esCompanyLifeIndex.getRegisterTime())) {
                eQuery.must(QueryBuilders.existsQuery(EsAppInfoConstant.FIELD_REGISTER_TIME));
            }else {
                eQuery.must(QueryBuilders.rangeQuery(EsAppInfoConstant.FIELD_REGISTER_TIME).lt(esCompanyLifeIndex.getRegisterTime()));
            }
            //指数字段为空的不参与排名
            countQuery.must(QueryBuilders.existsQuery(field));
            if("safe_risk_count".equals(field) || "negative_evaluation_ratio".equals(field)) {
                // 安全风险从小到大排序,个数相同则按照企业注册时间从小到大排序
                // 负面评价占比从小到大排序,个数相同则按照企业注册时间从小到大排序
                BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
                shouldQuery.should(QueryBuilders.rangeQuery(field).lt(value));
                shouldQuery.should(eQuery);
                countQuery.must(shouldQuery);
            }else {
                // 合规风险从大到小排序,个数相同则按照企业注册时间从小到大排序
                // 可信度从大到小排序,个数相同则按照企业注册时间从小到大排序
                BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
                shouldQuery.should(QueryBuilders.rangeQuery(field).gt(value));
                shouldQuery.should(eQuery);
                countQuery.must(shouldQuery);
            }

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(countQuery).build();

            long count = elasticsearchRestTemplate.count(searchQuery, EsCompanyLifeIndex.class);
            // 排名从1开始
            return count + 1;
        }



    /**
     * 获取相同行业企业总数
     *
     * @return 行业企业总数
     */
    public long getTotalCompaniesInIndustry(String industrySecondId) throws ServiceException {

            BoolQueryBuilder industryQuery = QueryBuilders.boolQuery();
            //相同行业
            industryQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID,industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(industryQuery).build();

        return elasticsearchRestTemplate.count(searchQuery, EsCompanyLifeIndex.class);
    }


}
