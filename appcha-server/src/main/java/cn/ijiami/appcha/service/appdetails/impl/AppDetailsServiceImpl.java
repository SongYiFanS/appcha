package cn.ijiami.appcha.service.appdetails.impl;

import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.entity.armp.channel.ChannelInfo;
import cn.ijiami.appcha.entity.doris.AppChannelComment;
import cn.ijiami.appcha.mapper.doris.AppChannelCommentMapper;
import cn.ijiami.appcha.mapper.armp.channel.ChannelInfoMapper;
import cn.ijiami.appcha.service.appdetails.AppDetailsService;
import cn.ijiami.common.dto.appdetails.AppChannelDetailDto;
import cn.ijiami.common.dto.appdetails.AppChannelDto;
import cn.ijiami.common.dto.appdetails.EqualCompanyAppDto;
import cn.ijiami.common.vo.appdetails.AppChannelVo;
import cn.ijiami.common.vo.appdetails.EqualCompanyAppVo;
import cn.ijiami.common.vo.company.detail.CompanyInfoVo;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.PipelineAggregatorBuilders;
import org.elasticsearch.search.aggregations.bucket.filter.Filter;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.Nested;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.*;
import org.elasticsearch.search.aggregations.pipeline.BucketSortPipelineAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StopWatch;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert1;

/**
 * @author syf
 * @date 2026-3-2 11:57
 */

