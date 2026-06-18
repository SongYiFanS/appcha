package cn.ijiami.appcha.service.knowcompany.impl;

import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.entity.armp.*;
import cn.ijiami.appcha.entity.armp.section.SectionInfo;
import cn.ijiami.appcha.entity.doris.CompanyHistoryDownload;
import cn.ijiami.appcha.entity.doris.IndustryMonthNumberAssets;
import cn.ijiami.appcha.entity.statistics.*;
import cn.ijiami.appcha.mapper.armp.*;
import cn.ijiami.appcha.mapper.armp.section.SectionInfoMapper;
import cn.ijiami.appcha.mapper.doris.CompanyHistoryDownloadMapper;
import cn.ijiami.appcha.mapper.CompanyRepresentativeAppMapper;
import cn.ijiami.appcha.mapper.doris.IndustryMonthNumberAssetsMapper;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.impl.AppSearchServiceImpl;
import cn.ijiami.appcha.service.knowcompany.KnowCompanyService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.common.vo.knowcompany.*;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;

import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.NestedQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.nested.*;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.*;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert1;

/**
 * @author syf
 * @date 2026-1-29 15:41
 */

@Service
public class KnowCompanyServiceImpl implements KnowCompanyService {

    @Autowired
    private CompanyRepresentativeAppMapper companyRepresentativeAppMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private AppSearchServiceImpl appSearchServiceImpl;

    @Autowired
    private IndustryMonthNumberAssetsMapper industryMonthNumberAssetsMapper;

    @Autowired
    private CompanyHistoryDownloadMapper companyHistoryDownloadMapper;

    @Autowired
    private BulletinAppMapper bulletinAppMapper;

    @Autowired
    private AiServerRecordMapper aiServerRecordMapper;

    @Autowired
    private AiServerRegisterMapper aiServerRegisterMapper;

    @Autowired
    private AlgorithmInfoMapper algorithmInfoMapper;

    @Autowired
    private MCPInfoMapper mcpInfoMapper;

    @Autowired
    private SectionInfoMapper sectionInfoMapper;

    @Autowired
    private IAppSearchService iAppSearchService;

    @Override
    public Map<String,Object> getSectionAndRecord(String companyId){
        //查询企业信息
        EsCompanyInfo esCompanyInfo = findEsCompanyById(companyId);
        if (null == esCompanyInfo){
            return null;
        }
        //企业名称信息
        List<EsCompanyAlias> esCompanyAliasList = esCompanyInfo.getUsedName();
        List<String> nameList = esCompanyAliasList.stream()
                .map(EsCompanyAlias::getName)
                .collect(Collectors.toList());
        nameList.add(esCompanyInfo.getName());

        Map<String,Object> resultMap = new HashMap<>();
        //查询企业下所有的应用所包含的备案信息
        List<EsAppInfo> esAppInfoList = iAppSearchService.getAppListByCompanyId(companyId);
        if (CollectionUtils.isEmpty(esAppInfoList)) {
            return resultMap;
        }
        Set<String> recordSet = new HashSet<>();
        Map<Integer, String> sectionMap = new HashMap<>();
        for (EsAppInfo appInfo : esAppInfoList) {
            // 处理 RecordEntity
            List<RecordEntity> recordList = appInfo.getRecordNumberInfo();
            if (recordList != null) {
                for (RecordEntity record : recordList) {
                    String recordType = record.getRecordType();
                    if (recordType != null) {
                        recordSet.add(recordType);
                    }
                }
            }
            // 处理 SectionEntity
            List<SectionEntity> sectionList = appInfo.getSectionList();
            if (sectionList != null) {
                for (SectionEntity section : sectionList) {
                    Integer sectionId = section.getSectionId();
                    if (sectionId != null) {
                        sectionMap.putIfAbsent(sectionId, null);
                    }
                }
            }
        }
        //只保留金融以及教育备案
        if (!recordSet.isEmpty()) {
            recordSet = recordSet.stream()
                    .filter(code -> "1".equals(code) || "3".equals(code))
                    .map(code -> "3".equals(code) ? "金融备案" : "教育备案")
                    .collect(Collectors.toSet());
        }

        //查询生成式人工智能服务备案/登记数量
        QueryWrapper<AiServerRegister> aiServerRegisterQueryWrapper = new QueryWrapper<>();
        aiServerRegisterQueryWrapper.in("register_company",nameList);
        Long registerNumber = aiServerRegisterMapper.selectCount(aiServerRegisterQueryWrapper);
        QueryWrapper<AiServerRecord> aiServerRecordQueryWrapper = new QueryWrapper<>();
        aiServerRecordQueryWrapper.in("record_company",nameList);
        Long recordNumber = aiServerRecordMapper.selectCount(aiServerRecordQueryWrapper);
        long aiServerNumber = registerNumber+recordNumber;
        if (aiServerNumber != 0){
            recordSet.add("生成式人工智能大模型备案/登记（大模型）");
        }

        //板块id赋值
        Set<Integer> sectionIdSet = sectionMap.keySet();
        if (!CollectionUtils.isEmpty(sectionIdSet)) {
            QueryWrapper<SectionInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("id", sectionIdSet);
            List<SectionInfo> sectionInfoList = sectionInfoMapper.selectList(queryWrapper);
            for (SectionInfo sectionInfo : sectionInfoList) {
                if (sectionInfo.getId() != null) {
                    sectionMap.put(sectionInfo.getId().intValue(), sectionInfo.getSectionName());
                }
            }
        }
        //删除掉没找到板块名称的数据
        sectionMap.entrySet().removeIf(e -> e.getValue() == null);

        //查询涉足相关领域说明
        String firstPublishTime = esAppInfoList.stream()
                .map(EsAppInfo::getFirstPublishTime)
                .filter(Objects::nonNull)
                .map(Instant::parse)
                .min(Instant::compareTo)
                .map(Instant::toString)
                .orElse(null);
        resultMap.put("domain",calculateInvolvedYears(firstPublishTime));
        resultMap.put("record",recordSet);
        resultMap.put("section",sectionMap);
        return resultMap;
    }


