package cn.ijiami.job.service.offline;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import cn.ijiami.common.dto.CompetitivenessDto;
import cn.ijiami.common.dto.TensionIndexDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.dto.influence.InfluenceDto;
import cn.ijiami.common.vo.TensionIndexsVo;
import cn.ijiami.common.vo.company.detail.chart.CompanyCompetitivenessVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarChartVo;
import cn.ijiami.common.vo.company.detail.edvi.CompanyEdviRadarSetVo;
import cn.ijiami.common.vo.influence.InfluenceInfoVo;
import cn.ijiami.framework.common.response.BaseResponse;
import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.entity.*;
import cn.ijiami.job.entity.doris.AppDownloadMonthDetail;
import cn.ijiami.job.entity.doris.AppMonthUserAddSpeed;
import cn.ijiami.job.entity.doris.CompanyMonthVariousIndicatorsScore;
import cn.ijiami.job.entity.es.*;
import cn.ijiami.job.entity.statistics.*;
import cn.ijiami.job.mapper.*;
import cn.ijiami.job.task.util.EsUtil;
import cn.ijiami.job.util.MonthUtil;
import cn.ijiami.job.writer.DorisJdbcWriter;
import cn.ijiami.server.openfeign.AppChaServerService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.*;
import org.springframework.data.elasticsearch.core.index.Settings;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.ijiami.job.constant.EsAppInfoConstant;
import cn.ijiami.job.writer.EsWriter;

import javax.annotation.PostConstruct;