@Service
public class AppDetailsServiceImpl implements AppDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(AppDetailsServiceImpl.class);

    @Autowired
    private ChannelInfoMapper channelInfoMapper;

    @Autowired
    private AppChannelCommentMapper appChannelCommentMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    private final List<String> AUTH_CHANNEL_ID_LIST = Arrays.asList("36","4","65","60","1","2","3","14","26");

    private final HashMap<String,String> AUTH_CHANNEL_MAP = new HashMap<String,String>(){{
        put("36","华为");put("4","小米");put("65","VIVO");put("60","OPPO");put("1","应用宝");
        put("2","360");;put("3","豌豆荚");;put("14","百度");;put("26","魅族");
    }};

    @Override
    public Map<String,Object> channelInfo(AppChannelDto appChannelDto) throws IOException {
        StopWatch stopWatch=new StopWatch();
        stopWatch.start("channelInfo findEsAppById");
        Map<String,Object> resultMap = new HashMap<>();
        //根据应用id查询应用信息
        EsAppInfo esAppInfo = findEsAppById(appChannelDto.getAppId());
        stopWatch.stop();
        if (null == esAppInfo || null == esAppInfo.getChannelList()){
            return null;
        }
        stopWatch.start("channelInfo getChannelList");
        List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
        List<AppChannelVo> appChannelVoList = appChannelEntityList.stream()
                .map(appChannelEntity -> {
                    AppChannelVo appChannelVo = new AppChannelVo();
                    BeanUtils.copyProperties(appChannelEntity, appChannelVo);
                    return appChannelVo;
                })
                .collect(Collectors.toList());
        if ("2".equals(esAppInfo.getAppType())){
            //只保留苹果应用商店的数据
            appChannelVoList = appChannelVoList.stream()
                    .filter(appChannelVo -> "422".equals(appChannelVo.getChannelId()))
                    .collect(Collectors.toList());
            //如果ios数据存在多个应用商店，赋值说明
            if (appChannelEntityList.size() > 1){
                resultMap.put("explain","其他(共"+ (appChannelEntityList.size() - 1) +"个应用商店)");
            }
        }else if ("1".equals(esAppInfo.getAppType())){
            //安卓应用商店需要根据规则保留9个渠道数据，优先主流渠道，如果主流渠道不足9个，根据渠道权重补齐其他渠道数据
            //如果安卓数据存在多个应用商店，赋值说明
            if (appChannelEntityList.size() > 9){
                resultMap.put("explain","其他(共"+ (appChannelEntityList.size() - 9) +"个应用商店)");
            }
            //如果安卓主流渠道全部存在  就不用再去查询渠道权重
            Set<String> authSet = new HashSet<>(AUTH_CHANNEL_ID_LIST);
            Set<String> channelSet = appChannelEntityList.stream()
                    .map(AppChannelEntity::getChannelId)
                    .collect(Collectors.toSet());
            if (channelSet.containsAll(authSet)) {
                appChannelVoList.removeIf(e -> !authSet.contains(e.getChannelId()));
                appChannelVoList = buildChannelList(appChannelVoList);
            }else {
                appChannelVoList = buildChannelList(appChannelVoList);
                if (appChannelVoList.size() > 9) {
                    appChannelVoList = appChannelVoList.subList(0, 9);
                }
            }
        }
        stopWatch.stop();
        //获取应用包详情信息
        stopWatch.start("channelInfo getChannelDetails");
        getChannelDetails(esAppInfo.getId(),esAppInfo.getAppType(),appChannelVoList);
        stopWatch.stop();
        resultMap.put("appChannelVoList",appChannelVoList);
        logger.info("channelInfo，耗时：{}", stopWatch.prettyPrint());
        return resultMap;
    }

    @Override
    public Map<String,Object> channelInfoHomePage(AppChannelDto appChannelDto) throws IOException {
        Map<String,Object> resultMap = new HashMap<>();
        //根据应用id查询应用信息
        StopWatch stopWatch=new StopWatch();
        stopWatch.start("channelInfoHomePage findEsAppById");
        EsAppInfo esAppInfo = findEsAppById(appChannelDto.getAppId());
        stopWatch.stop();
        if (null == esAppInfo || null == esAppInfo.getChannelList()){
            return null;
        }
        stopWatch.start("channelInfoHomePage buildChannelList");
        List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
        List<AppChannelVo> appChannelVoList = appChannelEntityList.stream()
                .map(appChannelEntity -> {
                    AppChannelVo appChannelVo = new AppChannelVo();
                    BeanUtils.copyProperties(appChannelEntity, appChannelVo);
                    return appChannelVo;
                })
                .collect(Collectors.toList());
        if ("2".equals(esAppInfo.getAppType())){
            //只保留苹果应用商店的数据
            appChannelVoList = appChannelVoList.stream()
                    .filter(appChannelVo -> "422".equals(appChannelVo.getChannelId()))
                    .collect(Collectors.toList());
            //如果ios数据存在多个应用商店，赋值说明
            if (appChannelEntityList.size() > 1){
                resultMap.put("explain","其他(共"+ (appChannelEntityList.size() - 1) +"个应用商店)");
            }
        }else if ("1".equals(esAppInfo.getAppType())){
            //安卓应用商店需要根据规则保留9个渠道数据，优先主流渠道，如果主流渠道不足9个，根据渠道权重补齐其他渠道数据
            //如果安卓数据存在多个应用商店，赋值说明
            if (appChannelEntityList.size() > 9){
                resultMap.put("explain","其他(共"+ (appChannelEntityList.size() - 9) +"个应用商店)");
            }
            //如果安卓主流渠道全部存在  就不用再去查询渠道权重
            Set<String> authSet = new HashSet<>(AUTH_CHANNEL_ID_LIST);
            Set<String> channelSet = appChannelEntityList.stream()
                    .map(AppChannelEntity::getChannelId)
                    .collect(Collectors.toSet());
            if (channelSet.containsAll(authSet)) {
                appChannelVoList.removeIf(e -> !authSet.contains(e.getChannelId()));
                appChannelVoList = buildChannelList(appChannelVoList);
            }else {
                appChannelVoList = buildChannelList(appChannelVoList);
                if (appChannelVoList.size() > 9) {
                    appChannelVoList = appChannelVoList.subList(0, 9);
                }
            }
        }
        stopWatch.stop();
        //获取应用包详情信息
        stopWatch.start("channelInfoHomePage getChannelDetails");
        getChannelDetailsDetail(esAppInfo.getId(),esAppInfo.getAppType(),appChannelVoList,null,esAppInfo);
        stopWatch.stop();
        resultMap.put("appChannelVoList",appChannelVoList);
        logger.info("channelInfoHomePage--耗时{}",stopWatch.prettyPrint());
        return resultMap;
    }


    @Override
    public PageList<EqualCompanyAppVo> equalCompanyApp(EqualCompanyAppDto equalCompanyAppDto) throws IOException {
        PageList<EqualCompanyAppVo> resultPageList = new PageList<>();
        //根据应用id查询应用信息
        EsAppInfo esAppInfo = findEsAppById(equalCompanyAppDto.getAppId());
        if (esAppInfo == null){
            return resultPageList;
        }
        String companyId = null;
        if ("1".equals(equalCompanyAppDto.getType())){
            List<CompanyEntity> companyEntityList = esAppInfo.getDevelopSubjectId();
            if (null == companyEntityList){
                return resultPageList;
            }
            companyId = companyEntityList.get(0).getId();
        }else if ("2".equals(equalCompanyAppDto.getType())){
            List<CompanyEntity> companyEntityList = esAppInfo.getBussinessSubjectId();
            if (null == companyEntityList){
                return resultPageList;
            }
            companyId = companyEntityList.get(0).getId();
        }
        if (null == companyId){
            return resultPageList;
        }
        //组装分页参数
        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(equalCompanyAppDto.getPage());
        pageArgument.setRows(equalCompanyAppDto.getRows());

        List<EqualCompanyAppVo> resultList = new ArrayList<>();
        //查询企业下应用列表  根据应用名称分组分页查询
        PageList<EsAppInfo> pageList = findAppInfoByCompanyId(companyId,esAppInfo.getId(), esAppInfo.getAppType(), equalCompanyAppDto.getType(), pageArgument);
        List<EsAppInfo> esAppInfoList1 = pageList.getList();
        for (EsAppInfo appInfo : esAppInfoList1) {
            EqualCompanyAppVo vo = new EqualCompanyAppVo();
            vo.setId(appInfo.getId());
            vo.setName(appInfo.getName());
            vo.setAppType(appInfo.getAppType());
            vo.setLogoPath(appInfo.getLogoPath());
            vo.setAllChannelDownTotal(appInfo.getAllChannelDownTotal());
            vo.setLatestVersion(emptyToNull(appInfo.getLatestVersion()));
            //更新日期
            String latestPublishTime = dateFormatConvert1(appInfo.getLatestVersionLastPublishTime());
            vo.setLatestPublishTime(emptyToNull(latestPublishTime));
            //发布时间
            String firstPublishTime = dateFormatConvert1(appInfo.getFirstPublishTime());
            vo.setFirstPublishTime(emptyToNull(firstPublishTime));

            //组装 开发者/运营者信息
            List<CompanyEntity> companyEntityList = new ArrayList<>();
            if ("1".equals(equalCompanyAppDto.getType())){
                companyEntityList = esAppInfo.getDevelopSubjectId();
            }else if ("2".equals(equalCompanyAppDto.getType())){
                companyEntityList = esAppInfo.getBussinessSubjectId();
            }
            List<CompanyInfoVo> companyInfoVoList = companyEntityList.stream()
                    .map(companyEntity -> {
                        CompanyInfoVo companyInfoVo = new CompanyInfoVo();
                        companyInfoVo.setCompanyId(companyEntity.getId());
                        companyInfoVo.setCompanyName(companyEntity.getName());
                        return companyInfoVo;
                    })
                    .collect(Collectors.toList());
            vo.setCompanyInfoVoList(companyInfoVoList);

            //状态：存活或者停运（停运，应用下架或者应用在架但两年内没有更新；反之则为存活）
            if (null != appInfo.getLatestVersionLastPublishTime() && !"".equals(appInfo.getLatestVersionLastPublishTime())){
                if (isMoreThanTwoYears(appInfo.getLatestVersionLastPublishTime())){
                    vo.setStatus("0");
                }else {
                    vo.setStatus("1");
                }
            }else {
                vo.setStatus("--");
            }

            List<AppChannelEntity> appChannelEntityList = appInfo.getChannelList();
            if (null != appChannelEntityList){
                //只保留有效的渠道
                List<AppChannelVo> appChannelVoList = appChannelEntityList.stream()
                        .filter(e -> e.getChannelUrlStatus() != null
                                && ("2".equals(e.getChannelUrlStatus()) || "3".equals(e.getChannelUrlStatus())))
                        .map(appChannelEntity -> {
                            AppChannelVo appChannelVo = new AppChannelVo();
                            BeanUtils.copyProperties(appChannelEntity, appChannelVo);
                            return appChannelVo;
                        })
                        .collect(Collectors.toList());
                if ("2".equals(esAppInfo.getAppType())){
                    //只保留苹果应用商店的数据
                    appChannelVoList = appChannelVoList.stream()
                            .filter(appChannelVo -> "422".equals(appChannelVo.getChannelId()))
                            .collect(Collectors.toList());
                    vo.setChannelList(appChannelVoList);
                }else {
                    vo.setChannelList(buildChannelList(appChannelVoList));
                }
            }
            resultList.add(vo);
        }
        resultPageList.setList(resultList);
        resultPageList.setPageNum(pageList.getPageNum());
        resultPageList.setPageSize(pageList.getPageSize());
        resultPageList.setTotal(pageList.getTotal());
        resultPageList.setTotalPage(pageList.getTotalPage());
        return resultPageList;
    }

    @Override
    public PageList<AppChannelVo> channelList(AppChannelDto appChannelDto) throws IOException {
        PageList<AppChannelVo> resultPageList = new PageList<>();
        //组装分页参数
        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(appChannelDto.getPage());
        pageArgument.setRows(appChannelDto.getRows());
        //根据应用id查询应用信息
        EsAppInfo esAppInfo = findEsAppById(appChannelDto.getAppId());
        if (null == esAppInfo || null == esAppInfo.getChannelList()){
            return resultPageList;
        }
        List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
        //只保留有效的渠道
        List<AppChannelVo> appChannelVoList = appChannelEntityList.stream()
                .filter(e -> e.getChannelUrlStatus() != null
                        && ("2".equals(e.getChannelUrlStatus()) || "3".equals(e.getChannelUrlStatus())))
                .map(appChannelEntity -> {
                    AppChannelVo appChannelVo = new AppChannelVo();
                    BeanUtils.copyProperties(appChannelEntity, appChannelVo);
                    return appChannelVo;
                })
                .collect(Collectors.toList());
        if ("1".equals(esAppInfo.getAppType())){
            //安卓渠道  排序，组装
            appChannelVoList = buildChannelList(appChannelVoList);
        }else if ("2".equals(esAppInfo.getAppType())){
            //只保留苹果应用商店的数据
            appChannelVoList = appChannelVoList.stream()
                    .filter(appChannelVo -> "422".equals(appChannelVo.getChannelId()))
                    .collect(Collectors.toList());
        }
        //内存分页
        resultPageList.setTotal(appChannelVoList.size());
        resultPageList.setTotalPage((appChannelVoList.size() + pageArgument.getRows() - 1) / pageArgument.getRows());
        resultPageList.setPageNum(pageArgument.getPage());
        resultPageList.setPageSize(pageArgument.getRows());
        List<AppChannelVo> pageList = page(appChannelVoList,pageArgument.getPage(),pageArgument.getRows());
        for (AppChannelVo appChannelVo : pageList) {
            //获取渠道聚合信息
            Map<String, String> map = getChannelPublishTime(esAppInfo.getId(),appChannelVo.getChannelId());
            if (null != map.get("maxPublishTime")){
                appChannelVo.setLatestPublishTime(map.get("maxPublishTime"));
            }
            if (null != map.get("minPublishTime")){
                appChannelVo.setFirstPublishTime(map.get("minPublishTime"));
            }
        }
        resultPageList.setList(pageList);
        return resultPageList;
    }

    public Map<String, String> getChannelPublishTime(String appId, String channelId) throws IOException {
        SearchRequest searchRequest = new SearchRequest("zy_masp_package_index");

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(0);

        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_id.keyword", appId));

        sourceBuilder.query(boolQuery);

        NestedAggregationBuilder nestedAgg =
                AggregationBuilders.nested("channel_nested", "channel_list");

        FilterAggregationBuilder filterAgg =
                AggregationBuilders.filter(
                        "filter_channel",
                        QueryBuilders.termQuery("channel_list.channel_id.keyword", channelId)
                );

        MaxAggregationBuilder maxAgg =
                AggregationBuilders.max("max_publish_time")
                        .field("channel_list.publish_time");

        MinAggregationBuilder minAgg =
                AggregationBuilders.min("min_publish_time")
                        .field("channel_list.publish_time");

        filterAgg.subAggregation(maxAgg);
        filterAgg.subAggregation(minAgg);

        nestedAgg.subAggregation(filterAgg);

        sourceBuilder.aggregation(nestedAgg);

        searchRequest.source(sourceBuilder);

        SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        // 解析结果
        Map<String, String> result = new HashMap<>();

        Aggregations aggregations = response.getAggregations();

        Nested nested = aggregations.get("channel_nested");
        Filter filter = nested.getAggregations().get("filter_channel");

        Max max = filter.getAggregations().get("max_publish_time");
        Min min = filter.getAggregations().get("min_publish_time");

        double maxValue = max.getValue();
        double minValue = min.getValue();
        // 格式化为 yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                .withZone(ZoneId.of("Asia/Shanghai"));
        String maxDate = Double.isFinite(maxValue)
                ? formatter.format(Instant.ofEpochMilli((long) maxValue))
                : null;
        String minDate = Double.isFinite(minValue)
                ? formatter.format(Instant.ofEpochMilli((long) minValue))
                : null;
        result.put("maxPublishTime", maxDate);
        result.put("minPublishTime", minDate);
        return result;
    }

    private List<AppChannelVo> buildChannelList(List<AppChannelVo> appChannelVoList) {
        List<AppChannelVo> resultList = new ArrayList<>();
        //主流渠道排序规则
        Map<String, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < AUTH_CHANNEL_ID_LIST.size(); i++) {
            orderMap.put(AUTH_CHANNEL_ID_LIST.get(i), i);
        }
        List<AppChannelVo> authList = new ArrayList<>();
        List<AppChannelVo> otherList = new ArrayList<>();
        //拆分主流渠道和其他渠道
        for (AppChannelVo vo : appChannelVoList) {
            if (orderMap.containsKey(vo.getChannelId())) {
                vo.setChannelName(AUTH_CHANNEL_MAP.get(vo.getChannelId()));
                authList.add(vo);
            } else {
                otherList.add(vo);
            }
        }
        //主流渠道排序
        authList.sort(Comparator.comparingInt(vo -> orderMap.get(vo.getChannelId())));
        // 处理其他渠道
        if (!otherList.isEmpty()) {
            List<String> ids = otherList.stream()
                    .map(AppChannelVo::getChannelId)
                    .collect(Collectors.toList());
            // 根据渠道权重排序
            QueryWrapper<ChannelInfo> queryWrapper = new QueryWrapper<>();
            queryWrapper.in("id", ids);
            queryWrapper.orderByDesc("weight");
            List<ChannelInfo> channelInfoList = channelInfoMapper.selectList(queryWrapper);
            if (!channelInfoList.isEmpty()) {
                // 转map方便取下载量
                Map<String, AppChannelVo> appChannelMap = otherList.stream()
                        .collect(Collectors.toMap(AppChannelVo::getChannelId, Function.identity()));
                List<AppChannelVo> sortedOtherList = new ArrayList<>();
                for (ChannelInfo channelInfo : channelInfoList) {
                    AppChannelVo source = appChannelMap.get(channelInfo.getId());
                    if (source != null) {
                        AppChannelVo vo = new AppChannelVo();
                        vo.setChannelId(channelInfo.getId());
                        vo.setChannelName(channelInfo.getName());
                        // 下载量从原列表取
                        vo.setDownCount(source.getDownCount());
                        vo.setLatestVersion(source.getLatestVersion());
                        sortedOtherList.add(vo);
                    }
                }
                otherList = sortedOtherList;
            }
        }

        resultList.addAll(authList);
        resultList.addAll(otherList);
        return resultList;
    }

    private void getChannelDetails(String appId,String appType, List<AppChannelVo> appChannelVoList) throws IOException {
        for (AppChannelVo appChannelVo : appChannelVoList) {
            //查询最新版本渠道信息
            EsPackageInfo esPackageInfo = getLatestVersionPackageInfo(appId,appChannelVo.getChannelId());
            if (null != esPackageInfo){
                appChannelVo.setPackageSize(esPackageInfo.getPackageSize());
                appChannelVo.setPackageName(esPackageInfo.getPackageName());
                appChannelVo.setLatestVersion(esPackageInfo.getAppVersion());
            }
            //获取近一年更新次数
            appChannelVo.setUpdateNumber(getUpdateNumber(appId,appChannelVo.getChannelId()));
            //获取口碑评分
            QueryWrapper<AppChannelComment> appChannelCommentQueryWrapper = new QueryWrapper<>();
            appChannelCommentQueryWrapper.eq("armp_app_id", appId);
            appChannelCommentQueryWrapper.eq("channel_id", appChannelVo.getChannelId());
            appChannelCommentQueryWrapper.last(" limit 1");
            AppChannelComment appChannelComment = appChannelCommentMapper.selectOne(appChannelCommentQueryWrapper);
            if (null != appChannelComment){
                appChannelVo.setReputationScore(appChannelComment.getTotalCommentScoreStandard());
            }
            //获取渠道聚合信息
            Map<String, String> map = getChannelPublishTime(appId,appChannelVo.getChannelId());
            if (null != map.get("maxPublishTime")){
                appChannelVo.setLatestPublishTime(map.get("maxPublishTime"));
            }
            if (null != map.get("minPublishTime")){
                appChannelVo.setFirstPublishTime(map.get("minPublishTime"));
            }
            //其余字段赋值
            appChannelVo.setPrice("--");
            appChannelVo.setOperator("--");
            appChannelVo.setDeveloper("--");
        }
    }


    @Override
    public AppChannelVo channelInfoDetail(AppChannelDetailDto appChannelDetailDto) throws IOException {
        List<AppChannelVo> appChannelVoList=new ArrayList<>();
        AppChannelVo appChannelVo=new AppChannelVo();
        appChannelVo.setChannelId(appChannelDetailDto.getChannelId());
        appChannelVoList.add(appChannelVo);
        EsAppInfo esAppInfo = findEsAppById(appChannelDetailDto.getAppId());
        return getChannelDetailsDetail(appChannelDetailDto.getAppId(),null,appChannelVoList, appChannelDetailDto.getChannelId(),esAppInfo);
    }
    private AppChannelVo getChannelDetailsDetail(String appId, String appType, List<AppChannelVo> appChannelVoList, String targetChannelId,EsAppInfo esAppInfo) throws IOException {
        AppChannelVo appChannelVoResult = new AppChannelVo();
        if (StringUtils.isBlank(targetChannelId)&& !CollectionUtils.isEmpty(appChannelVoList)){
            targetChannelId=appChannelVoList.get(0).getChannelId();
        }
        StopWatch stopWatchFor=new StopWatch();
        for (AppChannelVo appChannelVo : appChannelVoList) {
            if (!appChannelVo.getChannelId().equals(targetChannelId)) {
                continue;
            }
            stopWatchFor.start("getChannelDetailsDetail--getLatestVersionPackageInfo");
            //查询最新版本渠道信息
            EsPackageInfo esPackageInfo = getLatestVersionPackageInfo(appId, appChannelVo.getChannelId());
            if (null != esPackageInfo) {
                appChannelVo.setPackageSize(esPackageInfo.getPackageSize());
                appChannelVo.setPackageName(esPackageInfo.getPackageName());
                appChannelVo.setLatestVersion(esPackageInfo.getAppVersion());
            }
            stopWatchFor.stop();
            stopWatchFor.start("getChannelDetailsDetail--获取口碑评分");
            if (Objects.isNull(appChannelVo.getDownCount())){
                //获取下载数量 渠道名称
                if (Objects.nonNull(esAppInfo)) {
                    //获取渠道信息
                    esAppInfo.getChannelList().stream().filter(channelInfo -> channelInfo.getChannelId().equals(appChannelVo.getChannelId())).findFirst().ifPresent(channelInfo -> {
                        appChannelVo.setDownCount(channelInfo.getDownCount());
                        appChannelVo.setChannelName(channelInfo.getChannelName());
                        if (AUTH_CHANNEL_MAP.containsKey(channelInfo.getChannelId())){
                            appChannelVo.setChannelName(AUTH_CHANNEL_MAP.get(channelInfo.getChannelId()));
                        }

                    });
                }
            }
            //获取近一年更新次数
            appChannelVo.setUpdateNumber(getUpdateNumber(appId,appChannelVo.getChannelId()));
            //获取口碑评分
            QueryWrapper<AppChannelComment> appChannelCommentQueryWrapper = new QueryWrapper<>();
            appChannelCommentQueryWrapper.eq("armp_app_id", appId);
            appChannelCommentQueryWrapper.eq("channel_id", appChannelVo.getChannelId());
            appChannelCommentQueryWrapper.last(" limit 1");
            AppChannelComment appChannelComment = appChannelCommentMapper.selectOne(appChannelCommentQueryWrapper);
            if (null != appChannelComment){
                appChannelVo.setReputationScore(appChannelComment.getTotalCommentScoreStandard());
            }
            stopWatchFor.stop();
            stopWatchFor.start("getChannelDetailsDetail--获取渠道聚合信息");
            //获取渠道聚合信息
            Map<String, String> map = getChannelPublishTime(appId,appChannelVo.getChannelId());
            if (null != map.get("maxPublishTime")){
                appChannelVo.setLatestPublishTime(map.get("maxPublishTime"));
            }
            if (null != map.get("minPublishTime")){
                appChannelVo.setFirstPublishTime(map.get("minPublishTime"));
            }
            //其余字段赋值
            appChannelVo.setPrice("--");
            appChannelVo.setOperator("--");
            appChannelVo.setDeveloper("--");
           BeanUtils.copyProperties(appChannelVo,appChannelVoResult);
            stopWatchFor.stop();
        }
        logger.info("getChannelDetailsDetail--循环{}",stopWatchFor.prettyPrint());
        return appChannelVoResult;
    }

    public EsPackageInfo getLatestVersionPackageInfo(String appId,String channelId,String appVersion) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", appId));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_version.keyword", appVersion));
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "channel_list",
                QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery("channel_list.channel_id", channelId)),
                ScoreMode.None
        ));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withSort(SortBuilders.fieldSort("publish_time").order(SortOrder.DESC))
                .withMaxResults(1)
                .withQuery(boolQueryBuilder).build();
        SearchHits<EsPackageInfo> search = elasticsearchRestTemplate.search(searchQuery, EsPackageInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public EsPackageInfo getLatestVersionPackageInfo(String appId,String channelId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", appId));
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "channel_list",
                QueryBuilders.boolQuery()
                        .must(QueryBuilders.termQuery("channel_list.channel_id", channelId)),
                ScoreMode.None
        ));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withSort(SortBuilders.fieldSort("publish_time").order(SortOrder.DESC))
                .withMaxResults(1)
                .withQuery(boolQueryBuilder).build();
        SearchHits<EsPackageInfo> search = elasticsearchRestTemplate.search(searchQuery, EsPackageInfo.class);
        if (search.hasSearchHits()) {
            return search.getSearchHits().get(0).getContent();
        }
        return null;
    }

    public Long getUpdateNumber(String appId,String channelId) throws IOException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id", appId));
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "channel_list",
                QueryBuilders.termQuery("channel_list.channel_id", channelId),
                ScoreMode.None
        ));
        boolQueryBuilder.must(QueryBuilders.nestedQuery(
                "channel_list",
                QueryBuilders.rangeQuery("channel_list.publish_time")
                        .gte("now-1y")
                        .lte("now"),
                ScoreMode.None
        ));

        TermsAggregationBuilder aggregationBuilder =
                AggregationBuilders.terms("group2").field("app_version.keyword");

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder()
                .query(boolQueryBuilder)
                .aggregation(aggregationBuilder)
                .size(0);

        SearchRequest searchRequest = new SearchRequest("zy_masp_package_index")
                .source(searchSourceBuilder);

        SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        Aggregations aggregations = search.getAggregations();
        Terms groupTerms = aggregations.get("group2");
        List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();

        if (versionList != null && !versionList.isEmpty()) {
            return (long) versionList.size();
        }
        return 0L;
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

    public PageList<EsAppInfo> findAppInfoByCompanyId(String companyId,String appId,String appType,String type, PageArgument pageArgument) throws IOException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));
        //排除当前应用
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("id.keyword", appId));
        if ("1".equals(type)) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery(
                    "develop_subject_id",
                    QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId),
                    ScoreMode.None));
        } else if ("2".equals(type)) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery(
                    "bussiness_subject_id",
                    QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId),
                    ScoreMode.None));
        }
        TermsAggregationBuilder groupByName = AggregationBuilders
                .terms("group_by_name")
                .field("name.keyword")
                .size(pageArgument.getPage() * pageArgument.getRows());
        TopHitsAggregationBuilder topHits = AggregationBuilders.topHits("top_record")
                .size(1)
                .sort("is_off_shelf", SortOrder.DESC)
                .sort("latest_publish_time", SortOrder.DESC)
                .sort("all_channel_down_total", SortOrder.DESC);
        groupByName.subAggregation(topHits);

        MaxAggregationBuilder maxTime = AggregationBuilders.max("max_time")
                .field("latest_version_last_publish_time");
        groupByName.subAggregation(maxTime);
        groupByName.order(BucketOrder.aggregation("max_time", false));

        int from = (pageArgument.getPage() - 1) * pageArgument.getRows();
        BucketSortPipelineAggregationBuilder bucketSort = PipelineAggregatorBuilders.bucketSort(
                        "bucket_pagination",
                        Collections.emptyList()
                ).from(from)
                .size(pageArgument.getRows());
        groupByName.subAggregation(bucketSort);

        CardinalityAggregationBuilder totalBucketsAgg = AggregationBuilders
                .cardinality("total_buckets")
                .field("name.keyword");

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.query(boolQueryBuilder);
        sourceBuilder.size(0);
        sourceBuilder.aggregation(groupByName);
        sourceBuilder.aggregation(totalBucketsAgg);

        SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
        searchRequest.source(sourceBuilder);
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        List<EsAppInfo> resultList = new ArrayList<>();
        ParsedTerms terms = searchResponse.getAggregations().get("group_by_name");
        for (Terms.Bucket bucket : terms.getBuckets()) {
            ParsedTopHits parsedTopHits = bucket.getAggregations().get("top_record");
            for (SearchHit hit : parsedTopHits.getHits().getHits()) {
                String json = hit.getSourceAsString();
                EsAppInfo esAppInfo = JSON.parseObject(json, EsAppInfo.class);
                resultList.add(esAppInfo);
            }
        }
        ParsedCardinality totalBuckets = searchResponse.getAggregations().get("total_buckets");
        long total = totalBuckets.getValue();
        PageList<EsAppInfo> esAppInfoPageList = new PageList<>();
        esAppInfoPageList.setTotal(total);
        esAppInfoPageList.setTotalPage((int) ((total + pageArgument.getRows() - 1) / pageArgument.getRows()));
        esAppInfoPageList.setPageNum(pageArgument.getPage());
        esAppInfoPageList.setPageSize(pageArgument.getRows());
        esAppInfoPageList.setList(resultList);
        return esAppInfoPageList;
    }

    public static boolean isMoreThanTwoYears(String timeStr) {
        ZoneId zone = ZoneId.of("Asia/Shanghai");
        return Instant.parse(timeStr)
                .atZone(zone)
                .isBefore(ZonedDateTime.now(zone).minusYears(2));
    }

    public static <T> List<T> page(List<T> list, int page, int row) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        int total = list.size();
        int fromIndex = (page - 1) * row;
        if (fromIndex >= total) {
            return Collections.emptyList();
        }
        int toIndex = Math.min(fromIndex + row, total);
        return list.subList(fromIndex, toIndex);
    }

    private String emptyToNull(String str) {
        return (str == null || str.trim().isEmpty()) ? null : str;
    }

}