    @Override
    public RepresentativeAppVo getRepresentativeApp(String companyId) {
        //查询企业代表性应用
        QueryWrapper<CompanyRepresentativeApp> companyRepresentativeAppQueryWrapper = new QueryWrapper<>();
        companyRepresentativeAppQueryWrapper.eq("id", companyId);
        companyRepresentativeAppQueryWrapper.orderByDesc("create_time");
        companyRepresentativeAppQueryWrapper.last("limit 1");
        CompanyRepresentativeApp companyRepresentativeApp = companyRepresentativeAppMapper.selectOne(companyRepresentativeAppQueryWrapper);
        if (null == companyRepresentativeApp){
            return null;
        }
        EsAppInfo esAppInfo = findEsAppById(companyRepresentativeApp.getAppId());
        if (null == esAppInfo){
            return null;
        }
        EsAppLifeIndex esAppLifeIndex = findAppchaAppById(companyRepresentativeApp.getAppId());
        //组装数据并返回
        return buildRepresentativeApp(esAppInfo,esAppLifeIndex);
    }

    @Override
    public AssetOverviewVo assetOverview(String companyId) throws Exception {
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        EsCompanyLifeIndex esCompanyLifeIndex = findEsCompanyLifeIndexById(companyId);
        //得到可使用的月份  防止离线任务没跑导致数据缺失的情况
        final int targetMonth =
                esCompanyLifeIndex.getDataMonth() != null
                        ? esCompanyLifeIndex.getDataMonth()
                        : (currentMonth > 1 ? currentMonth - 1 : 12);
        //查询企业下所有的应用
        List<EsAppInfo> esAppInfoList = findAppInfoByCompanyId(companyId);
        if (null == esAppInfoList || esAppInfoList.size() == 0){
            return null;
        }
        AssetOverviewVo resultVo = new AssetOverviewVo();

        //数字资产首次发布
        EsAppInfo overviewTimeApp = esAppInfoList.stream()
                .filter(e -> e.getFirstPublishTime() != null)
                .min(Comparator.comparing(
                        e -> Instant.parse(e.getFirstPublishTime())
                )).orElse(null);
        if (null != overviewTimeApp){
            OverviewTimeCard overviewTimeCard = new OverviewTimeCard();
            overviewTimeCard.setDate(dateFormatConvert1(overviewTimeApp.getFirstPublishTime()));
            EsAppLifeIndex esAppLifeIndex = findAppchaAppById(overviewTimeApp.getId());
            //组装数据并赋值
            overviewTimeCard.setAppInfo(buildRepresentativeApp(overviewTimeApp,esAppLifeIndex));
            resultVo.setFirstPublishData(overviewTimeCard);
        }

        //最新发布数字资产
        EsAppInfo latestApp = esAppInfoList.stream()
                .filter(e -> e.getFirstPublishTime() != null)
                .max(Comparator.comparing(
                        e -> Instant.parse(e.getFirstPublishTime())
                )).orElse(null);
        if (null != latestApp){
            //判断是否跟首次发布数字资产一样 如果一样就直接使用首次发布的数据
            if (null != overviewTimeApp && latestApp.getId().equals(overviewTimeApp.getId())){
                resultVo.setLastPublishData(resultVo.getFirstPublishData());
            }else {
                OverviewTimeCard overviewTimeCard = new OverviewTimeCard();
                overviewTimeCard.setDate(dateFormatConvert1(latestApp.getFirstPublishTime()));
                EsAppLifeIndex esAppLifeIndex = findAppchaAppById(latestApp.getId());
                //组装数据并赋值
                overviewTimeCard.setAppInfo(buildRepresentativeApp(latestApp,esAppLifeIndex));
                resultVo.setLastPublishData(overviewTimeCard);
            }
        }

        //判断是否存在安卓数据  如果不存在安卓数据  下载量卡片，下载量最大数字资产卡片默认不显示
        boolean exists = esAppInfoList.stream().anyMatch(e -> "1".equals(e.getAppType()));
        if (exists){
            //企业数字资产总下载量
            OverviewNumberCard overviewNumberCard = new OverviewNumberCard();
            Long downloadCount = getSumAllChannelDownTotal(companyId);
            overviewNumberCard.setValue(downloadCount == null ? 0L : downloadCount);
            overviewNumberCard.setUnit("次");
            resultVo.setTotalDownloadData(overviewNumberCard);
            //下载量最大数字资产
            OverviewNumberWithAppCard overviewNumberWithAppCard = new OverviewNumberWithAppCard();
            EsAppInfo maxDownloadAsset = esAppInfoList.stream()
                    .filter(e -> e.getAllChannelDownTotal() != null)
                    .max(Comparator.comparingLong(
                            EsAppInfo::getAllChannelDownTotal
                    )).orElse(null);
            if (maxDownloadAsset != null){
                Long maxDownloadCount = maxDownloadAsset.getAllChannelDownTotal();
                overviewNumberWithAppCard.setValue(maxDownloadCount == null ? 0L : maxDownloadCount);
                overviewNumberWithAppCard.setUnit("次");
                //判断是否跟首次发布数字资产一样 如果一样就直接使用首次发布的数据
                if (null != overviewTimeApp && maxDownloadAsset.getId().equals(overviewTimeApp.getId())){
                    overviewNumberWithAppCard.setAppInfo(resultVo.getFirstPublishData().getAppInfo());
                }else {
                    EsAppLifeIndex esAppLifeIndex = findAppchaAppById(maxDownloadAsset.getId());
                    //组装数据并赋值
                    overviewNumberWithAppCard.setAppInfo(buildRepresentativeApp(maxDownloadAsset,esAppLifeIndex));
                }
                resultVo.setMaxDownloadAssetData(overviewNumberWithAppCard);
            }
            //上月下载量增幅最大的数字资产
            EsAppLifeIndex appLifeIndex = getLastMonthMaxApp(companyId,"eve_month_user_add_speed",targetMonth);
            if (null != appLifeIndex){
                OverviewDoubleWithAppCard overviewDoubleWithAppCard = new OverviewDoubleWithAppCard();
                AppEveMonthIndexInfo monthInfo = Optional.ofNullable(appLifeIndex.getAppEveMonthIndexInfo())
                        .orElse(Collections.emptyList())
                        .stream()
                        .filter(e -> e != null
                                && e.getMonth() == targetMonth
                                && e.getEveMonthUserAddSpeed() != null)
                        .findFirst()
                        .orElse(null);
                if (monthInfo != null) {
                    overviewDoubleWithAppCard.setValue(monthInfo.getEveMonthUserAddSpeed());
                    overviewDoubleWithAppCard.setUnit("%");
                }
                // 设置 AppInfo
                if (resultVo.getFirstPublishData() != null && appLifeIndex.getId().equals(resultVo.getFirstPublishData().getAppInfo().getId())) {
                    overviewDoubleWithAppCard.setAppInfo(resultVo.getFirstPublishData().getAppInfo());
                } else if (resultVo.getMaxDownloadAssetData() != null && appLifeIndex.getId().equals(resultVo.getMaxDownloadAssetData().getAppInfo().getId())) {
                    overviewDoubleWithAppCard.setAppInfo(resultVo.getMaxDownloadAssetData().getAppInfo());
                } else {
                    EsAppInfo esAppInfo = findEsAppById(appLifeIndex.getId());
                    overviewDoubleWithAppCard.setAppInfo(buildRepresentativeApp(esAppInfo, appLifeIndex));
                }
                resultVo.setLastMonthIncreaseDownloadAssetData(overviewDoubleWithAppCard);
            }
            //上月下载量最大的数字资产
            getLastMonthMaxDownloadApp(companyId,resultVo);
        }
        //近期曝光率最高的资产
        EsAppLifeIndex appLifeIndex = getLastMonthMaxApp(companyId,"eve_month_brand_exposure",targetMonth);
        if (null != appLifeIndex){
            OverviewNumberWithAppCard overviewNumberWithAppCard = new OverviewNumberWithAppCard();
            // 设置 AppInfo
            if (resultVo.getFirstPublishData() != null && appLifeIndex.getId().equals(resultVo.getFirstPublishData().getAppInfo().getId())) {
                overviewNumberWithAppCard.setAppInfo(resultVo.getFirstPublishData().getAppInfo());
            } else if (resultVo.getMaxDownloadAssetData() != null && appLifeIndex.getId().equals(resultVo.getMaxDownloadAssetData().getAppInfo().getId())) {
                overviewNumberWithAppCard.setAppInfo(resultVo.getMaxDownloadAssetData().getAppInfo());
            } else {
                EsAppInfo esAppInfo = findEsAppById(appLifeIndex.getId());
                overviewNumberWithAppCard.setAppInfo(buildRepresentativeApp(esAppInfo, appLifeIndex));
            }
            resultVo.setMaxExposureAssetData(overviewNumberWithAppCard);
        }
        //半年更新频率最高资产
        getMaxUpdateFrequencyApp(companyId,resultVo);
        return resultVo;
    }