@Service
public class CompanyOfflineService {
    private static final Logger logger = LoggerFactory.getLogger(CompanyOfflineService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private EsWriter esWriter;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    @Autowired
    private AppDownloadMonthDetailMapper appDownloadMonthDetailMapper;

    @Autowired
    private AppChaServerService appChaServerService;

    @Autowired
    private AppMonthUserAddSpeedMapper appMonthUserAddSpeedMapper;

    @Autowired
    private EsUtil esUtil;


    @PostConstruct
    public void createIndexWithSettings() {
        IndexOperations indexOps = elasticsearchRestTemplate.indexOps(EsAppLifeAiIndex.class);

        if (!indexOps.exists()) {

            Map<String, Object> indexSettings = new HashMap<>();
            indexSettings.put("index.number_of_shards", 2);
            // 创建索引设置
            Settings settings = new Settings(indexSettings);
            // 创建索引和映射
            indexOps.create(settings);
            indexOps.putMapping(indexOps.createMapping());
            logger.info("创建ai_report_index索引成功");
            return;
        }
        logger.info("ai_report_index索引已经存在");
    }


    /**
     * 算出企业分值
     */
    public void searchDigitalCompetitivenessByCompany(EsCompanyLifeIndex esCompanyLifeIndex) throws Exception {
        LocalDate localDate = LocalDate.now();
        int lastMonth = localDate.getMonth().getValue() > 1 ? localDate.getMonth().getValue() - 1 : 12;
        int year = localDate.getMonth().getValue() > 1 ? localDate.getYear() : localDate.getYear() - 1;
        logger.info("计算得分的企业为 {}", esCompanyLifeIndex.getName());

        BigDecimal totalScore = BigDecimal.ZERO;
        Integer count = 0;
        // 企业风险指数
        BigDecimal companyRiskIndex = getCompanyRiskIndex(esCompanyLifeIndex);
        if(Objects.nonNull(companyRiskIndex)){
            totalScore = totalScore.add(companyRiskIndex);  // 改进后的变量名和使用方式
            count++;
        }
        logger.info("企业风险指数：{}", companyRiskIndex);
        // 企业生命力指数
        BigDecimal companyLifeIndex = searchDigitalLifeIndexByCompany(esCompanyLifeIndex);
        if(Objects.nonNull(companyLifeIndex)){
            totalScore = totalScore.add(companyLifeIndex);
            count++;
        }
        logger.info("企业生命力指数：{}", companyLifeIndex);
        // 计算企业张力指数
        BigDecimal companyTensionIndex = searchDigitalTensionIndexByCompany(esCompanyLifeIndex);
        if(Objects.nonNull(companyTensionIndex)){
            totalScore = totalScore.add(companyTensionIndex);
            count++;
        }

        logger.info("计算企业张力指数：{}", companyTensionIndex);
        // 计算 企业数字竞争力图表
        BigDecimal companyChart = companyChart(esCompanyLifeIndex);
        if(Objects.nonNull(companyChart)){
            totalScore = totalScore.add(companyChart);
            count++;
        }
        logger.info("企业数字竞争力图表：{}", companyChart);
        // 企业影响力指数
        BigDecimal companyInfluenceIndex = searchAppNumberInfluenceByCompany(esCompanyLifeIndex);
        if(Objects.nonNull(companyInfluenceIndex)){
            totalScore = totalScore.add(companyInfluenceIndex);
            count++;
        }
        logger.info("企业影响力指数：{}", companyInfluenceIndex);
        // 把上面的指数加起来
        // companyIndex /5
        BigDecimal companyIndexAvg = count == 0 ? null : totalScore.divide(new BigDecimal(count), 4, RoundingMode.HALF_UP);
        logger.info("企业得分：{}", companyIndexAvg);

        CompanyMonthVariousIndicatorsScore companyMonthVariousIndicatorsScore = new CompanyMonthVariousIndicatorsScore();
        companyMonthVariousIndicatorsScore.setId(esCompanyLifeIndex.getId());
        if (StringUtils.isNotEmpty(esCompanyLifeIndex.getRegisterTime())) {
            companyMonthVariousIndicatorsScore.setRegisterTime(LocalDateTime.parse(esCompanyLifeIndex.getRegisterTime(), DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")));
        }
        companyMonthVariousIndicatorsScore.setIndustryId(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
        companyMonthVariousIndicatorsScore.setYear(year);
        companyMonthVariousIndicatorsScore.setMonth(lastMonth);
        if(Objects.nonNull(companyLifeIndex)){
            companyMonthVariousIndicatorsScore.setCompanyLifeScore(companyLifeIndex.doubleValue());
        }
        if(Objects.nonNull(companyRiskIndex)){
            companyMonthVariousIndicatorsScore.setCompanyRiskScore(companyRiskIndex.doubleValue());
        }
        if(Objects.nonNull(companyTensionIndex)){
            companyMonthVariousIndicatorsScore.setCompanyDigitalTensionScore(companyTensionIndex.doubleValue());
        }
        if(Objects.nonNull(companyChart)){
            companyMonthVariousIndicatorsScore.setCompanyCompetitivenessScore(companyChart.doubleValue());
        }
        if(Objects.nonNull(companyInfluenceIndex)){
            companyMonthVariousIndicatorsScore.setCompanyInfluenceScore(companyInfluenceIndex.doubleValue());
        }
        dorisJdbcWriter.batchInsert(Arrays.asList(companyMonthVariousIndicatorsScore));

        EsCompanyLifeIndex updateResult = new EsCompanyLifeIndex();
        updateResult.setId(esCompanyLifeIndex.getId());
        updateResult.setFinishCalculate("1");
        updateResult.setCompanyScoreValue(Objects.nonNull(companyIndexAvg) ? companyIndexAvg.doubleValue() : null);
        // 把一个企业的指数写入数据库
        esWriter.modify(updateResult, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
    }

    // EsAppLifeAiIndex 构建应用维度-ai需要的指数

    /**
     * EsAppLifeAiIndex 构建应用维度-ai需要的指数
     *
     * @param esCompanyLifeIndex
     * @throws Exception
     */
    public void buildEsAppLifeAiIndexByCompany(EsCompanyLifeIndex esCompanyLifeIndex) throws Exception {
        // 查询出企业下聚合维度的应用
        List<EsAppLifeIndex> esAppLifeIndexList = esUtil.findMergeAppInfoByCompanyId(esCompanyLifeIndex.getId());
        if (CollectionUtils.isEmpty(esAppLifeIndexList)) {
            logger.info("没有查询到企业下应用信息,企业id{}", esCompanyLifeIndex.getId());
            return;
        }
        List<EsAppLifeAiIndex> esAppLifeAiIndexList = new ArrayList<>();
        //循环应用指数索引赋值给AI索引
        for (EsAppLifeIndex esAppLifeIndex : esAppLifeIndexList) {
            EsAppLifeAiIndex esAppLifeAiIndex = new EsAppLifeAiIndex();
            //基础数据赋值
            esAppLifeAiIndex.setUserScale(esAppLifeIndex.getDownloadCount());
            esAppLifeAiIndex.setName(esAppLifeIndex.getName());
            esAppLifeAiIndex.setEconomyIndustryInfo(esAppLifeIndex.getEconomyIndustryInfo());
            esAppLifeAiIndex.setBussinessSubjectId(esAppLifeIndex.getBussinessSubjectId());
            esAppLifeAiIndex.setDevelopSubjectId(esAppLifeIndex.getDevelopSubjectId());
            esAppLifeAiIndex.setId(esAppLifeIndex.getId());
            esAppLifeAiIndex.setAppType(esAppLifeIndex.getAppType());
            // 获取app月平均增长率
            List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
            if (appEveMonthIndexInfoList != null && !appEveMonthIndexInfoList.isEmpty()) {
                //因为月份存在跨年 所以把集合倒序
                Collections.reverse(appEveMonthIndexInfoList);
                //取一条数据作为企业指数的值
                AppEveMonthIndexInfo appEveMonthIndexInfo = appEveMonthIndexInfoList.get(0);
                // 设置竞争力
                esAppLifeAiIndex.setCompetitiveness(appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime() != null
                        ? appEveMonthIndexInfo.getEveMonthNumberAssetsLifetime() : 0.0);
                //设置市场份额
                esAppLifeAiIndex.setMarketShare(appEveMonthIndexInfo.getEveMonthMarketShare() != null
                        ? appEveMonthIndexInfo.getEveMonthMarketShare() : 0.0);
                // 设置用户增长速度
                esAppLifeAiIndex.setUserGrowthSpeed(appEveMonthIndexInfo.getEveMonthUserAddSpeed() != null
                        ? appEveMonthIndexInfo.getEveMonthUserAddSpeed() : 0.0);
                // 设置品牌曝光
                esAppLifeAiIndex.setPopularity(appEveMonthIndexInfo.getEveMonthBrandExposure() != null
                        ? appEveMonthIndexInfo.getEveMonthBrandExposure() : 0);
                // 设置应用口碑
                esAppLifeAiIndex.setAppKouwei(appEveMonthIndexInfo.getEveMonthUserEvaluateScore() != null
                        ? appEveMonthIndexInfo.getEveMonthUserEvaluateScore() : 0.0);
            }else {
                esAppLifeAiIndex.setCompetitiveness(0.0);
                esAppLifeAiIndex.setMarketShare(0.0);
                esAppLifeAiIndex.setUserGrowthSpeed(0.0);
                esAppLifeAiIndex.setPopularity(0L);
                esAppLifeAiIndex.setAppKouwei(0.0);
            }
            esAppLifeAiIndexList.add(esAppLifeAiIndex);
        }
        esWriter.write(esAppLifeAiIndexList, EsAppInfoConstant.FILED_APP_AI_LIFE_INDEX);
    }


    /**
     * 获取企业运营状态
     *
     * @param numberAssetsUpdateFrequency
     * @return
     */
    private String buildOperatingStatus(NumberAssetsUpdateFrequency numberAssetsUpdateFrequency) {
        // 获取当前月份 往后减6个月
        List<Integer> last6Months = MonthUtil.getLast6Months();

        // 把numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList()的数据按照Month进行转map
        Map<Integer, EveryMonthUpdateFrequency> everyMonthUpdateFrequencyMap = numberAssetsUpdateFrequency.getEveryMonthUpdateFrequencyList().stream()
                .collect(Collectors.toMap(EveryMonthUpdateFrequency::getMonth, item -> item));

        for (Integer month : last6Months) {
            if (!everyMonthUpdateFrequencyMap.containsKey(month)) {
                return " 数据不足/无效";
            }
            if (Objects.isNull(everyMonthUpdateFrequencyMap.get(month).getNumberAssetsEveryMonthUpdateFrequency())) {
                return " 数据不足/无效";
            }
        }

        // 计算高频活跃
        for (int i = 0; i < last6Months.size(); i++) {
            if (!everyMonthUpdateFrequencyMap.containsKey(last6Months.get(i))) {
                break;
            }
            // 判断 everyMonthUpdateFrequencyMap.get(last6Months.get(i)).getNumberAssetsEveryMonthUpdateFrequency() 是否 <= 0,前者是一个double类型
            if (Double.compare(everyMonthUpdateFrequencyMap.get(last6Months.get(i)).getNumberAssetsEveryMonthUpdateFrequency(), 0.0) <= 0) {
                break;
            }
            return "高频活跃";
        }

        // 近期活跃
        Integer nowMonth = MonthUtil.getCurrentMonth();
        if (everyMonthUpdateFrequencyMap.containsKey(nowMonth)) {
            EveryMonthUpdateFrequency everyMonthUpdateFrequency = everyMonthUpdateFrequencyMap.get(nowMonth);
            if (Double.compare(everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0) {
                return "近期活跃";
            }
        }

        Integer last1Month = last6Months.get(0);
        Integer last2Month = last6Months.get(1);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency = everyMonthUpdateFrequencyMap.get(last1Month);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency1 = everyMonthUpdateFrequencyMap.get(last2Month);
        if (Double.compare(everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0 && Double.compare(everyMonthUpdateFrequency1.getNumberAssetsEveryMonthUpdateFrequency(), 0.0) > 0) {
            return "标准活跃";
        }

        Integer last3Month = last6Months.get(2);
        EveryMonthUpdateFrequency everyMonthUpdateFrequency2 = everyMonthUpdateFrequencyMap.get(last3Month);
        Double updateCount0 = everyMonthUpdateFrequency.getNumberAssetsEveryMonthUpdateFrequency();

        Double updateCount1 = everyMonthUpdateFrequency1.getNumberAssetsEveryMonthUpdateFrequency();

        Double updateCount2 = everyMonthUpdateFrequency2.getNumberAssetsEveryMonthUpdateFrequency();
        if (Double.compare(updateCount0 + updateCount1 + updateCount2, 2) > 0) {
            return "低频维护";
        }

        if ((Double.compare(updateCount0, 0.0) <= 0 && Double.compare(updateCount1, 0.0) <= 0) && Double.compare(updateCount2, 0.0) > 0) {
            return "可能停运";
        }

        if (Double.compare(updateCount0, 0.0) <= 0 && Double.compare(updateCount1, 0.0) <= 0 && Double.compare(updateCount2, 0.0) <= 0) {
            return "停运";
        }


        //
        return null;
    }

    /**
     * 获取企业风险指数
     */
    private BigDecimal getCompanyRiskIndex(EsCompanyLifeIndex esCompanyLifeIndex) {
        BaseResponse<Map<String, Object>> baseResponse = appChaServerService.calculateMetrics(esCompanyLifeIndex.getId());
        // 当状态不成功的时候,就直接停止
        if (baseResponse.getStatus() != 200) {
            return null;
        }
        // radarChartMetrics
        Map<String, Object> map = baseResponse.getData();
        Object radarChartMetrics = map.get("radarChartMetrics");
        // 把radarChartMetrics转成map
        JSONObject radarChartMetricsJson = JSON.parseObject(JSON.toJSONString(radarChartMetrics));
        return radarChartMetricsJson.getBigDecimal("totalScore");
    }

    /**
     * 企业数字生命指数
     */
    public BigDecimal searchDigitalLifeIndexByCompany(EsCompanyLifeIndex esCompanyLifeIndex) {
        CompanyDetailDto companyDetailDto = CompanyDetailDto.builder()
                .companyInfoId(esCompanyLifeIndex.getId())
                .build();
        BaseResponse<CompanyEdviRadarSetVo> baseResponse = appChaServerService.getEdviAccountInfo(companyDetailDto);
        if (baseResponse.getStatus() != 200) {
            return null;
        }
        CompanyEdviRadarSetVo companyEdviRadarSetVo = baseResponse.getData();
        CompanyEdviRadarChartVo radarChartVo = companyEdviRadarSetVo.getCompanyEdviRadarChartVo();
        return Objects.isNull(radarChartVo.getRadarScore()) ? null :BigDecimal.valueOf(radarChartVo.getRadarScore());
    }

    /**
     * 计算企业张力指数
     */
    public BigDecimal searchDigitalTensionIndexByCompany(EsCompanyLifeIndex esCompanyLifeIndex) {
        TensionIndexDto tensionIndexDto = TensionIndexDto.builder()
                .companyName(esCompanyLifeIndex.getName())
                .build();
        BaseResponse<TensionIndexsVo> baseResponse = appChaServerService.getTensionIndex(tensionIndexDto);
        if (baseResponse.getStatus() != 200) {
            return null;
        }
        return Objects.isNull(baseResponse.getData().getTensionIndexDivide()) ? null : baseResponse.getData().getTensionIndexDivide();
    }

    /**
     * 计算 企业数字竞争力图表
     */
    public BigDecimal companyChart(EsCompanyLifeIndex esCompanyLifeIndex) throws IOException {
        CompetitivenessDto competitivenessDto = CompetitivenessDto.builder()
                .companyId(esCompanyLifeIndex.getId())
                .build();
        BaseResponse<List<CompanyCompetitivenessVo>> baseResponse = appChaServerService.companyChart(competitivenessDto);
        if (baseResponse.getStatus() != 200) {
            return null;
        }
        List<CompanyCompetitivenessVo> data = baseResponse.getData();
        if (CollectionUtils.isEmpty(data)) {
            return null;
        }
        CompanyCompetitivenessVo companyCompetitivenessVo = data.stream().filter(competitivenessVo -> competitivenessVo.getIndexType().equals("4")).collect(Collectors.toList()).get(0);
        // 汇总data中的ranking(是Double类型) / data.size
        BigDecimal sum = Objects.isNull(companyCompetitivenessVo.getIndex()) ? null : BigDecimal.valueOf(companyCompetitivenessVo.getIndex());
        return sum;
    }

    /**
     * 企业影响力指数
     */
    public BigDecimal searchAppNumberInfluenceByCompany(EsCompanyLifeIndex esCompanyLifeIndex) {
        InfluenceDto influenceDto = InfluenceDto.builder()
                .companyId(esCompanyLifeIndex.getId())
                .companyName(esCompanyLifeIndex.getName())
                .build();
        BaseResponse<InfluenceInfoVo> baseResponse = appChaServerService.getEnterpriseIndex(influenceDto);
        if (baseResponse.getStatus() != 200) {
            return null;
        }
        InfluenceInfoVo data = baseResponse.getData();
        return data.getInfluenceIndexDivide();
    }

}