    @Override
    public List<CompanyHistoryNodeVo> getCompanyDigitalFieldHistory(String companyId) throws Exception {
        //获取企业信息
        EsCompanyInfo esCompanyInfo = findEsCompanyById(companyId);
        if (null == esCompanyInfo){
            return null;
        }
        List<CompanyHistoryNodeVo> resultList = new ArrayList<>();
        //企业注册成立
        if (null != esCompanyInfo.getRegistrationDate()){
            CompanyHistoryNodeVo companyHistoryNodeVo1 = new CompanyHistoryNodeVo();
            LocalDate date1 = LocalDate.parse(esCompanyInfo.getRegistrationDate());
            companyHistoryNodeVo1.setTime(date1.format(DateTimeFormatter.ofPattern("yyyy年MM月")));
            companyHistoryNodeVo1.setContent("企业注册成立");
            resultList.add(companyHistoryNodeVo1);
        }

        //查询企业下所有的应用  分类型同名应用合并
        List<EsAppInfo> esAppInfoList = findMergeAppInfoByCompanyId(companyId);
        if (null != esAppInfoList && esAppInfoList.size() > 0){
            //首次发布数字资产
            EsAppInfo minApp = esAppInfoList.stream()
                    .filter(e -> e.getFirstPublishTime() != null)
                    .min(Comparator.comparing(EsAppInfo::getFirstPublishTime))
                    .orElse(null);
            if (null != minApp){
                CompanyHistoryNodeVo companyHistoryNodeVo2 = new CompanyHistoryNodeVo();
                companyHistoryNodeVo2.setTime(minApp.getFirstPublishTime().substring(0, 7).replace("-", "年") + "月");
                companyHistoryNodeVo2.setContent("首次发布数字资产");
                resultList.add(companyHistoryNodeVo2);
            }


            //查询企业代表性应用
            QueryWrapper<CompanyRepresentativeApp> companyRepresentativeAppQueryWrapper = new QueryWrapper<>();
            companyRepresentativeAppQueryWrapper.eq("id", companyId);
            companyRepresentativeAppQueryWrapper.orderByDesc("create_time");
            companyRepresentativeAppQueryWrapper.last("limit 1");
            CompanyRepresentativeApp companyRepresentativeApp = companyRepresentativeAppMapper.selectOne(companyRepresentativeAppQueryWrapper);
            if (null != companyRepresentativeApp){
                EsAppInfo representativeApp = esAppInfoList.stream()
                        .filter(e -> companyRepresentativeApp.getAppId().equals(e.getId()))
                        .findFirst()
                        .orElse(null);
                if (null != representativeApp){
                    //发布企业代表资
                    CompanyHistoryNodeVo companyHistoryNodeVo3 = new CompanyHistoryNodeVo();
                    companyHistoryNodeVo3.setTime(representativeApp.getFirstPublishTime().substring(0, 7).replace("-", "年") + "月");
                    companyHistoryNodeVo3.setContent("发布企业代表资产");
                    resultList.add(companyHistoryNodeVo3);
                }
            }

            //发布数字资产总数超10个
            if (esAppInfoList.size() >= 10){
                //发布数字资产总数超10个
                CompanyHistoryNodeVo companyHistoryNodeVo4 = new CompanyHistoryNodeVo();
                companyHistoryNodeVo4.setTime(esAppInfoList.get(9).getFirstPublishTime().substring(0, 7).replace("-", "年") + "月");
                companyHistoryNodeVo4.setContent("发布数字资产总数超10个");
                resultList.add(companyHistoryNodeVo4);
            }

            //布局行业超过3个
            Set<String> categoryIdSet = new HashSet<>();
            String targetTime = null;
            for (EsAppInfo app : esAppInfoList) {
                List<CategoryEntity> list = app.getCategoryList();
                if (list == null || list.isEmpty()) {
                    continue;
                }
                String categoryId = list.get(0).getId();
                if (categoryIdSet.add(categoryId)) {
                    // add 返回 true 说明是新分类
                    if (categoryIdSet.size() >= 3) {
                        targetTime = app.getFirstPublishTime();
                        break;
                    }
                }
            }
            if (null != targetTime){
                //布局行业超过3个
                CompanyHistoryNodeVo companyHistoryNodeVo5 = new CompanyHistoryNodeVo();
                companyHistoryNodeVo5.setTime(targetTime.substring(0, 7).replace("-", "年") + "月");
                companyHistoryNodeVo5.setContent("布局行业超过3个");
                resultList.add(companyHistoryNodeVo5);
            }

        }

        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy年MM月");
        //生成式人工智能大模型备案/登记
        List<EsCompanyAlias> esCompanyAliasList = esCompanyInfo.getUsedName();
        List<String> nameList = esCompanyAliasList.stream()
                .map(EsCompanyAlias::getName)
                .collect(Collectors.toList());
        nameList.add(esCompanyInfo.getName());
        QueryWrapper<AiServerRegister> aiServerRegisterQueryWrapper = new QueryWrapper<>();
        aiServerRegisterQueryWrapper.in("register_company",nameList);
        aiServerRegisterQueryWrapper.orderByAsc("register_time");
        aiServerRegisterQueryWrapper.last(" limit 1");
        AiServerRegister aiServerRegister = aiServerRegisterMapper.selectOne(aiServerRegisterQueryWrapper);
        QueryWrapper<AiServerRecord> aiServerRecordQueryWrapper = new QueryWrapper<>();
        aiServerRecordQueryWrapper.in("record_company",nameList);
        aiServerRecordQueryWrapper.orderByAsc("record_time");
        aiServerRecordQueryWrapper.last(" limit 1");
        AiServerRecord aiServerRecord = aiServerRecordMapper.selectOne(aiServerRecordQueryWrapper);
        Date earliestTime = null;
        if (aiServerRegister != null && aiServerRecord != null) {
            earliestTime = aiServerRegister.getRegisterTime()
                    .before(aiServerRecord.getRecordTime())
                    ? aiServerRegister.getRegisterTime()
                    : aiServerRecord.getRecordTime();
        } else if (aiServerRegister != null) {
            earliestTime = aiServerRegister.getRegisterTime();
        } else if (aiServerRecord != null) {
            earliestTime = aiServerRecord.getRecordTime();
        }
        if (null != earliestTime){
            CompanyHistoryNodeVo companyHistoryNodeVo6 = new CompanyHistoryNodeVo();
            companyHistoryNodeVo6.setTime(simpleDateFormat.format(earliestTime));
            companyHistoryNodeVo6.setContent("完成首个生成式人工智能大模型备案/登记");
            resultList.add(companyHistoryNodeVo6);
        }

        //首个深度合成服务算法备案
        QueryWrapper<AlgorithmInfo> algorithmInfoQueryWrapper = new QueryWrapper<>();
        algorithmInfoQueryWrapper.in("algorithm_company",nameList);
        algorithmInfoQueryWrapper.orderByAsc("algorithm_publish_date");
        algorithmInfoQueryWrapper.last(" limit 1");
        AlgorithmInfo algorithmInfo = algorithmInfoMapper.selectOne(algorithmInfoQueryWrapper);
        if (null != algorithmInfo){
            CompanyHistoryNodeVo companyHistoryNodeVo7 = new CompanyHistoryNodeVo();
            companyHistoryNodeVo7.setTime(simpleDateFormat.format(algorithmInfo.getAlgorithmPublishDate()));
            companyHistoryNodeVo7.setContent("完成首个深度合成服务算法备案");
            resultList.add(companyHistoryNodeVo7);
        }
        //企业首个专利申请
        if (null != esCompanyInfo.getPatentInfos() && esCompanyInfo.getPatentInfos().size() > 0){
            List<EsPatentInfo> esPatentInfoList = esCompanyInfo.getPatentInfos();
            EsPatentInfo earliestPatent = esPatentInfoList.stream()
                    .filter(item -> item.getPublicationTime() != null)
                    .min(Comparator.comparing(item ->
                            LocalDate.parse(item.getPublicationTime())
                    ))
                    .orElse(null);
            if (null != earliestPatent){
                CompanyHistoryNodeVo companyHistoryNodeVo8 = new CompanyHistoryNodeVo();
                companyHistoryNodeVo8.setTime(simpleDateFormat.format(earliestPatent.getPublicationTime()));
                companyHistoryNodeVo8.setContent("完成企业首个专利申请");
                resultList.add(companyHistoryNodeVo8);
            }
        }
        //资产下载总数超xxx
        QueryWrapper<CompanyHistoryDownload> companyHistoryDownloadQueryWrapper = new QueryWrapper<>();
        companyHistoryDownloadQueryWrapper.eq("id",companyId);
        List<CompanyHistoryDownload> companyHistoryDownloadList = companyHistoryDownloadMapper.selectList(companyHistoryDownloadQueryWrapper);
        if (null != companyHistoryDownloadList && companyHistoryDownloadList.size() > 0){
            for (CompanyHistoryDownload companyHistoryDownload : companyHistoryDownloadList) {
                CompanyHistoryNodeVo companyHistoryNodeVo = new CompanyHistoryNodeVo();
                companyHistoryNodeVo.setTime(companyHistoryDownload.getYear()+"年"+companyHistoryDownload.getMonth()+"月");
                companyHistoryNodeVo.setContent("资产下载总数超"+(companyHistoryDownload.getTotalDownloadCount() / 10000)+"W");
                resultList.add(companyHistoryNodeVo);
            }
        }
        //排序
//        resultList.sort(Comparator.comparing(CompanyHistoryNodeVo::getTime));
        resultList.sort(Comparator.comparing(vo -> {
            String timeStr = vo.getTime();
            if (StringUtils.isBlank(timeStr)) {
                return YearMonth.now();
            }
            // 直接解析中文格式，M 自动兼容 1位或2位月份
            return YearMonth.parse(timeStr, DateUtils.formatter3);
        }));
        return resultList;
    }
    

    @Override
    public List<DigitalAssetLayoutVo> digitalAssetLayout(String companyId) throws Exception {
        List<DigitalAssetLayoutVo> resultList = new ArrayList<>();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        //两年内有更新的应用
        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
                .gte("now-2y/d")
                .lte("now/d"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery(
                "develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                ScoreMode.None));
        should.should(QueryBuilders.nestedQuery(
                "bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                ScoreMode.None));
        boolQueryBuilder.must(should);

        NestedAggregationBuilder categoryNested =
                AggregationBuilders.nested("category_nested", "category_list");

        // 分类分组
        TermsAggregationBuilder categoryTerms =
                AggregationBuilders.terms("group_by_category")
                        .field("category_list.id.keyword")
                        .size(200);
        ReverseNestedAggregationBuilder reverseNested =
                AggregationBuilders.reverseNested("back_to_root");

        // 分类资产数量（去重 name）
        CardinalityAggregationBuilder appCountAgg =
                AggregationBuilders.cardinality("app_count")
                        .field("name.keyword");

        // 分类代表资产
        TopHitsAggregationBuilder categoryTopHit =
                AggregationBuilders.topHits("category_top_hit")
                        .size(1)
                        .sort("all_channel_down_total", SortOrder.DESC)
                        .sort("latest_version_last_publish_time", SortOrder.DESC);

        reverseNested.subAggregation(appCountAgg);
        reverseNested.subAggregation(categoryTopHit);

        categoryTerms.subAggregation(reverseNested);
        categoryNested.subAggregation(categoryTerms);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .addAggregation(categoryNested)
                .withMaxResults(0)
                .build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);

        Aggregations aggregations = (Aggregations) search.getAggregations().aggregations();

        ParsedNested nested = aggregations.get("category_nested");
        Terms categoryBuckets = nested.getAggregations().get("group_by_category");

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        for (Terms.Bucket bucket : categoryBuckets.getBuckets()) {
            ParsedReverseNested reverse = bucket.getAggregations().get("back_to_root");
            ParsedCardinality countAgg = reverse.getAggregations().get("app_count");
            TopHits topHits = reverse.getAggregations().get("category_top_hit");
            org.elasticsearch.search.SearchHit hit = topHits.getHits().getAt(0);

            EsAppInfo app = mapper.readValue(hit.getSourceAsString(), EsAppInfo.class);
            DigitalAssetLayoutVo vo = new DigitalAssetLayoutVo();
            if (null != app.getCategoryList()){
                vo.setIndustryId(app.getCategoryList().get(0).getId());
                vo.setIndustryName(app.getCategoryList().get(0).getName());
            }
            vo.setAssetsNumber(countAgg.getValue());
            vo.setAppId(app.getId());
            vo.setAppName(app.getName());
            vo.setAppType(app.getAppType());
            vo.setFirstPublishTime(dateFormatConvert1(app.getFirstPublishTime()));
            resultList.add(vo);
        }

        //排序
        resultList.sort(Comparator
                .comparing(DigitalAssetLayoutVo::getAssetsNumber).reversed()
                .thenComparing(DigitalAssetLayoutVo::getFirstPublishTime));
        return resultList;
    }

    @Override
    public AIAssetsVo aiAssets(String companyId) {
        AIAssetsVo resultVo = new AIAssetsVo();
        EsCompanyInfo esCompanyInfo = findEsCompanyById(companyId);
        if (null == esCompanyInfo){
            return resultVo;
        }
        List<EsCompanyAlias> esCompanyAliasList = esCompanyInfo.getUsedName();
        List<String> nameList = esCompanyAliasList.stream()
                .map(EsCompanyAlias::getName)
                .collect(Collectors.toList());
        nameList.add(esCompanyInfo.getName());
        //查询深度合成算法数量
        QueryWrapper<AlgorithmInfo> algorithmInfoQueryWrapper = new QueryWrapper<>();
        algorithmInfoQueryWrapper.in("algorithm_company",nameList);
        Long algorithmNumber = algorithmInfoMapper.selectCount(algorithmInfoQueryWrapper);
        resultVo.setAlgorithmNumber(algorithmNumber == 0 ? null : algorithmNumber);
        //查询mcp市场数量
        QueryWrapper<MCPInfo> mcpInfoQueryWrapper = new QueryWrapper<>();
        mcpInfoQueryWrapper.in("mcp_developer",nameList);
        Long mcpNumber = mcpInfoMapper.selectCount(mcpInfoQueryWrapper);
        resultVo.setMcpNumber(mcpNumber == 0 ? null : mcpNumber);
        //查询生成式人工智能服务备案/登记数量
        QueryWrapper<AiServerRegister> aiServerRegisterQueryWrapper = new QueryWrapper<>();
        aiServerRegisterQueryWrapper.in("register_company",nameList);
        Long registerNumber = aiServerRegisterMapper.selectCount(aiServerRegisterQueryWrapper);
        QueryWrapper<AiServerRecord> aiServerRecordQueryWrapper = new QueryWrapper<>();
        aiServerRecordQueryWrapper.in("record_company",nameList);
        Long recordNumber = aiServerRecordMapper.selectCount(aiServerRecordQueryWrapper);
        long aiServerNumber = registerNumber+recordNumber;
        resultVo.setAiServerNumber(aiServerNumber == 0 ? null : aiServerNumber);
        return resultVo;
    }

    @Override
    public AssetRegistrationVo assetRegistration(String companyId) throws IOException {
        AssetRegistrationVo resultVo = new AssetRegistrationVo();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery(
                "develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                ScoreMode.None));
        should.should(QueryBuilders.nestedQuery(
                "bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                ScoreMode.None));
        boolQueryBuilder.must(should);
        NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("record_info_nested", "record_info")
                .subAggregation(
                        AggregationBuilders.terms("record_type_count")
                                .field("record_info.record_type.keyword")
                                .size(10));
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQueryBuilder);
        sourceBuilder.aggregation(nestedAgg);
        sourceBuilder.size(0);
        SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
        searchRequest.source(sourceBuilder);
        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Nested recordInfoNested = response.getAggregations().get("record_info_nested");
        Terms recordTypeTerms = recordInfoNested.getAggregations().get("record_type_count");
        for (Terms.Bucket bucket : recordTypeTerms.getBuckets()) {
            String key = bucket.getKeyAsString();
            Long count = bucket.getDocCount();
            if (key == null || key.trim().isEmpty()) {
                continue;
            }
            // 1=教育, 2=CCRC, 3=金融
            int recordType = Integer.parseInt(key);
            if (recordType == 1) {
                resultVo.setEducationRecordAssetNumber(count);
            } else if (recordType == 2) {
                resultVo.setCcrcRecordAssetNumber(count);
            } else if (recordType == 3) {
                resultVo.setFinancialRecordAssetNumber(count);
            }
        }
        return resultVo;
    }

    @Override
    public AssetRiskVo assetRisk(String companyId) {
        AssetRiskVo resultVo = new AssetRiskVo();
        List<EsAppInfo> esAppInfoList = findAppInfoByCompanyId(companyId);
        if (null == esAppInfoList || esAppInfoList.size() == 0){
            return resultVo;
        }
        //数字资产被仿冒风险
        Long digitalAssetCounterfeitRiskNumber = esAppInfoList.stream()
                .filter(item -> item.getBeCounterfeited() != null && !item.getBeCounterfeited().isEmpty())
                .count();
        resultVo.setDigitalAssetCounterfeitRiskNumber(digitalAssetCounterfeitRiskNumber);

        //数字资产被通报
        List<String> ids = esAppInfoList.stream()
                .map(EsAppInfo::getId)
                .collect(Collectors.toList());
        QueryWrapper<BulletinApp> bulletinAppQueryWrapper = new QueryWrapper<>();
        bulletinAppQueryWrapper.in("armp_app_id",ids);
        Long digitalAssetReportedNumber = bulletinAppMapper.selectCount(bulletinAppQueryWrapper);
        resultVo.setDigitalAssetReportedNumber(digitalAssetReportedNumber == 0 ? null : digitalAssetReportedNumber);

        //个人信息合规风险
        long personalInfoComplianceRiskNumber = esAppInfoList.stream()
                .filter(item -> item.getIsPrivacyRisk() != null && item.getIsPrivacyRisk() == 1)
                .count();
        resultVo.setPersonalInfoComplianceRiskNumber(personalInfoComplianceRiskNumber == 0 ? null : personalInfoComplianceRiskNumber);

        //数字资产被盗版风险
        List<EsAppInfo> esAppInfoList1 = esAppInfoList.stream()
                .filter(item -> "0".equals(item.getGenuineLogo()))
                .collect(Collectors.toList());
        Long digitalAssetPiracyRiskNumber =  getPirateAppCount(esAppInfoList1);
        resultVo.setDigitalAssetPiracyRiskNumber(digitalAssetPiracyRiskNumber == 0 ? null : digitalAssetPiracyRiskNumber);
        return resultVo;
    }

    /**
     * 组装返回数据
     * @param esAppInfo
     * @param esAppLifeIndex
     * @return
     */
    private RepresentativeAppVo buildRepresentativeApp(EsAppInfo esAppInfo,EsAppLifeIndex esAppLifeIndex){
        RepresentativeAppVo representativeAppVo =  new RepresentativeAppVo();
        representativeAppVo.setId(esAppInfo.getId());
        representativeAppVo.setAppType(esAppInfo.getAppType());
        representativeAppVo.setName(esAppInfo.getName());
        representativeAppVo.setLogoPath(esAppInfo.getLogoPath());
        if (null != esAppLifeIndex && null != esAppLifeIndex.getEconomyIndustryInfo()){
            representativeAppVo.setIndustryId(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
            representativeAppVo.setIndustryName(esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondName());
            //计算资产排名
            calculateNumberAsset(esAppLifeIndex,representativeAppVo);
        }
        if (null != esAppInfo.getAllChannelDownTotal()){
            representativeAppVo.setDownloadCount(esAppInfo.getAllChannelDownTotal());
        }
        return representativeAppVo;
    }

    private void calculateNumberAsset(EsAppLifeIndex esAppLifeIndex,RepresentativeAppVo representativeAppVo){
        String industryId = esAppLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();
        int year = localDate.getYear();
        int oldYear = month > 1 ? year : year - 1;
        int lastOldYear = month > 2 ? year : year - 1;
        int lastMonth = month > 1 ? month - 1 : 12;
        int lastLastMonth = month > 2 ? month - 2 : (month == 2 ? 12 : 11);
        int lastLastLastMonth = month > 3 ? month - 3 : (month == 3 ? 12 : (month == 2 ? 11 : 10));

        List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
        if (!CollectionUtils.isEmpty(appEveMonthIndexInfoList)) {
            QueryWrapper<IndustryMonthNumberAssets> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("industry_id", industryId);
            queryWrapper.eq("app_type", esAppLifeIndex.getAppType());
            queryWrapper.eq("year", oldYear);
            queryWrapper.eq("month", lastMonth);
            IndustryMonthNumberAssets industryMonthNumberAssets = industryMonthNumberAssetsMapper.selectOne(queryWrapper);
            if (industryMonthNumberAssets != null) {
                Integer isIndustrySuccess = industryMonthNumberAssets.getIsIndustrySuccess();
                Long lastLifetimeRanking = 0L;
                Double lastLastMonthLifetime =
                        appEveMonthIndexInfoList.stream()
                                .filter(i -> Objects.equals(i.getMonth(), lastLastMonth))
                                .map(AppEveMonthIndexInfo::getEveMonthNumberAssetsLifetime)
                                .findFirst()
                                .orElse(0D);
                if (isIndustrySuccess > 0) {
                    //计算上月数字生命力排行
                    Optional<AppEveMonthIndexInfo> optional = appEveMonthIndexInfoList.stream()
                            .filter(info -> info.getMonth() == lastMonth)
                            .findFirst();
                    Double lastMonthLifetime = optional
                            .map(AppEveMonthIndexInfo::getEveMonthNumberAssetsLifetime)
                            .orElse(0.0);
                    if (lastMonthLifetime != 0) {
                        lastLifetimeRanking = appSearchServiceImpl.calculateMonthLifetimeRanking(lastMonth, industryId, esAppLifeIndex.getAppType(), lastMonthLifetime, esAppLifeIndex.getDownloadCount());
                        representativeAppVo.setNumberAssetRanking(lastLifetimeRanking);
                    }
                    if (lastLastMonthLifetime != 0 && lastMonthLifetime != 0) {
                        Long lastLastLifetimeRanking = appSearchServiceImpl.calculateMonthLifetimeRanking(lastLastMonth, industryId, esAppLifeIndex.getAppType(), lastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                        representativeAppVo.setNumberAssetTrend(lastLifetimeRanking < lastLastLifetimeRanking ? 2 : (lastLifetimeRanking > lastLastLifetimeRanking ? 1 : 0));
                    }
                } else {
                    if (lastLastMonthLifetime != 0) {
                        lastLifetimeRanking = appSearchServiceImpl.calculateMonthLifetimeRanking(lastLastMonth, industryId, esAppLifeIndex.getAppType(), lastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                        representativeAppVo.setNumberAssetRanking(lastLifetimeRanking);
                        Double lastLastLastMonthLifetime = appEveMonthIndexInfoList.stream().filter(appEveMonthIndexInfo -> appEveMonthIndexInfo.getMonth() == lastLastLastMonth).collect(Collectors.toList()).get(0).getEveMonthNumberAssetsLifetime();
                        if (lastLastLastMonthLifetime == 0) {
                            representativeAppVo.setNumberAssetTrend(0);
                        } else {
                            Long lastLastLifetimeRanking = appSearchServiceImpl.calculateMonthLifetimeRanking(lastLastLastMonth, industryId, esAppLifeIndex.getAppType(), lastLastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                            representativeAppVo.setNumberAssetTrend(lastLifetimeRanking < lastLastLifetimeRanking ? 2 : (lastLifetimeRanking > lastLastLifetimeRanking ? 1 : 0));
                        }
                    }
                }
            }
        }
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

    public EsCompanyInfo findEsCompanyById(String id) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", id));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyInfo> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public EsCompanyLifeIndex findEsCompanyLifeIndexById(String id) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", id));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        SearchHits<EsCompanyLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyLifeIndex.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public List<EsAppInfo> findAppInfoByCompanyId(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1","2"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("first_publish_time").order(SortOrder.ASC))
                .withSourceFilter(new FetchSourceFilter(new String[]{"id","name","logo_path", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name",
                        "package_name", "cert_md5", "first_publish_time", "version_count", "economy_industry_info", "category_list", "latest_version_last_publish_time", "is_off_shelf",
                        "genuine_logo","be_counterfeited","is_privacy_risk"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    public Long getPirateAppCount(List<EsAppInfo> list) {
        List<String> packageNames = list.stream()
                .map(EsAppInfo::getPackageName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        List<String> certMd5s = list.stream()
                .map(EsAppInfo::getCertMd5)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("genuine_logo", "1"));
        // package_name 相同
        boolQueryBuilder.must(QueryBuilders.termsQuery("package_name", packageNames));
        // cert_md5 不同
        boolQueryBuilder.mustNot(QueryBuilders.termsQuery("cert_md5", certMd5s));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        return elasticsearchRestTemplate.count(searchQuery, EsAppInfo.class);
    }


    public List<EsAppInfo> findMergeAppInfoByCompanyId(String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));

        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery(
                "develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                ScoreMode.None));
        should.should(QueryBuilders.nestedQuery(
                "bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                ScoreMode.None));
        boolQueryBuilder.must(should);

        TermsAggregationBuilder nameAgg = AggregationBuilders.terms("group_by_name").field("name.keyword").size(2000);

        TopHitsAggregationBuilder topHits = AggregationBuilders
                .topHits("top_hit")
                .size(1)
                .sort("first_publish_time", SortOrder.ASC)
                .fetchSource(new String[]{
                        "id","name","logo_path","all_channel_down_total",
                        "develop_subject_id","bussiness_subject_id",
                        "app_type","package_name","cert_md5",
                        "first_publish_time","version_count",
                        "economy_industry_info","category_list",
                        "latest_version_last_publish_time","is_off_shelf"
                }, null);

        nameAgg.subAggregation(topHits);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .addAggregation(nameAgg)
                .withMaxResults(0)
                .build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);

        Aggregations aggregations = search.getAggregations() != null ? (Aggregations) search.getAggregations().aggregations() : null;
        if (null == aggregations){
            return Collections.emptyList();
        }
        Terms terms = aggregations.get("group_by_name");
        List<EsAppInfo> esAppInfoList = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        for (Terms.Bucket bucket : terms.getBuckets()) {
            TopHits top = bucket.getAggregations().get("top_hit");
            org.elasticsearch.search.SearchHit hit = top.getHits().getAt(0);
            EsAppInfo app = mapper.readValue(hit.getSourceAsString(), EsAppInfo.class);
            esAppInfoList.add(app);
        }
        return esAppInfoList;
    }

    /**
     * 根据企业id查询应用下载量
     * @param companyId
     * @return
     * @throws Exception
     */
    public Long getSumAllChannelDownTotal(String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        //只查安卓应用
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", "1"));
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
     * 获取半年更新率最大的
     * @param companyId
     * @return
     */
    public void getMaxUpdateFrequencyApp(String companyId,AssetOverviewVo resultVo) {
        OverviewNumberWithAppCard maxUpdateFrequencyData = new OverviewNumberWithAppCard();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1","2"));
        boolQueryBuilder.must(QueryBuilders.existsQuery("number_assets_update_frequency"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id","app_type", "name", "economy_industry_info", "number_assets_update_frequency","download_count"}, null))
                .build();
        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        if (!search.hasSearchHits()) {
            return ;
        }
        List<EsAppLifeIndex> esAppLifeIndexList =  search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
        EsAppLifeIndex maxDoc = null;
        double maxSum = Double.NEGATIVE_INFINITY;
        //累加对比
        for (EsAppLifeIndex app : esAppLifeIndexList) {
            double sum = 0;
            NumberAssetsUpdateFrequency freq = app.getNumberAssetsUpdateFrequency();
            if (freq != null && freq.getEveryMonthUpdateFrequencyList() != null) {
                for (EveryMonthUpdateFrequency monthFreq : freq.getEveryMonthUpdateFrequencyList()) {
                    if (monthFreq.getNumberAssetsEveryMonthUpdateFrequency() != null) {
                        sum += monthFreq.getNumberAssetsEveryMonthUpdateFrequency();
                    }
                }
            }
            if (sum > maxSum) {
                maxSum = sum;
                maxDoc = app;
            }
        }
        maxUpdateFrequencyData.setValue(Math.round(maxSum));
        maxUpdateFrequencyData.setUnit("次");
        //如果半年更新次数都为0  选取下载量最大的作为代表数据
        if (maxUpdateFrequencyData.getValue() == 0L){
            maxDoc = esAppLifeIndexList.stream()
                    .filter(e -> e.getDownloadCount() != null)
                    .max(Comparator.comparingLong(
                            EsAppLifeIndex::getDownloadCount
                    )).orElse(null);
        }
        if (null == maxDoc){
            return;
        }
        //判断是否跟首次发布数字资产一样 如果一样就直接使用首次发布的数据
        if (null != resultVo.getFirstPublishData() && maxDoc.getId().equals(resultVo.getFirstPublishData().getAppInfo().getId())){
            maxUpdateFrequencyData.setAppInfo(resultVo.getFirstPublishData().getAppInfo());
        }else if (null != resultVo.getMaxDownloadAssetData() && maxDoc.getId().equals(resultVo.getMaxDownloadAssetData().getAppInfo().getId())){
            //判断是否跟下载量最大资产一样 如果一样就直接使用下载量最大资产的数据
            maxUpdateFrequencyData.setAppInfo(resultVo.getMaxDownloadAssetData().getAppInfo());
        }else {
            EsAppInfo esAppInfo = findEsAppById(maxDoc.getId());
            //组装数据并赋值
            maxUpdateFrequencyData.setAppInfo(buildRepresentativeApp(esAppInfo,maxDoc));
        }
        resultVo.setMaxUpdateFrequencyData(maxUpdateFrequencyData);
    }

    /**
     * 上月下载量增幅最大的数字资产
     * @param companyId
     * @return
     */
    public EsAppLifeIndex getLastMonthMaxApp(String companyId, String field, int lastMonth) throws IOException {
        BoolQueryBuilder rootQuery = QueryBuilders.boolQuery();
        rootQuery.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        BoolQueryBuilder companyShould = QueryBuilders.boolQuery();
        companyShould.should(QueryBuilders.nestedQuery(
                "develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                ScoreMode.None));
        companyShould.should(QueryBuilders.nestedQuery(
                "bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                ScoreMode.None));

        rootQuery.must(companyShould);

        NestedQueryBuilder nestedMonthQuery = QueryBuilders.nestedQuery(
                "app_brand_exposure",
                QueryBuilders.termQuery("app_brand_exposure.month", lastMonth),
                ScoreMode.None
        );

        rootQuery.must(nestedMonthQuery);

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(rootQuery);

        FieldSortBuilder fieldSort = SortBuilders.fieldSort("app_brand_exposure." + field)
                .order(SortOrder.DESC)
                .setNestedSort(
                        new NestedSortBuilder("app_brand_exposure")
                                .setFilter(QueryBuilders.termQuery(
                                        "app_brand_exposure.month",
                                        lastMonth
                                ))
                );

        FieldSortBuilder downloadSort = SortBuilders.fieldSort("download_count")
                .order(SortOrder.DESC);
        sourceBuilder.sort(fieldSort);
        sourceBuilder.sort(downloadSort);
        sourceBuilder.size(1);

        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        searchRequest.source(sourceBuilder);

        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        org.elasticsearch.search.SearchHits hits = response.getHits();

        if (hits.getHits().length > 0) {
            String json = hits.getHits()[0].getSourceAsString();
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
            return mapper.readValue(json, EsAppLifeIndex.class);
        }

        return null;
    }

    public void getLastMonthMaxDownloadApp(String companyId,AssetOverviewVo resultVo) {
        OverviewNumberWithAppCard overviewNumberWithAppCard = new OverviewNumberWithAppCard();

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", "1"));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);

        FieldSortBuilder sortBuilder = new FieldSortBuilder("increase_download_count")
                .order(SortOrder.DESC)
                .unmappedType("long");

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSort(sortBuilder)
                .withMaxResults(1)
                .build();

        SearchHits<EsAppLifeIndex> search = elasticsearchRestTemplate.search(searchQuery, EsAppLifeIndex.class);
        if (!search.isEmpty()) {
            EsAppLifeIndex appLifeIndex = search.getSearchHit(0).getContent();
            if (appLifeIndex.getIncreaseDownloadCount() != null){
                overviewNumberWithAppCard.setValue(appLifeIndex.getIncreaseDownloadCount());
                overviewNumberWithAppCard.setUnit("次");
                //判断是否跟首次发布数字资产一样 如果一样就直接使用首次发布的数据
                if (null != resultVo.getFirstPublishData() && appLifeIndex.getId().equals(resultVo.getFirstPublishData().getAppInfo().getId())){
                    overviewNumberWithAppCard.setAppInfo(resultVo.getFirstPublishData().getAppInfo());
                }else if (null != resultVo.getMaxDownloadAssetData() && appLifeIndex.getId().equals(resultVo.getMaxDownloadAssetData().getAppInfo().getId())){
                    //判断是否跟下载量最大资产一样 如果一样就直接使用下载量最大资产的数据
                    overviewNumberWithAppCard.setAppInfo(resultVo.getMaxDownloadAssetData().getAppInfo());
                }else {
                    EsAppInfo esAppInfo = findEsAppById(appLifeIndex.getId());
                    //组装数据并赋值
                    overviewNumberWithAppCard.setAppInfo(buildRepresentativeApp(esAppInfo,appLifeIndex));
                }
                resultVo.setLastMonthMaxDownloadAssetData(overviewNumberWithAppCard);
            }
        }
    }

    /**
     * 计算涉足移动互联网相关领域年限（展示口径）
     *
     * @param firstPublishTime ISO-8601 时间字符串，例如：2025-05-14T00:00:00.000Z
     * @return 例如：涉足移动互联网相关领域2.5年
     */
    public static String calculateInvolvedYears(String firstPublishTime) {
        if (firstPublishTime == null || firstPublishTime.trim().isEmpty()) {
            return "涉足移动互联网相关领域0.5年";
        }
        Instant publishInstant;
        try {
            publishInstant = Instant.parse(firstPublishTime);
        } catch (Exception e) {
            // 时间格式异常，兜底
            return "涉足移动互联网相关领域0.5年";
        }
        // 当前时间（按 UTC，避免时区问题）
        YearMonth now = YearMonth.now(ZoneOffset.UTC);
        YearMonth start = YearMonth.from(publishInstant.atZone(ZoneOffset.UTC));

        int months = (now.getYear() - start.getYear()) * 12
                + (now.getMonthValue() - start.getMonthValue());
        // 小于 0 的兜底
        if (months < 0) {
            months = 0;
        }
        // === 月数 -> 展示年数规则 ===
        int step = months / 6;
        String yearText;
        if (step == 0) {
            yearText = "0.5年";
        } else if (step % 2 == 1) {
            yearText = (step / 2 + 1) + "年";
        } else {
            yearText = (step / 2) + ".5年";
        }

        return "涉足移动互联网相关领域" + yearText;
    }

    private Map<String,List<String>> getAppRecord(String companyId){
        HashMap<String,List<String>> resultMap = new HashMap<>();
        List<String> resultList = new ArrayList<>();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery(
                "develop_subject_id",
                QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                ScoreMode.None));
        should.should(QueryBuilders.nestedQuery(
                "bussiness_subject_id",
                QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                ScoreMode.None));
        should.minimumShouldMatch(1);
        boolQueryBuilder.must(should);

        NestedAggregationBuilder nestedAgg = AggregationBuilders
                .nested("nested_record", "record_info");

        TermsAggregationBuilder typeAgg = AggregationBuilders
                .terms("group_by_type")
                .field("record_info.record_type.keyword")
                .size(100);

        nestedAgg.subAggregation(typeAgg);

        NativeSearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .addAggregation(nestedAgg)
                .withMaxResults(0)
                .build();

        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(query, EsAppInfo.class);

        Aggregations aggregations = search.getAggregations() != null
                ? (Aggregations) search.getAggregations().aggregations()
                : null;

        if (aggregations != null) {
            ParsedNested nested = aggregations.get("nested_record");

            Terms terms = nested.getAggregations().get("group_by_type");

            for (Terms.Bucket bucket : terms.getBuckets()) {
                String recordType = bucket.getKeyAsString();
                resultList.add(recordType);
            }
        }
        resultMap.put("record",resultList);
        return resultMap;
    }

}
