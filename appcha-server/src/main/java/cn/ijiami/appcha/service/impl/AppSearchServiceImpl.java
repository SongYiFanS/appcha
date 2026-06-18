package cn.ijiami.appcha.service.impl;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert;
import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert1;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cn.hutool.core.map.MapUtil;
import cn.ijiami.appcha.entity.*;
import cn.ijiami.appcha.entity.armp.AppCrossPlatformRelation;
import cn.ijiami.appcha.entity.armp.BulletinApp;
import cn.ijiami.appcha.entity.armp.category.CategoryNew;
import cn.ijiami.appcha.entity.doris.IndustryMonthNumberAssets;
import cn.ijiami.appcha.mapper.*;
import cn.ijiami.appcha.mapper.armp.AppCrossPlatformRelationMapper;
import cn.ijiami.appcha.mapper.armp.BulletinAppMapper;
import cn.ijiami.appcha.mapper.armp.category.CategoryNewMapper;
import cn.ijiami.appcha.mapper.doris.AppMonthNumberAssetsLifetimeMapper;
import cn.ijiami.appcha.mapper.doris.IndustryMonthNumberAssetsMapper;
import cn.ijiami.appcha.service.*;
import cn.ijiami.appcha.util.EsUtil;
import cn.ijiami.common.search.*;
import cn.ijiami.common.vo.*;
import com.google.common.base.Splitter;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.client.core.CountRequest;
import org.elasticsearch.client.core.CountResponse;
import org.elasticsearch.common.text.Text;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.CardinalityAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.MaxAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Sum;
import org.elasticsearch.search.aggregations.metrics.SumAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.TopHitsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;
import org.elasticsearch.search.fetch.subphase.highlight.HighlightField;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.constant.RedisStrConstant;
import cn.ijiami.appcha.constant.StrConstant;
import cn.ijiami.appcha.entity.statistics.AppEveMonthIndexInfo;
import cn.ijiami.appcha.entity.statistics.CompanyAppIndustryEntity;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.service.EsCommonQueryService;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.IAppSearchService;
import cn.ijiami.appcha.service.ICompanyDownsideService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.service.ICompanySearchService;
import cn.ijiami.appcha.service.IComplaintDownsideService;
import cn.ijiami.appcha.service.IEsCompanyDetailService;
import cn.ijiami.appcha.service.IPackageSearchService;
import cn.ijiami.appcha.service.IPoliceDownsideService;
import cn.ijiami.appcha.util.CalculateUtils;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.MonthUtil;
import cn.ijiami.common.dto.AppSearchDto;
import cn.ijiami.common.dto.BrandExposureDto;
import cn.ijiami.common.dto.ChannelCoverRateDto;
import cn.ijiami.common.dto.CompanyAppDto;
import cn.ijiami.common.dto.IndustryDiversityDto;
import cn.ijiami.common.dto.PlatformPenetrateRatioDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.vo.influence.MonthAggregationData;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.CardinalityAggregation;
import io.searchbox.core.search.aggregation.FilterAggregation;
import io.searchbox.core.search.aggregation.MaxAggregation;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.ScriptedMetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TopHitsAggregation;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * app查询
 */
@Slf4j
@Service
public class AppSearchServiceImpl extends EsBaseServiceImpl<EsAppInfo> implements IAppSearchService {
    private static final Logger logger = LoggerFactory.getLogger(AppSearchServiceImpl.class);

    @Autowired
    private IPackageSearchService packageSearchService;
    @Autowired
    private PackageIosMapper packageIosMapper;
    @Autowired
    private IComplaintDownsideService complaintDownsideService;
    @Autowired
    private IPoliceDownsideService policeDownsideService;
    @Autowired
    private ICompanyDownsideService companyDownsideService;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private BulletinAppMapper bulletinAppMapper;
    @Autowired
    private IEsCompanyDetailService iEsCompanyDetailService;

    @Autowired
    private ICompanySearchService companySearchService;

    @Autowired
    private IElasticSearchDao elasticSearchDao;

    @Autowired
    private IndustryMonthNumberAssetsMapper industryMonthNumberAssetsMapper;

    @Autowired
    private AppMonthNumberAssetsLifetimeMapper appMonthNumberAssetsLifetimeMapper;

    @Autowired
    private CompanyIndustryMonthAssetsMapper companyIndustryMonthAssetsMapper;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private IAppLifeIndexService iAppLifeIndexService;

    @Autowired
    private EsCommonQueryService esCommonQueryService;

    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;

    @Autowired
    private CategoryNewMapper categoryNewMapper;

    @Autowired
    private AppCrossPlatformRelationMapper appCrossPlatformRelationMapper;

    @Autowired
    private EsUtil esUtil;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private String[] FIELDS = {"id", "app_type", "all_channel_down_total", "is_off_shelf", "latest_version_last_publish_time", "logo_path", "status", "function_category_list", "package_language", "name", "latest_version", "introduction", "develop_subject_id", "bussiness_subject_id", "version_count", "latest_publish_time", "account_original_id"};

    private static final String AGGSNAME = "group2";

    private static final String ANDROID = "1";

    private static final String IOS = "2";

    private final List<String> channelList = Arrays.asList("36", "63", "4", "647", "65", "60", "26", "1", "14", "355", "3");

    @Value("${max.download:999900000000}")
    private Long maxDownload;
    @Value("${max.publish:99999}")
    private Integer maxPublish;
    @Value("${max.person:9999999}")
    private Integer maxPerson;
    @Resource
    IDigitalAssetService iDigitalAssetService;

    @Override
    public PageList<AppSearchVo> list(SearchSourceBuilder sourceBuilder, AppSearchDto appSearchDto) throws Exception{
        PageList<AppSearchVo> newPageList = new PageList<>();

        SearchRequest searchRequest = new SearchRequest();
        // 设置request要搜索的索引和类型
        searchRequest.indices("zy_masp_app_index");
        // 设置SearchSourceBuilder查询属性
        searchRequest.source(sourceBuilder);
        sourceBuilder.trackTotalHits(true);
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

        HighlightBuilder highlighter = sourceBuilder.highlighter();

        List<HighlightBuilder.Field> fields = highlighter.fields();
        List<EsAppInfo> results = this.build(searchResponse, fields, EsAppInfo.class);
        org.elasticsearch.search.SearchHits hits = searchResponse.getHits();
        long total = hits.getTotalHits().value;

        PageList<EsAppInfo> pageList = new PageList<>();
        pageList.setTotal(total);
        pageList.setTotalPage((total + (long) appSearchDto.getRows() - 1L) / (long) appSearchDto.getRows());
        pageList.setList(results);

        if (pageList.getTotal() != 0) {
            List<EsAppInfo> esAppInfoList = pageList.getList();
            List<AppSearchVo> appSearchVoList = new ArrayList<>();
            for(EsAppInfo esAppInfo : esAppInfoList){
                AppSearchVo appSearchVo = new AppSearchVo();
                appSearchVo.setId(esAppInfo.getId());
                appSearchVo.setAppType(esAppInfo.getAppType());
                appSearchVo.setLogoPath(esAppInfo.getLogoPath());
                appSearchVo.setName(esAppInfo.getName());
                appSearchVo.setIntroduction(esAppInfo.getIntroduction());
                appSearchVo.setAllChannelDownTotal(esAppInfo.getAllChannelDownTotal());
                if (!CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId())) {
                    appSearchVo.setDevelopCompanyList(esAppInfo.getDevelopSubjectId().stream().map(entity -> {
                        CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                        BeanUtils.copyProperties(entity, companyEntityInfo);
                        return companyEntityInfo;
                    }).collect(Collectors.toList()));
                }
                if (!CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId())) {
                    appSearchVo.setBusinessCompanyList(esAppInfo.getBussinessSubjectId().stream().map(entity -> {
                        CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                        BeanUtils.copyProperties(entity, companyEntityInfo);
                        return companyEntityInfo;
                    }).collect(Collectors.toList()));
                }
                if(!CollectionUtils.isEmpty(esAppInfo.getCategoryList())){
                    CategoryEntity categoryEntity = esAppInfo.getCategoryList().get(0);
                    Map<String,String> categoryMap = new HashMap<>();
                    categoryMap.put("id",categoryEntity.getId());
                    categoryMap.put("name",categoryEntity.getName());
                    appSearchVo.setCategory(categoryMap);
                }
                appSearchVo.setModifyTime(dateFormatConvert1(esAppInfo.getModifyTime()));
                appSearchVo.setStatus(esAppInfo.getIsOffShelf());
                appSearchVoList.add(appSearchVo);
            }
            newPageList.setTotal(pageList.getTotal());
            newPageList.setTotalPage(pageList.getTotalPage());
            newPageList.setPageNum(appSearchDto.getPage());
            newPageList.setPageSize(appSearchDto.getRows());
            newPageList.setTotal(pageList.getTotal());
            newPageList.setList(appSearchVoList);
        }
        return newPageList;
    }

    @Override
    public Long searchCount(SearchSourceBuilder sourceBuilder) throws Exception {
        CountRequest countRequest = new CountRequest();
        // 设置request要搜索的索引和类型
        countRequest.indices("zy_masp_app_index");
        countRequest.source(sourceBuilder);
        CountResponse countResponse = restHighLevelClient.count(countRequest, RequestOptions.DEFAULT);
        return countResponse.getCount();
    }

    private <T> List<T> build(SearchResponse searchResponse, List<HighlightBuilder.Field> fields, Class<T> clazz) {
        List<T> results = Lists.newArrayList();
        List<Map<String, Object>> list = Lists.newArrayList();
        for (org.elasticsearch.search.SearchHit hit : searchResponse.getHits().getHits()) {
            //原来的结果
            Map<String, Object> sourceAsMap = hit.getSourceAsMap();
            sourceAsMap.put("id", hit.getId());
            //解析高亮的字段
            //获取高亮字段
            Map<String, HighlightField> highlightFields = hit.getHighlightFields();
            for (HighlightBuilder.Field field : fields) {
                String fieldName = field.name();
                HighlightField content = highlightFields.get(fieldName);
                //将原来的字段替换为高亮字段即可
                if (content != null) {
                    String key = content.getName();
                    Text[] fragments = content.fragments();
                    if (key.contains(".")) {
                        String[] lastKeyArray = key.split("\\.");
                        List objs = Lists.newArrayList();
                        for (Text text : fragments) {
                            String text1 = text.string().replace("<span style='color:red'>", "").replace("</span>", "");

                            //处理list,类似(xx_list.xx_name)
                            List sources = (List) sourceAsMap.get(lastKeyArray[0]);
                            if (sources != null && sources.size() > 0) {
                                for (Object source : sources) {
                                    Map map = (Map) source;

                                    if (map.get(lastKeyArray[1]).equals(text1)) {
                                        map.put(lastKeyArray[1], text.string());
                                        objs.add(map);
                                        break;
                                    }
                                }
                            }
                        }
                        //替换成高亮显示的值
                        sourceAsMap.put(lastKeyArray[0], objs);
                    } else {
                        for (Text text : fragments) {
                            //替换成高亮显示的值
                            sourceAsMap.put(key, text.string());
                        }
                    }
                }
            }
            //转成驼峰
            sourceAsMap = MapUtil.toCamelCaseMap(sourceAsMap);
            list.add(sourceAsMap);
        }
        //转成需要的对象
        for (Map<String, Object> map : list) {
            T t = JSON.parseObject(JSON.toJSONString(map), clazz);
            results.add(t);
        }
        return results;
    }


    @Override
    public AppInfoDetail findAppInfo(String id) throws Exception {
        EsAppInfo appInfo = new EsAppInfo();
        appInfo.setId(id);

        EsAppInfo esAppInfo = super.getById(appInfo,EsAppInfo.class);
        if(esAppInfo == null){
            return null;
        }
        AppInfoDetail appInfoDetail = new AppInfoDetail();
        appInfoDetail.setAppType(esAppInfo.getAppType());
        appInfoDetail.setLogoPath(esAppInfo.getLogoPath());
        appInfoDetail.setName(esAppInfo.getName());
        appInfoDetail.setIntroduction(esAppInfo.getIntroduction());
        appInfoDetail.setStatus(esAppInfo.getIsOffShelf());
        appInfoDetail.setAllChannelDownTotal(esAppInfo.getAllChannelDownTotal());
        if(!CollectionUtils.isEmpty(esAppInfo.getChannelList())){
            appInfoDetail.setChannelCount(esAppInfo.getChannelList().size());
        }
        if (!CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId())) {
            appInfoDetail.setDevelopCompanyList(esAppInfo.getDevelopSubjectId().stream().map(entity -> {
                CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                BeanUtils.copyProperties(entity, companyEntityInfo);
                return companyEntityInfo;
            }).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId())) {
            appInfoDetail.setBusinessCompanyList(esAppInfo.getBussinessSubjectId().stream().map(entity -> {
                CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                BeanUtils.copyProperties(entity, companyEntityInfo);
                return companyEntityInfo;
            }).collect(Collectors.toList()));
        }
        if(!CollectionUtils.isEmpty(esAppInfo.getCategoryList())){
            CategoryEntity categoryEntity = esAppInfo.getCategoryList().get(0);
            Map<String,String> categoryMap = new HashMap<>();
            categoryMap.put("id",categoryEntity.getId());
            CategoryNew categoryNew = categoryNewMapper.selectById(categoryEntity.getId());
            if(StringUtils.isNotEmpty(categoryNew.getCategoryFirstName())){
                categoryMap.put("name",categoryNew.getCategoryFirstName() + "/" +categoryEntity.getName());
            }else {
                categoryMap.put("name",categoryEntity.getName());
            }
            appInfoDetail.setCategory(categoryMap);
        }
        if (esAppInfo.getAppType().equals(ANDROID)) {
            //查询应用是否包含主流渠道
            List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
            if(!CollectionUtils.isEmpty(appChannelEntityList)){
                List<String> authChannelList = appChannelEntityList.stream().filter(appChannelEntity -> channelList.contains(appChannelEntity.getChannelId())).map(appChannelEntity -> appChannelEntity.getChannelId()).collect(Collectors.toList());
                if(!CollectionUtils.isEmpty(authChannelList)){
                    Map<String,String> firstMap = selectAppPublishTime(esAppInfo,true,authChannelList);
                    if(firstMap != null){
                        appInfoDetail.setStartPublishTime(firstMap.get("time"));
                        appInfoDetail.setStartPublishChannel(firstMap.get("channel"));
                    }
                    Map<String,String> endMap = selectAppPublishTime(esAppInfo,false,authChannelList);
                    if(endMap != null){
                        appInfoDetail.setLastPublishTime(endMap.get("time"));
                        appInfoDetail.setLastPublishChannel(endMap.get("channel"));
                    }
                }else {
                    Map<String,String> firstMap = selectAppPublishTime(esAppInfo,true,null);
                    if(firstMap != null){
                        appInfoDetail.setStartPublishTime(firstMap.get("time"));
                        appInfoDetail.setStartPublishChannel(firstMap.get("channel"));
                    }
                    Map<String,String> endMap = selectAppPublishTime(esAppInfo,false,null);
                    if(endMap != null){
                        appInfoDetail.setLastPublishTime(endMap.get("time"));
                        appInfoDetail.setLastPublishChannel(endMap.get("channel"));
                    }
                }
            }
        }else if (esAppInfo.getAppType().equals(IOS)) {
            Map<String,String> firstMap = selectAppPublishTime(esAppInfo,true,Arrays.asList("422"));
            if(firstMap != null){
                appInfoDetail.setStartPublishTime(firstMap.get("time"));
                appInfoDetail.setStartPublishChannel(firstMap.get("channel"));
            }
            Map<String,String> endMap = selectAppPublishTime(esAppInfo,false,Arrays.asList("422"));
            if(endMap != null){
                appInfoDetail.setLastPublishTime(endMap.get("time"));
                appInfoDetail.setLastPublishChannel(endMap.get("channel"));
            }
        }
        if (!CollectionUtils.isEmpty(esAppInfo.getBussinessSubjectId())) {
            List<String> ids = esAppInfo.getBussinessSubjectId().stream().map(entity -> entity.getId()).collect(Collectors.toList());
            String[] fields = {"id","area_list_info"};
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termsQuery("_id", ids));
            boolQueryBuilder.must(QueryBuilders.nestedQuery("area_list_info",QueryBuilders.existsQuery("area_list_info.id"),ScoreMode.None));
            NativeSearchQuery searchQuery= new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder)
                    .withSourceFilter(new FetchSourceFilter(fields, null))
                    .build();
            SearchHits<EsCompanyInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
            if(searchHits.hasSearchHits()){
                List<EsCompanyInfo> esCompanyInfoList = searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
                for(EsCompanyInfo esCompanyInfo : esCompanyInfoList){
                    appInfoDetail.setArea(esCompanyInfo.getAreaListInfo().get(0).getCityName() + "-" + esCompanyInfo.getAreaListInfo().get(0).getCountyName());
                    break;
                }
            }
        }else if(!CollectionUtils.isEmpty(esAppInfo.getDevelopSubjectId())){
            List<String> ids = esAppInfo.getDevelopSubjectId().stream().map(entity -> entity.getId()).collect(Collectors.toList());
            String[] fields = {"id","area_list_info"};
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termsQuery("_id", ids));
            boolQueryBuilder.must(QueryBuilders.nestedQuery("area_list_info",QueryBuilders.existsQuery("area_list_info.id"),ScoreMode.None));
            NativeSearchQuery searchQuery= new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder)
                    .withSourceFilter(new FetchSourceFilter(fields, null))
                    .build();
            SearchHits<EsCompanyInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
            if(searchHits.hasSearchHits()){
                List<EsCompanyInfo> esCompanyInfoList = searchHits.stream().map(SearchHit::getContent).collect(Collectors.toList());
                for(EsCompanyInfo esCompanyInfo : esCompanyInfoList){
                    appInfoDetail.setArea(esCompanyInfo.getAreaListInfo().get(0).getCityName() + "-" + esCompanyInfo.getAreaListInfo().get(0).getCountyName());
                    break;
                }
            }
        }
        String version = selectExistDetectionVersion(esAppInfo.getAppId());
        Set<String> appSdk = new HashSet<>();
        if(version != null){
            if (esAppInfo.getAppType().equals(ANDROID)) {
                BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
                packageBool.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                packageBool.must(QueryBuilders.termQuery("app_version", version));
                packageBool.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));

                NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                        .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_list"}, null)).withPageable(PageRequest.of(0, 1)).build();

                SearchHits<EsPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsPackageInfo.class);
                if (searchHits.hasSearchHits()) {
                    EsPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
                    appSdk.addAll(esAppPackageInfo.getSdkList().stream().map(sdkEntity -> sdkEntity.getPackageName()).collect(Collectors.toList()));

                    BoolQueryBuilder privacyBool = QueryBuilders.boolQuery();
                    privacyBool.must(QueryBuilders.termQuery("_id", esAppPackageInfo.getId()));
                    privacyBool.must(QueryBuilders.nestedQuery("sdk_info", QueryBuilders.existsQuery("sdk_info.id"), ScoreMode.None));
                    NativeSearchQuery privacyQuery = new NativeSearchQueryBuilder()
                            .withQuery(privacyBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_info.package_names"}, null)).build();

                    SearchHits<EsPrivaryDetectionInfo> privacySearchHits = elasticsearchRestTemplate.search(privacyQuery, EsPrivaryDetectionInfo.class);
                    if (privacySearchHits.hasSearchHits()) {
                        EsPrivaryDetectionInfo esPrivaryDetectionInfo = privacySearchHits.getSearchHit(0).getContent();
                        for (SdkInfo sdkInfo : esPrivaryDetectionInfo.getSdkInfo()) {
                            if (!StrConstant.STR_SUSPECTED_SDK_CN.equals(sdkInfo.getTypeName()) && !CollectionUtils.isEmpty(sdkInfo.getPackageNames())) {
                                appSdk.addAll(sdkInfo.getPackageNames());
                            }
                        }
                    } else {
                        //隐私检测按包名、签名找检测时间最近的
                        BoolQueryBuilder allPrivacyBool = QueryBuilders.boolQuery();
                        allPrivacyBool.must(QueryBuilders.termQuery("package_name", esAppInfo.getPackageName()));
                        allPrivacyBool.must(QueryBuilders.termQuery("sign_md5", esAppInfo.getCertMd5()));
                        allPrivacyBool.must(QueryBuilders.nestedQuery("sdk_info", QueryBuilders.existsQuery("sdk_info.id"), ScoreMode.None));
                        SortBuilder builder = new FieldSortBuilder("last_detection_time");
                        builder.order(SortOrder.DESC);

                        NativeSearchQuery allPrivacyQuery = new NativeSearchQueryBuilder()
                                .withQuery(allPrivacyBool).withSourceFilter(new FetchSourceFilter(new String[]{"sdk_info.package_names"}, null)).withPageable(PageRequest.of(0, 1)).withSort(builder).build();
                        SearchHits<EsPrivaryDetectionInfo> priSearchHits = elasticsearchRestTemplate.search(allPrivacyQuery, EsPrivaryDetectionInfo.class);
                        if (priSearchHits.hasSearchHits()) {
                            EsPrivaryDetectionInfo esPrivaryDetectionInfo = priSearchHits.getSearchHit(0).getContent();
                            for (SdkInfo sdkInfo : esPrivaryDetectionInfo.getSdkInfo()) {
                                if (!StrConstant.STR_SUSPECTED_SDK_CN.equals(sdkInfo.getTypeName()) && !CollectionUtils.isEmpty(sdkInfo.getPackageNames())) {
                                    appSdk.addAll(sdkInfo.getPackageNames());
                                }
                            }
                        }
                    }
                }
            }else if (esAppInfo.getAppType().equals(IOS)) {
                //ios只有安全检测
                BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
                packageBool.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                packageBool.must(QueryBuilders.termQuery("app_version", version));
                packageBool.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));

                NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                        .withQuery(packageBool).withSourceFilter(new FetchSourceFilter(new String[]{"id", "sdk_list"}, null)).withPageable(PageRequest.of(0, 1)).build();

                SearchHits<EsPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsPackageInfo.class);
                if (searchHits.hasSearchHits()) {
                    EsPackageInfo esAppPackageInfo = searchHits.getSearchHit(0).getContent();
                    appSdk.addAll(esAppPackageInfo.getSdkList().stream().map(sdkEntity -> sdkEntity.getPackageName()).collect(Collectors.toList()));
                }
            }
        }
        appInfoDetail.setSdkCount(appSdk.size());
        //查询应用关联关系
        QueryWrapper<AppCrossPlatformRelation> appCrossPlatformRelationQueryWrapper = new QueryWrapper<>();
        if (ANDROID.equals(esAppInfo.getAppType())){
            appCrossPlatformRelationQueryWrapper.eq("android_app_id",esAppInfo.getId());
        }else if (IOS.equals(esAppInfo.getAppType())){
            appCrossPlatformRelationQueryWrapper.eq("ios_app_id",esAppInfo.getId());
        }
        AppCrossPlatformRelation appCrossPlatformRelation = appCrossPlatformRelationMapper.selectOne(appCrossPlatformRelationQueryWrapper);
        if (null != appCrossPlatformRelation){
            if (ANDROID.equals(esAppInfo.getAppType())){
                appInfoDetail.setRelationAppId(appCrossPlatformRelation.getIosAppId());
            }else if (IOS.equals(esAppInfo.getAppType())){
                appInfoDetail.setRelationAppId(appCrossPlatformRelation.getAndroidAppId());
            }
        }
        return appInfoDetail;
    }

    @Override
    public EsAppInfo findAppBasicInfo(String id) {
        EsAppInfo appInfo = new EsAppInfo();
        appInfo.setId(id);
        try {
            return super.getById(appInfo, EsAppInfo.class);
        } catch (ServiceException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<EsAppInfo> findAppBasicInfoBatch(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Collections.emptyList();
        }
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("_id", ids));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        SearchHits<EsAppInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!searchHits.hasSearchHits()) {
            return Collections.emptyList();
        }
        return searchHits.stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }


    /**
     * 查询渠道下有检测结果的版本号
     *
     * @param appId
     * @throws IOException
     */
    private String selectExistDetectionVersion(String appId) throws IOException {
        BoolQueryBuilder versionQuery = QueryBuilders.boolQuery();
        versionQuery.must(QueryBuilders.termQuery("app_id.keyword", appId));
        versionQuery.must(QueryBuilders.nestedQuery("sdk_list", QueryBuilders.existsQuery("sdk_list.package_name"), ScoreMode.None));
        TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(AGGSNAME).field("app_version.keyword");
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(versionQuery).aggregation(aggregationBuilder).size(0);
        SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
        SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
        Aggregations aggregations = search.getAggregations();
        Terms groupTerms = aggregations.get(AGGSNAME);
        List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
        if (versionList.size() > 0) {
            List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
            versions.sort((x1, x2) -> {
                String version1 = x1 != null ? x1.replace("V", "").replaceAll("\\u00A0", "") : "";
                String version2 = x2 != null ? x2.replace("V", "").replaceAll("\\u00A0", "") : "";
                return compare(version2, version1);
            });
            return versions.get(0);
        }
        return null;
    }

    /**
     * 对比两值大小
     *
     * @param v1
     * @param v2
     * @return
     */
    public static int compare(String v1, String v2) {
        List<String> v1List = new ArrayList<>(Splitter.on(".").splitToList(v1));
        List<String> v2List = new ArrayList<>(Splitter.on(".").splitToList(v2));
        long v1Sum = 0, v2Sum = 0;
        int v1Size = v1List.size(), v2Size = v2List.size();
        int size = Math.max(v1Size, v2Size);

        for (int i = 0; i < size; i++) {
            if (i < v1Size) {
                String string = v1List.get(i);
                v1Sum = getCharSum(string);
            }
            if (i < v2Size) {
                String string = v2List.get(i);
                v2Sum = getCharSum(string);
            }
            if (v1Sum < v2Sum) {
                return -1;
            } else if (v1Sum > v2Sum) {
                return 1;
            } else {
                v1Sum = 0;
                v2Sum = 0;
            }
        }
        return 0;
    }

    private static int getCharSum(String str) {
        int length = str.length(), sum = 0;
        char c = '0';
        for (int i = 0; i < length; i++) {
            c = str.charAt(i);
            if (c >= '0' && c <= '9') {
                sum = sum * 10 + (c - '0');//c-‘0’表示两者的ASCLL差值
            }
        }
        return sum;
    }

    /**
     * 计算所有渠道最早或最晚发布日期
     *
     * @param esAppInfo
     * @param flag
     * @return
     */
    public Map<String,String> selectAppPublishTime(EsAppInfo esAppInfo, Boolean flag,List<String> authChannelList) {
        Map<String,String> map = new HashMap<>();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("app_id.keyword", esAppInfo.getId()));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.existsQuery("channel_list.publish_time"), ScoreMode.None));
        if(!CollectionUtils.isEmpty(authChannelList)){
            boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list",QueryBuilders.termsQuery("channel_list.channel_id",authChannelList),ScoreMode.None));
        }
        NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "channel_list");
        if(!CollectionUtils.isEmpty(authChannelList)){
            FilterAggregationBuilder filterAggs = AggregationBuilders.filter(AGGSNAME, QueryBuilders.termsQuery("channel_list.channel_id", authChannelList));
            TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.publish_time").size(3).order(BucketOrder.key(flag));
            TermsAggregationBuilder field2Aggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.channel_name.keyword");
            fieldAggs.subAggregation(field2Aggs);
            filterAggs.subAggregation(fieldAggs);
            nestAggs.subAggregation(filterAggs);
        }else {
            TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.publish_time").size(3).order(BucketOrder.key(flag));
            TermsAggregationBuilder field2Aggs = AggregationBuilders.terms(AGGSNAME).field("channel_list.channel_name.keyword");
            fieldAggs.subAggregation(field2Aggs);
            nestAggs.subAggregation(fieldAggs);
        }
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(nestAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search("zy_masp_package_index", "_doc", searchSourceBuilder.toString());
        MetricAggregation aggregations = searchResult.getAggregations();
        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);

        TermsAggregation termsAggregation;
        if(!CollectionUtils.isEmpty(authChannelList)){
            FilterAggregation filterAggregation = scriptedMetricAggregation.getFilterAggregation(AGGSNAME);
            termsAggregation = filterAggregation.getTermsAggregation(AGGSNAME);
        }else{
            termsAggregation = scriptedMetricAggregation.getTermsAggregation(AGGSNAME);
        }
        List<TermsAggregation.Entry> buckets = termsAggregation.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
                String time = temp.getKeyAsString();
                time = time.substring(0, time.indexOf("T"));
                LocalDate targetDate = LocalDate.parse(time, DateTimeFormatter.ISO_DATE);
                LocalDate current = LocalDate.now();
                //由于历史bug导致的脏数据，这里排除2008年前的发布时间
                if (targetDate.isBefore(LocalDate.of(2008, 1, 1)) ) {
                    continue;
                }
                if(targetDate.isAfter(current)){
                    continue;
                }
                map.put("time", temp.getKeyAsString().split("T")[0]);
                TermsAggregation termsAggregation2 = temp.getTermsAggregation(AGGSNAME);
                List<TermsAggregation.Entry> buckets1 = termsAggregation2.getBuckets();
                if (buckets1.size() > 0) {
                    TermsAggregation.Entry buckets2 = buckets1.get(0);
                    map.put("channel", buckets2.getKey());
                }
                return map;
            }
        }
        return null;
    }

    /**
     * 构建返回值
     *
     * @param esAppInfoVo
     */
    private void buildEsAppInfoVo(EsAppInfoVo esAppInfoVo, String appId) throws Exception {
        BoolQueryBuilder packageQuery = QueryBuilders.boolQuery();
        packageQuery.must(QueryBuilders.termsQuery("_id", appId));
        NativeSearchQuery androidQuery = new NativeSearchQueryBuilder().withQuery(packageQuery).withSourceFilter(new FetchSourceFilter(FIELDS, null)).build();
        EsAppInfo androidEsAppInfo = super.queryForObject(androidQuery, EsAppInfo.class);
        EsAppInfoVo.AndroidIosSearch androidSearch = esAppInfoVo.new AndroidIosSearch();
        androidSearch.setAppType("1");
        androidSearch.setLatestPublishTime(dateFormatConvert(androidEsAppInfo.getLatestPublishTime()));
        androidSearch.setVersionCount(androidEsAppInfo.getVersionCount());
        androidSearch.setLatestVersion(androidEsAppInfo.getLatestVersion());
        androidSearch.setId(androidEsAppInfo.getId());
        esAppInfoVo.setAndroidSearch(androidSearch);
        Calendar packDate = DateUtils.packDate(2, "year");
        esAppInfoVo.setStatus(setAppStatus(androidEsAppInfo, packDate));
        esAppInfoVo.setLogoPath(androidEsAppInfo.getLogoPath());
        if (androidEsAppInfo.getAllChannelDownTotal() != null) {
            esAppInfoVo.setAllChannelDownTotal(androidEsAppInfo.getAllChannelDownTotal());
        } else {
            esAppInfoVo.setAllChannelDownTotal(0L);
        }
        esAppInfoVo.setAllChannelDownTotal(androidEsAppInfo.getAllChannelDownTotal());
        esAppInfoVo.setName(androidEsAppInfo.getName());
        esAppInfoVo.setPackageLanguage(androidEsAppInfo.getPackageLanguage());
        if (!CollectionUtils.isEmpty(androidEsAppInfo.getDevelopSubjectId())) {
            esAppInfoVo.setDevelopCompanyList(androidEsAppInfo.getDevelopSubjectId().stream().map(entity -> {
                CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                BeanUtils.copyProperties(entity, companyEntityInfo);
                return companyEntityInfo;
            }).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(androidEsAppInfo.getBussinessSubjectId())) {
            esAppInfoVo.setBusinessCompanyList(androidEsAppInfo.getBussinessSubjectId().stream().map(entity -> {
                CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                BeanUtils.copyProperties(entity, companyEntityInfo);
                return companyEntityInfo;
            }).collect(Collectors.toList()));
        }
        if (!CollectionUtils.isEmpty(androidEsAppInfo.getFunctionCategoryList())) {
            esAppInfoVo.setFunctionList(androidEsAppInfo.getFunctionCategoryList().stream().map(entity -> {
                FunctionEntity functionEntity = new FunctionEntity();
                BeanUtils.copyProperties(entity, functionEntity);
                return functionEntity;
            }).collect(Collectors.toList()));
        }
        esAppInfoVo.setIntroduction(androidEsAppInfo.getIntroduction());
        esAppInfoVo.setLatestVersion(androidEsAppInfo.getLatestVersion());
    }

    /**
     * 查询功能类型树
     * @return
     * @throws Exception
     */
    @Override
    public List<CategoryNew> categoryTree() throws Exception {
        QueryWrapper<CategoryNew> queryWrapper = new QueryWrapper();
        queryWrapper.eq("hierarchy","1");
        List<CategoryNew> categoryNewList = categoryNewMapper.selectList(queryWrapper);
        if(!CollectionUtils.isEmpty(categoryNewList)){
            for(CategoryNew categoryNew : categoryNewList){
                List<CategoryNew> list = listSubCategories(categoryNew.getId());
                categoryNew.setChildCategoryNewList(list);
            }
        }
        return categoryNewList;
    }

    @Cacheable(value = "CategoryNew:listSubCategories#1", key = "'sub:' + #parentId")
    public List<CategoryNew> listSubCategories(String parentId){
        QueryWrapper<CategoryNew> queryWrapper = new QueryWrapper();
        queryWrapper.eq("parent_id",parentId);
        List<CategoryNew> categoryList = categoryNewMapper.selectList(queryWrapper);
        return categoryList;
    }


    /**
     * 计算企业下的app数
     *
     * @param companyId
     * @return
     * @throws Exception
     */
    @Override
    public long countCompanyAppNum(String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder companyIdOrChannelIdQuery = QueryBuilders.boolQuery();

        //企业id不为null
        if (StringUtils.isNotBlank(companyId)) {
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termsQuery("develop_subject_id.id", companyId), ScoreMode.None));
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termsQuery("bussiness_subject_id.id", companyId), ScoreMode.None));
        }

        boolQueryBuilder.must(companyIdOrChannelIdQuery);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).build();
        Long count = super.count(searchQuery, EsAppInfo.class);
        if (count != null && count > 0) {
            return count;
        }
        return 0;
    }

    /**
     * 计算企业下的app数
     *
     * @param companyId
     * @return
     * @throws Exception
     */
    @Override
    public long countCompanyAppNum(String companyId, String appType) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", appType));
        BoolQueryBuilder companyIdOrChannelIdQuery = QueryBuilders.boolQuery();
        //企业id不为null
        if (StringUtils.isNotBlank(companyId)) {
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termsQuery("develop_subject_id.id", companyId), ScoreMode.None));
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termsQuery("bussiness_subject_id.id", companyId), ScoreMode.None));
        }

        boolQueryBuilder.must(companyIdOrChannelIdQuery);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).build();
        return super.count(searchQuery, EsAppInfo.class);
    }
    
    
    /**
     * 计算企业下的app数
     *
     * @param companyId
     * @return
     * @throws Exception
     */
    @Override
    public void countCompanyAppNum(CompanyDetail companyDetail, String companyId) throws Exception {
    	Long android = 0L;
        Long ios = 0L;
        Object sameNameAppCount = redisTemplate.opsForHash().get(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId);
        if(null == sameNameAppCount) {
        	this.aggsSameName(companyId);
        	sameNameAppCount = redisTemplate.opsForHash().get(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId);
        }
        if(null != sameNameAppCount) {
        	List<String> split = StrUtil.split(sameNameAppCount.toString(), StrConstant.commaEn);
        	int size = split.size();
        	if(size > 0) {
        		android = Long.valueOf(split.get(0));
        	}
        	if(size > 1) {
        		ios = Long.valueOf(split.get(1));
        	}
        }
        if(android != null && android > 0){
            companyDetail.setAndroid(true);
            companyDetail.setAndroidCount(android);
        }
        if(ios != null && ios > 0){
            companyDetail.setIos(true);
            companyDetail.setIosCount(ios);
        }
        Long pub = this.countCompanyAppNum(companyId, "3");
        if(pub != null && pub > 0){
            companyDetail.setPub(true);
            companyDetail.setPubCount(pub);
        }
        Long mini = this.countCompanyAppNum(companyId,"4");
        if(mini != null && mini > 0){
            companyDetail.setMini(true);
            companyDetail.setMiniCount(mini);
        }
        DigitalAssetCountVo digitalAssetCountVo=iDigitalAssetService.countAssets(companyId);
        if (digitalAssetCountVo != null){
            companyDetail.setAlgorithmCount(digitalAssetCountVo.getAlgorithmCount());
            companyDetail.setLargeModelCount(digitalAssetCountVo.getLargeModelCount());
            companyDetail.setMcpCount(digitalAssetCountVo.getMcpCount());
            companyDetail.setSdkCount(digitalAssetCountVo.getSdkCount());
        }
    }


    @Override
    public PageList<CompanyAppVo> companyAppList(NativeSearchQuery searchQuery, PageArgument pageArgument) throws Exception {

        LocalDate localDate = LocalDate.now();
        int month = localDate.getMonth().getValue();
        int year = localDate.getYear();

        int lastMonth = month > 1 ? month - 1 : 12;
        int oldYear = month > 1 ? year : year - 1;

        int lastLastMonth = month > 2 ? month - 2 : (month == 2 ? 12 : 11);
        int lastOldYear = month > 2 ? year : year - 1;

        int lastLastLastMonth = month > 3 ? month - 3 : (month == 3 ? 12 : (month == 2 ? 11 : 10));
        int lastLastOldYear = month > 3 ? year : year - 1;

        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);

        List<EsAppInfo> esAppInfoList = pageList.getList();
        if (esAppInfoList == null) {
            logger.info("查询出来列表为空");
        }else {
            logger.info("查询出来列表数" + esAppInfoList.size());
        }
        List<CompanyAppVo> companyAppVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            esAppInfoList.stream().forEach(esAppInfo -> {
                CompanyAppVo companyAppVo = new CompanyAppVo();
                companyAppVo.setName(esAppInfo.getName());
                //新增调整，如果为安卓应用，查询appcha_app取name
                EsAppLifeIndex esAppLifeIndex = iAppLifeIndexService.findById(esAppInfo.getId());
                if (esAppLifeIndex != null) {
                    if ("1".equals(esAppInfo.getAppType())) {
                        companyAppVo.setName(esAppLifeIndex.getName());
                        //疑似标签
                        companyAppVo.setSuspectedToBe(esAppLifeIndex.getSuspectedToBe());
                    }
                }
                //疑似标签
                if(null == companyAppVo.getSuspectedToBe()) {
                    companyAppVo.setSuspectedToBe(true);
                    List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
                    if (!org.springframework.util.CollectionUtils.isEmpty(appChannelEntityList)) {
                        List<String> channelIdList = esAppInfo.getChannelList()
                                .stream()
                                .map(AppChannelEntity::getChannelId)
                                .collect(Collectors.toList());
                        if ("1".equals(esAppInfo.getAppType())){
                            companyAppVo.setSuspectedToBe(CalculateUtils.containsAny(channelIdList, StrConstant.AUTH_CHANNEL_ID_LIST));
                        }else if ("2".equals(esAppInfo.getAppType())){
                            companyAppVo.setSuspectedToBe(CalculateUtils.containsAny(channelIdList, Collections.singletonList("422")));
                        }
                    }
                }
                companyAppVo.setLogoPath(esAppInfo.getLogoPath());
                companyAppVo.setDescription(esAppInfo.getDescription());
                companyAppVo.setId(esAppInfo.getId());
                companyAppVo.setAppType(esAppInfo.getAppType());
                companyAppVo.setLatestVersion(esAppInfo.getLatestVersion());
                String latestPublishTime = dateFormatConvert1(esAppInfo.getLatestVersionLastPublishTime());
                if (StringUtils.isNotBlank(latestPublishTime)) {
                    companyAppVo.setLatestPublishTime(latestPublishTime);
                }
                if (!CollectionUtils.isEmpty(esAppInfo.getCategoryList())) {
                    CategoryEntity Category = esAppInfo.getCategoryList().get(0);
                    String industryId = Category.getId();
                    companyAppVo.setIndustryId(industryId);
                    companyAppVo.setIndustryName(Category.getName());
                    QueryWrapper queryWrapper = new QueryWrapper();
                    queryWrapper.eq("industry_id", industryId);
                    queryWrapper.eq("app_type", esAppInfo.getAppType());
                    queryWrapper.eq("year", oldYear);
                    queryWrapper.eq("month", lastMonth);
                    IndustryMonthNumberAssets industryMonthNumberAssets = industryMonthNumberAssetsMapper.selectOne(queryWrapper);
                    if (industryMonthNumberAssets != null) {
                        Integer industryHotRanking = industryMonthNumberAssets.getIndustryHotRanking();
                        Integer industryAssetsCount = industryMonthNumberAssets.getIndustryAssetsCount();
                        companyAppVo.setIndustryHotRanking(industryHotRanking);
                        companyAppVo.setIndustryAssetsCount(industryAssetsCount);
                        QueryWrapper qw = new QueryWrapper();
                        qw.eq("industry_id", industryId);
                        qw.eq("app_type", esAppInfo.getAppType());
                        qw.eq("year", lastOldYear);
                        qw.eq("month", lastLastMonth);
                        IndustryMonthNumberAssets lastIndustryMonthNumberAssets = industryMonthNumberAssetsMapper.selectOne(qw);
                        if (lastIndustryMonthNumberAssets != null) {
                            Integer lastIndustryHotRanking = lastIndustryMonthNumberAssets.getIndustryHotRanking();
                            Integer lastIndustryAssetsCount = lastIndustryMonthNumberAssets.getIndustryAssetsCount();
                            if (industryHotRanking != null && lastIndustryHotRanking != null) {
                                companyAppVo.setIndustryHotTrend(industryHotRanking < lastIndustryHotRanking ? 2 : (industryHotRanking > lastIndustryHotRanking ? 1 : 0));
                            } else {
                                companyAppVo.setIndustryHotTrend(0);
                            }
                            companyAppVo.setIndustryAssetsTrend(industryAssetsCount > lastIndustryAssetsCount ? 2 : (industryAssetsCount < lastIndustryAssetsCount ? 1 : 0));
                        } else {
                            companyAppVo.setIndustryHotTrend(0);
                            companyAppVo.setIndustryAssetsTrend(0);
                        }
                        Integer isIndustrySuccess = industryMonthNumberAssets.getIsIndustrySuccess();
                        /*BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
                        boolQueryBuilder.must(QueryBuilders.termQuery("_id", esAppInfo.getId()));
                        NativeSearchQuery appchaSearchQuery = new NativeSearchQueryBuilder()
                                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "app_brand_exposure", "download_count"}, null)).build();
                        SearchHits<EsAppLifeIndex> searchHits = elasticsearchRestTemplate.search(appchaSearchQuery, EsAppLifeIndex.class);*/
                        if (esAppLifeIndex != null) {
                            List<AppEveMonthIndexInfo> appEveMonthIndexInfoList = esAppLifeIndex.getAppEveMonthIndexInfo();
                            if (!CollectionUtils.isEmpty(appEveMonthIndexInfoList)) {
                                Long lastLifetimeRanking = 0L;
                                Double lastLastMonthLifetime =
                                        appEveMonthIndexInfoList.stream()
                                                .filter(i -> Objects.equals(i.getMonth(), lastLastMonth))
                                                .map(AppEveMonthIndexInfo::getEveMonthNumberAssetsLifetime)
                                                .filter(Objects::nonNull)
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
                                        lastLifetimeRanking = calculateMonthLifetimeRanking(lastMonth, industryId, esAppInfo.getAppType(), lastMonthLifetime, esAppLifeIndex.getDownloadCount());
                                        logger.info(companyAppVo.getName() + "---上月生命力排行--" + lastLifetimeRanking);
                                        companyAppVo.setNumberAssetRanking(lastLifetimeRanking);
                                    }
                                    logger.info(companyAppVo.getName() + "开始取上上月生命力排行");
                                    if (lastLastMonthLifetime != 0 && lastMonthLifetime != 0) {
                                        Long lastLastLifetimeRanking = calculateMonthLifetimeRanking(lastLastMonth, industryId, esAppInfo.getAppType(), lastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                                        logger.info(companyAppVo.getName() + "---上上月生命力排行--" + lastLastLifetimeRanking);
                                        companyAppVo.setNumberAssetTrend(lastLifetimeRanking < lastLastLifetimeRanking ? 2 : (lastLifetimeRanking > lastLastLifetimeRanking ? 1 : 0));
                                    }
                                    logger.info("资产排行趋势结束");
                                } else {
                                    if (lastLastMonthLifetime != 0) {
                                        lastLifetimeRanking = calculateMonthLifetimeRanking(lastLastMonth, industryId, esAppInfo.getAppType(), lastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                                        companyAppVo.setNumberAssetRanking(lastLifetimeRanking);
                                        Double lastLastLastMonthLifetime = appEveMonthIndexInfoList.stream().filter(appEveMonthIndexInfo -> appEveMonthIndexInfo.getMonth() == lastLastLastMonth).collect(Collectors.toList()).get(0).getEveMonthNumberAssetsLifetime();
                                        if (lastLastLastMonthLifetime == 0) {
                                            companyAppVo.setNumberAssetTrend(0);
                                        } else {
                                            Long lastLastLifetimeRanking = calculateMonthLifetimeRanking(lastLastLastMonth, industryId, esAppInfo.getAppType(), lastLastLastMonthLifetime, esAppLifeIndex.getDownloadCount());
                                            companyAppVo.setNumberAssetTrend(lastLifetimeRanking < lastLastLifetimeRanking ? 2 : (lastLifetimeRanking > lastLastLifetimeRanking ? 1 : 0));
                                        }
                                    }
                                }
                                //计算行业下同类型数字资产总数
                                Integer industryAssetCount = industryMonthNumberAssets.getIndustryAssetsCount();
                                if (lastLifetimeRanking > 1 && industryAssetCount > 0) {
                                    BigDecimal result = new BigDecimal(lastLifetimeRanking - 1).divide(new BigDecimal(industryAssetCount), 4, RoundingMode.HALF_UP);
                                    if(result.doubleValue() == 0){
                                        companyAppVo.setRankingSituation("优于" + 99.99 + "%的同类");
                                    }else {
                                        Double rankingSituation = 1 - result.doubleValue();
                                        rankingSituation = rankingSituation * 100;
                                        BigDecimal bd = new BigDecimal(rankingSituation).setScale(2, RoundingMode.HALF_UP);
                                        companyAppVo.setRankingSituation("优于" + bd + "%的同类");
                                    }
                                } else if (lastLifetimeRanking == 1) {
                                    companyAppVo.setRankingSituation("优于所有同类");
                                }
                            }
                        }
                    }

                }
                companyAppVoList.add(companyAppVo);
            });
        }
        logger.info("封装完列表数" + companyAppVoList.size());
        pageList.setList(companyAppVoList);
        pageList.setPageNum(pageList.getPageNum() + 1);

        return pageList;
    }

    public Long calculateMonthLifetimeRanking(Integer month, String industryId, String appType, Double lastMonthLifetime, Long downloadCount) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));

        BoolQueryBuilder nestBool = QueryBuilders.boolQuery();
        nestBool.must(QueryBuilders.termQuery("app_brand_exposure.month", month));
        nestBool.must(QueryBuilders.rangeQuery("app_brand_exposure.eve_month_number_assets_lifetime").gt(lastMonthLifetime));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("app_brand_exposure", nestBool, ScoreMode.None));
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder);
        Double docCount = elasticSearchDao.count(EsInfoConstant.FILED_APP_LIFE_INDEX, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        docCount = docCount + 1;

        if (downloadCount != null) {
            BoolQueryBuilder boolQuery = QueryBuilders.boolQuery();
            boolQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId));
            boolQuery.must(QueryBuilders.termQuery("app_type", appType));
            boolQuery.must(QueryBuilders.rangeQuery("download_count").gt(downloadCount));
            BoolQueryBuilder otherBool = QueryBuilders.boolQuery();
            otherBool.must(QueryBuilders.termQuery("app_brand_exposure.month", month));
            otherBool.must(QueryBuilders.termQuery("app_brand_exposure.eve_month_number_assets_lifetime", lastMonthLifetime));
            boolQuery.must(QueryBuilders.nestedQuery("app_brand_exposure", otherBool, ScoreMode.None));
            SearchSourceBuilder search = new SearchSourceBuilder();
            search.query(boolQuery);
            Double count = elasticSearchDao.count(EsInfoConstant.FILED_APP_LIFE_INDEX, EsAppInfoConstant.TYPE, search.toString());
            docCount = docCount + count;
            return docCount.longValue();
        }
        return docCount.longValue();
    }

    @Override
    public PageList<DownsideRiskVo> companyDownsideRiskList(CompanyAppDto companyAppDto) throws Exception {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id"}, null)).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage() - 1);
        pageArgument.setRows(companyAppDto.getRows());

        // 执行业务操作，添加数据对象
        int rows = pageArgument.getRows();
        int page = pageArgument.getPage();
        pageArgument.setRows(500);
        if (page > 0) {
            pageArgument.setPage(0);
        }
        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);
        List<DownsideRiskVo> result = new ArrayList<>();
        List<EsAppInfo> esAppInfoList = pageList.getList();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            List<String> idList = esAppInfoList.stream().map(esAppInfo -> esAppInfo.getId()).collect(Collectors.toList());
            //查询投诉负面信息
            List<DownsideRiskVo> complaintList = complaintDownsideService.findComplaintDownside(idList);
            if (!CollectionUtils.isEmpty(complaintList)) {
                result.addAll(complaintList);
            }
            //查询警情负面信息
            List<DownsideRiskVo> policeList = policeDownsideService.findPoliceDownside(idList);
            if (!CollectionUtils.isEmpty(policeList)) {
                result.addAll(policeList);
            }
            //查询企业负面信息
            List<DownsideRiskVo> companyList = companyDownsideService.findCompanyDownside(idList);
            if (!CollectionUtils.isEmpty(companyList)) {
                result.addAll(companyList);
            }
        }
        if (result.size() > 0) {
            result = result.stream().sorted(Comparator.comparing(DownsideRiskVo::getPublishTime).reversed()).collect(Collectors.toList());
        }
        if (result.size() > rows) {
            result = result.subList(page * rows, (page + 1) * rows);
        }
        pageList.setList(result);
        pageList.setTotal(result.size());
        pageList.setPageNum(page + 1);
        pageList.setPageSize(rows);
        return pageList;
    }


    @Override
    public PageList<BulletinAppVo> companyBulletinList(CompanyAppDto companyAppDto) throws Exception {
        QueryWrapper queryWrapper = new QueryWrapper();
        queryWrapper.eq("bussiness_subject_id", companyAppDto.getId());
        queryWrapper.orderByDesc("bulletin_time");
        IPage<BulletinApp> page = bulletinAppMapper.selectPage(new Page((long) companyAppDto.getPage(), (long) companyAppDto.getRows()), queryWrapper);
        List<BulletinApp> bulletinAppList = page.getRecords();
        List<BulletinAppVo> bulletinAppVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(bulletinAppList)) {
            for (BulletinApp bulletinApp : bulletinAppList) {
                BulletinAppVo bulletinAppVo = new BulletinAppVo();
                bulletinAppVo.setAppName(bulletinApp.getName());
                bulletinAppVo.setBulletinTime(new SimpleDateFormat("yyyy-MM-dd").format(bulletinApp.getBulletinTime()));
                bulletinAppVo.setOrganize(bulletinApp.getBulletinOrgan());
                bulletinAppVo.setProblem(bulletinApp.getProblem());
                bulletinAppVoList.add(bulletinAppVo);
            }
        }
        Integer count = Integer.parseInt(String.valueOf(page.getTotal()));
        PageList result = new PageList();
        result.setTotal(count);
        result.setPageNum(companyAppDto.getPage());
        result.setPageSize(companyAppDto.getRows());
        result.setList(bulletinAppVoList);
        return result;
    }


    @Override
    public PageList<BusinessRiskVo> businessRiskList(CompanyAppDto companyAppDto) throws Exception {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", companyAppDto.getAppType()));
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        boolQueryBuilder.mustNot(QueryBuilders.termsQuery("status", "2"));

        SortBuilder builder = new FieldSortBuilder("first_publish_time");
        builder.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "function_category_list", "name", "latest_version", "first_publish_time", "latest_publish_time", "status", "is_off_shelf", "latest_version_last_publish_time"}, null)).withSort(builder).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage() - 1);
        pageArgument.setRows(companyAppDto.getRows());

        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);
        List<EsAppInfo> esAppInfoList = pageList.getList();
        List<BusinessRiskVo> businessRiskVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            esAppInfoList.stream().forEach(esAppInfo -> {
                BusinessRiskVo businessRiskVo = new BusinessRiskVo();
                businessRiskVo.setName(esAppInfo.getName());
                businessRiskVo.setAppType(esAppInfo.getAppType());
                businessRiskVo.setLatestVersion(esAppInfo.getLatestVersion());
                businessRiskVo.setFirstPublishTime(dateFormatConvert1(esAppInfo.getFirstPublishTime()));
                businessRiskVo.setLatestPublishTime(dateFormatConvert1(esAppInfo.getLatestPublishTime()));
                if (!CollectionUtils.isEmpty(esAppInfo.getFunctionCategoryList())) {
                    StringBuilder stringBuilder = new StringBuilder();
                    List<FunctionEntity> functionEntityList = new ArrayList<>();
                    for (FunctionCategoryEntity functionCategoryEntity : esAppInfo.getFunctionCategoryList()) {
                        FunctionEntity functionEntity = new FunctionEntity();
                        BeanUtils.copyProperties(functionCategoryEntity, functionEntity);
                        functionEntityList.add(functionEntity);
                        stringBuilder.append(functionCategoryEntity.getNamePath()).append(",");
                    }
                    businessRiskVo.setFunctionList(functionEntityList);
                    businessRiskVo.setNamePath(stringBuilder.substring(0, stringBuilder.lastIndexOf(",")));
                }
                Calendar packDate = DateUtils.packDate(2, "year");
                List<String> status = setAppStatus(esAppInfo, packDate);
                businessRiskVo.setStatus(status);
                businessRiskVo.setStatusName(String.join(",", status));
                businessRiskVoList.add(businessRiskVo);
            });
        }
        pageList.setList(businessRiskVoList);
        pageList.setPageNum(pageList.getPageNum() + 1);

        return pageList;
    }

    @Override
    public AppSafeStandardVo appSafeStandard(String companyId) throws Exception {
        AppSafeStandardVo appSafeStandardVo = new AppSafeStandardVo();
        //查询企业下app数
        Long companyAppCount = countCompanyAppNum(companyId);
        //android数
        Long androidCount = appCount(4, companyId);
        //ios数
        Long iosCount = appCount(5, companyId);
        //未加固数
        Long noReinforce = androidCount + iosCount - appCount(1, companyId);
        //高危漏洞数
        Long highRisk = appCount(2, companyId);
        //个人隐私风险数
        Long privacyRisk = appCount(3, companyId);
        //应用包数
        Long packageCount = appCount(8, companyId) + appCount(6, companyId) + appCount(7, companyId);
        //安全数
        Long safeCount = appCount(1, companyId) + appCount(6, companyId) + appCount(7, companyId);
        //低版本
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", "1"));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.existsQuery("channel_list.latest_version"), ScoreMode.None));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "channel_list"}, null)).build();
        List<EsAppInfo> esAppInfoList = super.queryForList(searchQuery, EsAppInfo.class);
        Long lowVersion = 0L;
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                int versionCount = esAppInfo.getChannelList().stream().map(appChannelEntity -> appChannelEntity.getLatestVersion()).collect(Collectors.toList()).stream().distinct().collect(Collectors.toList()).size();
                if (versionCount > 1) {
                    lowVersion = lowVersion + 1;
                }
            }
        }
        appSafeStandardVo.setSafeAppCount(safeCount);
        appSafeStandardVo.setChannelLowVersionAppCount(lowVersion);
        appSafeStandardVo.setCompanyAppCount(companyAppCount);
        appSafeStandardVo.setHighRiskAppCount(highRisk);
        appSafeStandardVo.setInstallFileCount(packageCount);
        appSafeStandardVo.setNoReinforceAppCount(noReinforce);
        appSafeStandardVo.setPrivacyRiskAppCount(privacyRisk);
        return appSafeStandardVo;
    }


    private Long appCount(int type, String companyId) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        int reinforce = 1;
        //加固数
        if (reinforce == type) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
            boolQueryBuilder.must(QueryBuilders.nestedQuery("risk_detail", QueryBuilders.termQuery("risk_detail.is_reinforce", 1), ScoreMode.None));
        }
        //高危漏洞数
        int highRisk = 2;
        if (highRisk == type) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery("risk_detail", QueryBuilders.rangeQuery("risk_detail.high_risk_count").gt(0), ScoreMode.None));
        }
        //个人隐私风险数
        int privacyRisk = 3;
        if (privacyRisk == type) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery("risk_detail", QueryBuilders.termQuery("risk_detail.is_privacy_risk", 1), ScoreMode.None));
        }
        //android数
        int android = 4;
        if (android == type) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1"));
        }
        int ios = 5;
        if (ios == type) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "2"));
        }
        //小程序数
        int mini = 6;
        if (mini == type) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "4"));
        }
        //公众号数
        int pub = 7;
        if (pub == type) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "3"));
        }
        //应用包数
        int packageCount = 8;
        if (packageCount == type) {
            SearchRequest searchRequest = new SearchRequest("zy_masp_app_index");
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1", "2"));
            boolQueryBuilder.must(QueryBuilders.rangeQuery("package_count").gt(0));
            searchRequest.source().query(boolQueryBuilder);
            SumAggregationBuilder aggregationBuilder = AggregationBuilders.sum("sum_package").field("package_count");
            searchRequest.source().aggregation(aggregationBuilder);
            SearchResponse searchResponse = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = searchResponse.getAggregations();
            Sum sumAggregation = aggregations.get("sum_package");
            return new Double(sumAggregation.getValue()).longValue();
        } else {
            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder).build();
            return super.count(searchQuery, EsAppInfo.class);
        }
    }

    @Override
    public List<FirstAppPublishVo> companyBigEvent(String companyId) throws Exception {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);

        SortBuilder builder = new FieldSortBuilder("first_publish_time");
        builder.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "name", "first_version", "function_category_list", "first_publish_time"}, null)).withSort(builder).build();
        List<EsAppInfo> esAppInfoList = super.queryForList(searchQuery, EsAppInfo.class);
        List<FirstAppPublishVo> firstAppPublishVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            esAppInfoList.stream().forEach(esAppInfo -> {
                FirstAppPublishVo firstAppPublishVo = new FirstAppPublishVo();
                firstAppPublishVo.setId(esAppInfo.getId());
                firstAppPublishVo.setFirstPublishTime(dateFormatConvert(esAppInfo.getFirstPublishTime()));
                firstAppPublishVo.setFirstVersion(esAppInfo.getFirstVersion());
                firstAppPublishVo.setName(esAppInfo.getName());
                if (!CollectionUtils.isEmpty(esAppInfo.getFunctionCategoryList())) {
                    firstAppPublishVo.setFunctionList(esAppInfo.getFunctionCategoryList().stream().map(entity -> {
                        FunctionEntity functionEntity = new FunctionEntity();
                        BeanUtils.copyProperties(entity, functionEntity);
                        return functionEntity;
                    }).collect(Collectors.toList()));
                }
                firstAppPublishVoList.add(firstAppPublishVo);
            });
        }
        return firstAppPublishVoList;
    }

    @Override
    public PageList<CompanyAppChangeVo> companyAppChange(CompanyAppDto companyAppDto) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "name", "cert_md5", "develop_subject_id", "bussiness_subject_id"}, null)).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage() - 1);
        pageArgument.setRows(companyAppDto.getRows());
        PageList pageList = new PageList();
        List<CompanyAppChangeVo> companyAppChangeVoList = new ArrayList<>();


        pageList.setList(companyAppChangeVoList);
        pageList.setPageNum(pageList.getPageNum() + 1);

        return pageList;
    }

    @Override
    public PageList<CompanyKnowledgeVo> companyKnowledge(CompanyAppDto companyAppDto) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);

        boolQueryBuilder.must(QueryBuilders.nestedQuery("record_info", QueryBuilders.existsQuery("record_info.record_number"), ScoreMode.None));
        boolQueryBuilder.must(QueryBuilders.nestedQuery("record_info", QueryBuilders.rangeQuery("record_info.record_type").gte(1), ScoreMode.None));

        SortBuilder builder = new FieldSortBuilder("first_publish_time");
        builder.order(SortOrder.DESC);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "name", "record_info", "first_publish_time"}, null)).withSort(builder).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage() - 1);
        pageArgument.setRows(companyAppDto.getRows());
        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);
        List<EsAppInfo> esAppInfoList = pageList.getList();
        List<CompanyKnowledgeVo> companyKnowledgeVoList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            esAppInfoList.stream().forEach(esAppInfo -> {
                CompanyKnowledgeVo companyKnowledgeVo = new CompanyKnowledgeVo();
                List<RecordEntity> recordEntityList = esAppInfo.getRecordNumberInfo();
                RecordEntity recordEntity = recordEntityList.get(0);
                companyKnowledgeVo.setId(esAppInfo.getId());
                companyKnowledgeVo.setName(esAppInfo.getName());
                if (recordEntity.getRecordType().equals("1")) {
                    companyKnowledgeVo.setCertOrganize("教育部");
                    companyKnowledgeVo.setDetail(esAppInfo.getName() + "通过教育备案,备案号:" + recordEntity.getRecordNumber());
                } else if (recordEntity.getRecordType().equals("2")) {
                    companyKnowledgeVo.setCertOrganize("中国网络安全审查技术与认证中心");
                    companyKnowledgeVo.setDetail(esAppInfo.getName() + "通过CCRC认证,备案号:" + recordEntity.getRecordNumber());
                } else if (recordEntity.getRecordType().equals("3")) {
                    companyKnowledgeVo.setCertOrganize("中国互联网金融协会");
                    companyKnowledgeVo.setDetail(esAppInfo.getName() + "通过金融备案,备案号:" + recordEntity.getRecordNumber());
                } else if (recordEntity.getRecordType().equals("4")) {
                    companyKnowledgeVo.setCertOrganize("重庆网安");
                    companyKnowledgeVo.setDetail(esAppInfo.getName() + "通过重庆网安备案,备案号:" + recordEntity.getRecordNumber());
                }
                companyKnowledgeVo.setFirstPublishTime(dateFormatConvert1(esAppInfo.getFirstPublishTime()));
                companyKnowledgeVoList.add(companyKnowledgeVo);
            });
        }
        pageList.setList(companyKnowledgeVoList);
        pageList.setPageNum(pageList.getPageNum() + 1);

        return pageList;
    }

    private List<String> setAppStatus(EsAppInfo appInfo, Calendar packDate) {
        List<String> status = new ArrayList<>();
        if (!CollectionUtils.isEmpty(appInfo.getStatus())) {
            status.addAll(appInfo.getStatus());
        }
        //是否下架
        if (null != appInfo.getIsOffShelf()) {
            status.add(appInfo.getIsOffShelf().toString());
        }
        //是否僵尸
        if (null != packDate) {
            String latestVersionLastPublishTime = appInfo.getLatestVersionLastPublishTime();
            if (StringUtils.isNotBlank(latestVersionLastPublishTime)) {
                Date parse = null;
                try {
                    parse = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").parse(latestVersionLastPublishTime);
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                if (null != parse && parse.compareTo(packDate.getTime()) < 0) {
                    status.add("3");
                }
            }
        }
        //没有上下架、不是僵尸、停运的数据，认为是未知
        List<String> collect = Stream.of("1", "2", "3", "4")
                .collect(Collectors.toList());
        if (!CollectionUtils.containsAny(status, collect)) {
            status.add("5");
        }
        return status;
    }

    @Override
    public List<EsAggSearchVo> aggCompanyApp(String name) throws Exception {

        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.wildcardQuery("develop_subject_id.name.keyword", "*" + name + "*"), ScoreMode.None));

        NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "develop_subject_id");
        TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("develop_subject_id.id.keyword").size(100);
        TermsAggregationBuilder field2Aggs = AggregationBuilders.terms(AGGSNAME).field("develop_subject_id.name.keyword").size(1);
        fieldAggs.subAggregation(field2Aggs);
        nestAggs.subAggregation(fieldAggs);
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(nestAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());

        MetricAggregation aggregations = searchResult.getAggregations();

        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
        TermsAggregation termsAggregation1 = scriptedMetricAggregation.getTermsAggregation(AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation1.getBuckets();

        List<EsAggSearchVo> esAggSearchVoList = new ArrayList<>();
        if(buckets.size() > 0){
            for (TermsAggregation.Entry entry : buckets) {
                EsAggSearchVo esAggSearchVo = new EsAggSearchVo();
                esAggSearchVo.setId(entry.getKey());
                esAggSearchVo.setCount(entry.getCount());
                TermsAggregation termsAggregation2 = entry.getTermsAggregation(AGGSNAME);
                List<TermsAggregation.Entry> buckets1 = termsAggregation2.getBuckets();
                if(buckets1.size() > 0){
                    TermsAggregation.Entry buckets2 = buckets1.get(0);
                    esAggSearchVo.setName(buckets2.getKey());
                    esAggSearchVoList.add(esAggSearchVo);
                }
            }
        }
        return esAggSearchVoList;
    }


    @Override
    public CompanyGrowthVo companyGrowth(CompanyAppDto companyAppDto) throws Exception {
        String year = companyAppDto.getYear();
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);
        int monthCount = 12;
        if (currentYear == Integer.parseInt(year)) {
            monthCount = calendar.get(Calendar.MONTH) + 1;
        }
        CompanyGrowthVo companyGrowthVo = new CompanyGrowthVo();
        companyGrowthVo.setYear(year);

        List<CompanyEntityInfo> companyEntityInfoList = new ArrayList<>();
        Set<String> industryIdSet = new HashSet<>();

        EsCompanyInfo companyInfo = new EsCompanyInfo();
        companyInfo.setId(companyAppDto.getId());
        //查询企业下的行业
        EsCompanyInfo esCompanyInfo = companySearchService.getById(companyInfo, EsCompanyInfo.class);
        if (esCompanyInfo != null && null != esCompanyInfo.getEconomyIndustryInfo()) {
            EconomyIndustryEntity economyIndustryEntity = esCompanyInfo.getEconomyIndustryInfo();
            if (null != economyIndustryEntity) {
                industryIdSet.add(economyIndustryEntity.getIndustrySecondId());
                CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                companyEntityInfo.setId(economyIndustryEntity.getIndustrySecondId());
                companyEntityInfo.setName(economyIndustryEntity.getIndustrySecondName());
                companyEntityInfoList.add(companyEntityInfo);
            }
        }
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.id"));

        /*NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "economy_industry_info"}, null)).build();

        List<EsAppInfo> esAppInfoList = super.queryForList(searchQuery, EsAppInfo.class);
        if (!CollectionUtils.isEmpty(esAppInfoList)) {
            for (EsAppInfo esAppInfo : esAppInfoList) {
                EconomyIndustryEntity economyIndustryEntity = esAppInfo.getEconomyIndustryInfo();
                if (!industryIdSet.contains(economyIndustryEntity.getIndustrySecondId())) {
                    industryIdSet.add(economyIndustryEntity.getIndustrySecondId());
                    CompanyEntityInfo companyEntityInfo = new CompanyEntityInfo();
                    companyEntityInfo.setId(economyIndustryEntity.getIndustrySecondId());
                    companyEntityInfo.setName(economyIndustryEntity.getIndustrySecondName());
                    companyEntityInfoList.add(companyEntityInfo);
                }
            }
        }*/
        companyGrowthVo.setCompanyIndustry(companyEntityInfoList);
        String industryId = "";
        if (!CollectionUtils.isEmpty(companyEntityInfoList)) {
            if (StringUtils.isEmpty(companyAppDto.getIndustryId())) {
                industryId = companyEntityInfoList.get(0).getId();
            } else {
                industryId = companyAppDto.getIndustryId();
            }
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryId));
            boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.existsQuery("channel_list.channel_id"), ScoreMode.None));
            NativeSearchQuery appSearchQuery = new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(new String[]{"id", "channel_list"}, null)).build();

            List<EsAppInfo> appInfoList = super.queryForList(appSearchQuery, EsAppInfo.class);
            if (!CollectionUtils.isEmpty(appInfoList)) {
                DecimalFormat df = new DecimalFormat("0.000");
                Long downloadResult = 0L;
                Set<String> publishResult = new HashSet<>();
                Map<Integer, Double> monthGrowthIndex = new HashMap<>();
                Map<Integer, Long> monthDownloadCount = new HashMap<>();
                Map<Integer, Set<String>> monthPublishCount = new HashMap<>();
                for (EsAppInfo esAppInfo : appInfoList) {
                    aggAppDownloadPublish(downloadResult, publishResult, monthDownloadCount, monthPublishCount, esAppInfo, monthCount, year);
                }
                //下载量归一值
                double dp = (double) (downloadResult) * 100 / maxDownload;
                String fp = df.format(dp);
                companyGrowthVo.setDownloadCount(Double.parseDouble(fp));
                //发版量归一值
                double dp1 = (double) (publishResult.size()) * 100 / maxPublish;
                String fp1 = df.format(dp1);
                companyGrowthVo.setPublishCount(Double.parseDouble(fp1));
                //月成长指数
                for (int i = 1; i <= monthCount; i++) {
                    Long downloadCount = monthDownloadCount.get(i);
                    double dp2 = (double) (downloadCount) * 100 / maxDownload;
                    String fp2 = df.format(dp2);
                    double dp3 = (double) (monthPublishCount.get(i).size()) * 100 / maxPublish;
                    String fp3 = df.format(dp3);

                    Double growthIndex = Double.parseDouble(fp2) * 0.7 + Double.parseDouble(fp3) * 0.1 + 0 * 0.2;
                    monthGrowthIndex.put(i, growthIndex);
                }
                companyGrowthVo.setMonthGrowthIndex(monthGrowthIndex);
            }

            //按时间计算整个行业下载量和发版量

        }


        return companyGrowthVo;
    }

    /**
     * 平台渗透率的获取
     *
     * @param platformPenetrateRatioDto
     * @return
     * @throws Exception
     */
    @Override
    public PlatformAssetsNumVo platformPenetrateRatio(PlatformPenetrateRatioDto platformPenetrateRatioDto) throws Exception {
        // 基于 companyId 查询应用在各个平台的app数量
        PlatformAssetsNumVo platformAssetsNumVo = new PlatformAssetsNumVo();
        if (StringUtils.isBlank(platformPenetrateRatioDto.getIndustryId())) {
        	//默认选择全部分类时查询大数据的索引
        	CompanyDetail companyDetail = new CompanyDetail();
        	this.countCompanyAppNum(companyDetail, platformPenetrateRatioDto.getCompanyId());
        	
        	platformAssetsNumVo.setAndroidAssetsNum(companyDetail.getAndroidCount().intValue());
            platformAssetsNumVo.setIosAssetsNum(companyDetail.getIosCount().intValue());
            platformAssetsNumVo.setPubAssetsNum(companyDetail.getPubCount().intValue());
            platformAssetsNumVo.setMiniAssetsNum(companyDetail.getMiniCount().intValue());
            return platformAssetsNumVo;
        }
        
        platformPenetrateRatioDto.setIndustryId(platformPenetrateRatioDto.getIndustryId());
        for(int i = 1; i<= 4; i++){
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", platformPenetrateRatioDto.getCompanyId()), ScoreMode.None));
            should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", platformPenetrateRatioDto.getCompanyId()), ScoreMode.None));
            boolQueryBuilder.must(should);
            if (StringUtils.isNotEmpty(platformPenetrateRatioDto.getIndustryId())) {
                // 设置二级行业 = 传入的行业id
                boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, platformPenetrateRatioDto.getIndustryId()));
            }
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type",String.valueOf(i)));
            // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + platformPenetrateRatioDto.getCompanyId());
            if(CollectionUtils.isEmpty(members)) {
            	//如何没有符合条件的Id，这里一条也不让查询出来
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
            }else {
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
            }
            NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                    .withQuery(boolQueryBuilder)
                    .build();
            Long count = elasticsearchRestTemplate.count(searchQuery,EsAppLifeIndex.class);
            switch (i) {
                case 1:
                    platformAssetsNumVo.setAndroidAssetsNum(Integer.parseInt(String.valueOf(count)));
                    break;
                case 2:
                    platformAssetsNumVo.setIosAssetsNum(Integer.parseInt(String.valueOf(count)));
                    break;
                case 3:
                    platformAssetsNumVo.setPubAssetsNum(Integer.parseInt(String.valueOf(count)));
                    break;
                case 4:
                    platformAssetsNumVo.setMiniAssetsNum(Integer.parseInt(String.valueOf(count)));
                    break;
            }
        }
        return platformAssetsNumVo;
    }

    @Override
    public IndustryDiversityVo industryDiversity(IndustryDiversityDto industryDiversityDto) throws Exception {
        // 基于 industryDiversityDto.getCompanyId() 查询企业聚合索引
        EsCompanyLifeIndex esCompanyLifeIndex = companyLifeIndexService.querySingeCompanyLifeIndexById(industryDiversityDto.getCompanyId());

        List<CompanyAppIndustryEntity> companyAppIndustry = esCompanyLifeIndex.getCompanyAppIndustry()
                .stream().filter(item -> item.getAppType().equals(industryDiversityDto.getAppType()))
                .collect(Collectors.toList());
        // companyAppIndustry 基于 month进行分组
        if (CollectionUtils.isEmpty(companyAppIndustry)) {
            return IndustryDiversityVo.builder().total(0L).build();
        }

        // companyAppIndustry 基于 month进行分组
        Map<Integer, List<CompanyAppIndustryEntity>> companyAppIndustryMap = companyAppIndustry.stream().collect(Collectors.groupingBy(CompanyAppIndustryEntity::getMonth));
        // 获取 最大的月份
        Integer maxMonth = MonthUtil.monthSort(companyAppIndustryMap.keySet()).get(companyAppIndustryMap.keySet().size() - 1);

        companyAppIndustry = companyAppIndustryMap.get(maxMonth);

        // companyAppIndustry 基于 month进行分组
        if (CollectionUtils.isEmpty(companyAppIndustry)) {
            return IndustryDiversityVo.builder().total(0L).build();
        }

        Long total = (long) companyAppIndustry.size();

        //新增排序功能
        List<OrderItem> sortList = industryDiversityDto.getOrderItemList();
        if (!CollectionUtils.isEmpty(sortList)) {
            for (OrderItem sort : sortList) {
                String column = sort.getColumn();
                boolean isDesc = "desc".equalsIgnoreCase(sort.getType());
                if ("companyAssetsCount".equals(column)) {
                    // 按 companyAssetsCount 排序，空值排最后
                    Comparator<CompanyAppIndustryEntity> comparator =
                            Comparator.comparing(CompanyAppIndustryEntity::getAssetsCount, Comparator.nullsLast(Comparator.naturalOrder()));
                    if (isDesc) {
                        comparator = comparator.reversed();
                    }
                    companyAppIndustry.sort(comparator);
                }
            }
        } else {
            //默认按照企业数字资产数量从大到小排序
            companyAppIndustry.sort(
                    Comparator.comparing(CompanyAppIndustryEntity::getAssetsCount, Comparator.nullsLast(Comparator.naturalOrder()))
                            .reversed()
            );
        }


        // esCompanyLifeIndex.getCompanyAppIndustry() 基于 industryDiversityDto.getSize()进行分段，根据page取第几段
        companyAppIndustry = Lists.partition(companyAppIndustry, industryDiversityDto.getSize()).get(industryDiversityDto.getPage() - 1);

        List<IndustryDiversityModelVo> industryDiversityModelVos = new ArrayList<>();

        companyAppIndustry.forEach(companyAppIndustryEntity -> {
            IndustryDiversityModelVo industryDiversityModelVo = IndustryDiversityModelVo.builder()
                    .industryId(companyAppIndustryEntity.getIndustryId())
                    .industryName(companyAppIndustryEntity.getIndustryName()).companyAssetsCount(companyAppIndustryEntity.getDistinctNameAssetsCount()).build();
            industryDiversityModelVos.add(industryDiversityModelVo);
        });

        // 获取industryDiversityModelVos中industryName 转为set
        Set<String> industryIdSet = industryDiversityModelVos.stream().map(IndustryDiversityModelVo::getIndustryId).collect(Collectors.toSet());

        //只取上个月
        LocalDate today = LocalDate.now();
        int currentMonth = today.getMonth().getValue();
        int year = today.getYear();
        int lastMonth = currentMonth > 1 ? currentMonth - 1 : 12;
        int oldYear = currentMonth > 1 ? year : year - 1;

        // 查询doris 数据-组装到 industryDiversityModelVos中
        QueryWrapper<IndustryMonthNumberAssets> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .in(IndustryMonthNumberAssets::getIndustryId, industryIdSet)
                .eq(IndustryMonthNumberAssets::getAppType, industryDiversityDto.getAppType())
                .eq(IndustryMonthNumberAssets::getYear, oldYear)
                .eq(IndustryMonthNumberAssets::getMonth, lastMonth);
        List<IndustryMonthNumberAssets> industryMonthNumberAssets = industryMonthNumberAssetsMapper.selectList(queryWrapper);
        // industryMonthNumberAssets 通过 IndustryId 转map
        Map<String, IndustryMonthNumberAssets> industryNameIndustryMonthNumberAssetsMap = industryMonthNumberAssets
                .stream()
                .collect(Collectors.toMap(IndustryMonthNumberAssets::getIndustryId, item -> item, (v1, v2) -> v1));


        industryDiversityModelVos
                .stream()
                .forEach(industryDiversityModelVo -> {
                    if (!industryNameIndustryMonthNumberAssetsMap.containsKey(industryDiversityModelVo.getIndustryId())) {
                        return;
                    }
                    // 设置行业资产数,行业下公司数,同行企业数量
                    IndustryMonthNumberAssets industryAssets = industryNameIndustryMonthNumberAssetsMap.get(industryDiversityModelVo.getIndustryId());
                    industryDiversityModelVo.setIndustryAssetsCount(industryAssets.getIndustryAssetsCount());
                    //industryDiversityModelVo.setIndustryCompanyCount(industryAssets.getIndustryCompanyCount());
                    /*QueryWrapper<CompanyIndustryMonthAssets> qw = new QueryWrapper<>();
                    qw.eq("industry_id", industryDiversityModelVo.getIndustryId());
                    qw.eq("app_type", industryDiversityDto.getAppType());
                    qw.eq("year", oldYear);
                    qw.eq("month", lastMonth);
                    Long industryCompanyCount = companyIndustryMonthAssetsMapper.selectCount(qw);*/
                    int dateMonth = lastMonth;
                    if (null != esCompanyLifeIndex.getDataMonth()){
                        dateMonth = esCompanyLifeIndex.getDataMonth();
                    }
                    long industryCompanyCount = esUtil.countAppIndustryCompanyNum(industryDiversityModelVo.getIndustryId(),industryDiversityDto.getAppType(),dateMonth);
                    industryDiversityModelVo.setIndustryCompanyCount((int) industryCompanyCount);
                    //企业平均数字资产数=同类数字资产数量/涉足企业数量
                    if (industryAssets.getIndustryAssetsCount() != null && industryCompanyCount > 0) {
                        BigDecimal companyAvgAssets = new BigDecimal(industryAssets.getIndustryAssetsCount())
                                .divide(new BigDecimal(industryCompanyCount), 6, RoundingMode.HALF_UP);
                        industryDiversityModelVo.setCompanyAvgAssets(companyAvgAssets);
                    }
                });
        return IndustryDiversityVo.builder()
                .industryDiversityModelVos(industryDiversityModelVos)
                .total(total).build();
    }


    /**
     * 计算评价
     */
    private String aggAppDownloadPublish(BigDecimal fraction) throws Exception {
        /*○行业多样性[行业排名]≥90.00%，排名为优秀
            ○行业多样性[行业排名]80.00-89.99%，排名为良好
            ○行业多样性[行业排名]60.00-79.99%，排名为一般
            ○行业多样性[行业排名]”<60.00%，排名为较差*/
        if (fraction.compareTo(new BigDecimal(90)) >= 0) {
            return "优秀";
        } else if (fraction.compareTo(new BigDecimal(80)) >= 0 && fraction.compareTo(new BigDecimal(90)) < 0) {
            return "良好";
        } else if (fraction.compareTo(new BigDecimal(60)) >= 0 && fraction.compareTo(new BigDecimal(80)) < 0) {
            return "一般";
        }
        return "较差";
    }

    /**
     * 获取二级行业的数据
     *
     * @param industryList
     * @return
     */
    private List<EsAppInfo> querySecondaryIndustry(Set<String> industryList, String appType) throws ServiceException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryList));

        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));
        // 新增应用在架的条件
        //boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "app_type", "economy_industry_info", "name"}, null))
                .build();
        return super.queryForList(searchQuery, EsAppInfo.class);

    }

    /**
     * 查询二级行业的应用名称
     *
     * @param industryList 二级行业列表, app 类型
     * @return
     */
    private List<EsAppInfo> querySecondaryIndustryAppName(Set<String> industryList, String appType) throws ServiceException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industryList));

        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));
        // 新增应用在架的条件
        //boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"name"}, null))
                .build();
        return super.queryForList(searchQuery, EsAppInfo.class);
    }

    /**
     * 查询二级行业的 app
     *
     * @param companyId
     * @param appType
     * @param page
     * @param size
     * @return
     * @throws ServiceException
     */
    private PageList querySecondaryIndustryCompanyId(String companyId, String appType, Integer page, Integer size) throws ServiceException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder companyIdOrChannelIdQuery = QueryBuilders.boolQuery();
        //企业id不为null
        if (StringUtils.isNotBlank(companyId)) {
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termsQuery("develop_subject_id.id", companyId), ScoreMode.None));
            companyIdOrChannelIdQuery.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termsQuery("bussiness_subject_id.id", companyId), ScoreMode.None));
        }

        boolQueryBuilder.must(companyIdOrChannelIdQuery);

        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", appType));
        // 新增应用在架的条件
        //boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));
        // 新增条件行业不为null
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.industry_second_id"));


        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(page - 1);
        pageArgument.setRows(size);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)

                .withSourceFilter(new FetchSourceFilter(new String[]{"name", "economy_industry_info"}, null))
                .build();
        return super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);
        //return super.queryForList(searchQuery, EsAppInfo.class);
    }

    private List<EsAppLifeIndex> queryEsAppLifeIndexByAppName(Set<String> appNames) throws ServiceException {
        // 根据appName查询es 获取appLifeIndex
        log.info("queryEsAppLifeIndexByAppName-names {}", JSON.toJSONString(appNames));
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("name.keyword", appNames));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"name", "channel_cover_ratio", "economy_industry_info"}, null))
                .build();
        return iAppLifeIndexService.queryForList(searchQuery, EsAppLifeIndex.class);
    }


    /**
     * 聚合app下载量和发版量
     *
     * @param downloadResult
     * @param publishResult
     * @param monthDownloadCount
     * @param monthPublishCount
     * @param esAppInfo
     * @param monthCount
     * @param year
     * @throws Exception
     */
    public void aggAppDownloadPublish(Long downloadResult, Set<String> publishResult, Map<Integer, Long> monthDownloadCount, Map<Integer, Set<String>> monthPublishCount, EsAppInfo esAppInfo, int monthCount, String year) throws Exception {
        List<AppChannelEntity> appChannelEntityList = esAppInfo.getChannelList();
        List<Integer> aList = Arrays.asList(1, 3, 5, 7, 8, 10, 12);
        List<Integer> bList = Arrays.asList(4, 6, 9, 11);

        for (AppChannelEntity appChannelEntity : appChannelEntityList) {
            String channelId = appChannelEntity.getChannelId();
            for (int i = 1; i <= monthCount; i++) {
                String endTime = "";
                if (aList.contains(i)) {
                    endTime = year + "-" + (i < 10 ? "0" + i : i) + "-31 23:59:59";
                }
                if (bList.contains(i)) {
                    endTime = year + "-" + (i < 10 ? "0" + i : i) + "-30 23:59:59";
                }
                if (i == 2 && Year.isLeap(Integer.parseInt(year))) {
                    endTime = year + "-" + (i < 10 ? "0" + i : i) + "-29 23:59:59";
                }
                if (i == 2 && !Year.isLeap(Integer.parseInt(year))) {
                    endTime = year + "-" + (i < 10 ? "0" + i : i) + "-28 23:59:59";
                }
                BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
                boolQueryBuilder.must(QueryBuilders.termQuery("app_id", esAppInfo.getId()));
                boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.termQuery("channel_list.channel_id", channelId), ScoreMode.None));
                boolQueryBuilder.must(QueryBuilders.nestedQuery("channel_list", QueryBuilders.rangeQuery("channel_list.publish_time").lte(endTime).format("yyyy-MM-dd HH:mm:ss"), ScoreMode.None));
                NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "channel_list");
                FilterAggregationBuilder filterAggs = AggregationBuilders.filter(AGGSNAME, QueryBuilders.termQuery("channel_list.channel_id", channelId));
                MaxAggregationBuilder maxAggs = AggregationBuilders.max(AGGSNAME).field("channel_list.download_count");
                filterAggs.subAggregation(maxAggs);
                nestAggs.subAggregation(filterAggs);
                SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
                String[] includeFields = {"app_version"};
                searchSourceBuilder.query(boolQueryBuilder).fetchSource(includeFields, null).aggregation(nestAggs);
                SearchResult searchResult = elasticSearchDao.search("zy_masp_package_index", EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
                MetricAggregation aggregations = searchResult.getAggregations();
                ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
                FilterAggregation filterAggregation = scriptedMetricAggregation.getFilterAggregation(AGGSNAME);
                MaxAggregation maxAggregation = filterAggregation.getMaxAggregation(AGGSNAME);
                Double maxValue = maxAggregation.getMax();
                if (maxValue == null) {
                    maxValue = 0d;
                }

                Long eveMonthDownload = Convert.toLong(maxValue);
                List<EsPackageInfo> esPackageInfoList = searchResult.getSourceAsObjectList(EsPackageInfo.class, true);

                if (i == monthCount) {
                    downloadResult = downloadResult + eveMonthDownload;
                    if (!CollectionUtils.isEmpty(esPackageInfoList)) {
                        publishResult.addAll(esPackageInfoList.stream().map(esPackageInfo -> esPackageInfo.getAppVersion()).collect(Collectors.toList()));
                    }
                }

                if (monthDownloadCount.get(i) != null) {
                    Long downloadCount = monthDownloadCount.get(i);
                    downloadCount = downloadCount + eveMonthDownload;
                    monthDownloadCount.put(i, downloadCount);
                } else {
                    monthDownloadCount.put(i, eveMonthDownload);
                }
                Set<String> publishSet = new HashSet<>();
                if (!CollectionUtils.isEmpty(esPackageInfoList)) {
                    if (monthPublishCount.get(i) != null) {
                        publishSet = monthPublishCount.get(i);
                        publishSet.addAll(esPackageInfoList.stream().map(esPackageInfo -> esPackageInfo.getAppVersion()).collect(Collectors.toList()));
                    }
                    publishSet.addAll(esPackageInfoList.stream().map(esPackageInfo -> esPackageInfo.getAppVersion()).collect(Collectors.toList()));
                }
                monthPublishCount.put(i, publishSet);
            }
        }
    }

    @Override
    public BrandExposureVo brandExposure(BrandExposureDto brandExposureDto) throws Exception {
        // 根据公司 + 行业 + appType +
        List<EsAppLifeIndex> appLifeIndices = iAppLifeIndexService.getSelfAppList(CompanyDetailDto.builder()
                .appNames(brandExposureDto.getAppNames())
                .appTypeEnum(brandExposureDto.getAppTypeEnum())
                .industrySecondId(brandExposureDto.getIndustryId())
                .companyInfoId(brandExposureDto.getCompanyId())
                .isOffShelf("2")
                .build());
        if (CollectionUtils.isEmpty(appLifeIndices)) {
            return BrandExposureVo.builder()
                    .build();
        }

        //EsAppLifeIndex esAppLifeIndex = appLifeIndices.get(0);

        //String industryId = queryIndustryIdByApp(esAppLifeIndex);

        // 获取企业的行业
        String modifyTime = appLifeIndices.get(0).getModifyTime();
        List<MonthAggregationData> monthAggregationDatas = new ArrayList<>();
        if (StringUtils.isNotEmpty(brandExposureDto.getIndustryId())) {
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            // 设置二级行业的条件
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, brandExposureDto.getIndustryId()));
            // 设置appType
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", brandExposureDto.getAppTypeEnum().getValue()));
            // 设置
            // 查询行业最优,行业均值
            monthAggregationDatas = esCommonQueryService.fetchSafeRiskAverageData("eve_month_brand_exposure",
                    "app_brand_exposure", "month", EsInfoConstant.FILED_APP_LIFE_INDEX, boolQueryBuilder);
        }

        // monthAggregationDatas 基于
        // 构造耗月度的曝光指标
        List<MonthlyAppDataVo> appEveMonthIndexInfo = buildMonthBaseData(appLifeIndices, "eveMonthBrandExposure");
        // 构造月度均值
        return BrandExposureVo.builder()
                .monthAggregationDatas(monthAggregationDatas)
                .appEveMonthIndexInfo(appEveMonthIndexInfo)
                .modifyTime(modifyTime)
                .build();
    }

    private String queryIndustryIdByApp(EsAppLifeIndex esAppLifeIndex) throws Exception {
        String companyId = esAppLifeIndex.getDevelopSubjectId().get(0).getId();

        // 基于 companyId 查询出 公司的行业信息
        CompanyDetail esCompanyInfos = companySearchService.findCompanyInfo(companyId);

        return esCompanyInfos.getIndustryEntity().getIndustrySecondId();
    }

    private List<MonthlyAppDataVo> buildMonthBaseData(List<EsAppLifeIndex> appLifeIndices, String indexType) {
        return appLifeIndices.stream().filter(item -> !CollectionUtils.isEmpty(item.getAppEveMonthIndexInfo())).map(esAppLifeIndex -> {
            List<AppEveMonthIndexInfo> appEveMonthIndexInfos = esAppLifeIndex.getAppEveMonthIndexInfo();
            // appEveMonthIndexInfos 进行根据month转map
            Map<Integer, AppEveMonthIndexInfo> monthAppEveMonthIndexInfoMap = appEveMonthIndexInfos.stream()
                    .collect(Collectors.toMap(AppEveMonthIndexInfo::getMonth, item -> item, (v1, v2) -> v1));
            // 获取month集合
            Set<Integer> months = monthAppEveMonthIndexInfoMap.keySet();
            List<Integer> monthSort = MonthUtil.monthSort(months);
            appEveMonthIndexInfos = monthSort.stream().map(month -> monthAppEveMonthIndexInfoMap.get(month)).collect(Collectors.toList());
            List<AppEveMonthIndexInfoVo> appEveMonthIndexInfoVos = new ArrayList<>();
            for (AppEveMonthIndexInfo appEveMonthIndex : appEveMonthIndexInfos) {
                BigDecimal indexData = null;
                switch (indexType) {
                    case "eveMonthBrandExposure":
                        indexData = Objects.isNull(appEveMonthIndex.getEveMonthBrandExposure()) ? null : BigDecimal.valueOf(appEveMonthIndex.getEveMonthBrandExposure());
                        break;
                    case "eveMonthUserEvaluateScore":
                        indexData = Objects.isNull(appEveMonthIndex.getEveMonthUserEvaluateScore()) ? null : BigDecimal.valueOf(appEveMonthIndex.getEveMonthUserEvaluateScore());


                }
                AppEveMonthIndexInfoVo appEveMonthIndexInfoVo = AppEveMonthIndexInfoVo.builder()
                        .indexData(indexData)
                        .month(appEveMonthIndex.getMonth())
                        .build();
                appEveMonthIndexInfoVos.add(appEveMonthIndexInfoVo);
            }
            return MonthlyAppDataVo.builder()
                    .appName(esAppLifeIndex.getName())
                    .appId(esAppLifeIndex.getId())
                    .suspectedToBe(esAppLifeIndex.getSuspectedToBe())
                    .appEveMonthIndexInfoVos(appEveMonthIndexInfoVos)
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public BrandExposureVo gracesData(BrandExposureDto brandExposureDto) throws Exception {
        // 根据公司 + 行业 + appType +
        List<EsAppLifeIndex> appLifeIndices = iAppLifeIndexService.getSelfAppList(CompanyDetailDto.builder()
                .appNames(brandExposureDto.getAppNames())
                .appTypeEnum(brandExposureDto.getAppTypeEnum())
                .industrySecondId(brandExposureDto.getIndustryId())
                .companyInfoId(brandExposureDto.getCompanyId())
                .isOffShelf("2")
                .build());
        if (CollectionUtils.isEmpty(appLifeIndices)) {
            return BrandExposureVo.builder()
                    .build();
        }
        String modifyTime = appLifeIndices.get(0).getModifyTime();
        //EsAppLifeIndex esAppLifeIndex = appLifeIndices.get(0);

        List<MonthAggregationData> monthAggregationDatas = new ArrayList<>();
        // 设置二级行业的条件
        if (StringUtils.isNotBlank(brandExposureDto.getIndustryId())) {
            //String industryId = queryIndustryIdByApp(esAppLifeIndex);
            BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, brandExposureDto.getIndustryId()));
            // 设置appType
            boolQueryBuilder.must(QueryBuilders.termQuery("app_type", brandExposureDto.getAppTypeEnum().getValue()));
            // 设置
            // 查询行业最优,行业均值
            monthAggregationDatas = esCommonQueryService.fetchSafeRiskAverageData("eve_month_user_evaluate_score",
                    "app_brand_exposure", "month", EsInfoConstant.FILED_APP_LIFE_INDEX, boolQueryBuilder);
        }


        // monthAggregationDatas 根据month进行从小到大排序
        List<MonthlyAppDataVo> appEveMonthIndexInfo = buildMonthBaseData(appLifeIndices, "eveMonthUserEvaluateScore");
        // 构造月度均值
        return BrandExposureVo.builder()
                .monthAggregationDatas(monthAggregationDatas)
                .appEveMonthIndexInfo(appEveMonthIndexInfo)
                .modifyTime(modifyTime)
                .build();
    }

    @Override
    public List<CompanyAppsVo> queryCompanyAppList(CompanyAppDto companyAppDto) throws ServiceException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        if (StringUtils.isNotEmpty(companyAppDto.getAppType())) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", companyAppDto.getAppType()));
        }
        if (StringUtils.isNotEmpty(companyAppDto.getIndustryId())) {
            boolQueryBuilder.must(QueryBuilders.termsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyAppDto.getIndustryId()));
        }
        // 新增应用在架的条件
        //boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termsQuery("develop_subject_id.id", companyAppDto.getId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termsQuery("bussiness_subject_id.id", companyAppDto.getId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyAppDto.getId());
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(
                        new FetchSourceFilter(new String[]{"id", "app_type", "name", "economy_industry_info","suspected_to_be"}, null))
                .withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC),
                        SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .build();
        List<EsAppLifeIndex> appLifeIndexList = iAppLifeIndexService.queryForList(searchQuery, EsAppLifeIndex.class);
        if (appLifeIndexList == null || appLifeIndexList.isEmpty()) {
            return Collections.emptyList();
        }

        List<CompanyAppsVo> respList = new ArrayList<>(appLifeIndexList.size());
        for (int i = 0; i < appLifeIndexList.size(); i++) {
            EsAppLifeIndex info = appLifeIndexList.get(i);
            CompanyAppsVo vo = new CompanyAppsVo();
            vo.setId(info.getId());
            vo.setName(info.getName());
            vo.setAppType(info.getAppType());
            vo.setSuspectedToBe(info.getSuspectedToBe());
            if (null != info.getEconomyIndustryInfo()) {
                vo.setIndustryId(info.getEconomyIndustryInfo().getIndustrySecondId());
                vo.setIndustryName(info.getEconomyIndustryInfo().getIndustrySecondName());
            }
            respList.add(vo);
        }
        return respList;
    }

    @Override
    public List<EsAppInfo> queryOfflineSelfAppList(CompanyDetailDto companyDetailDto) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));
        //只查询下架的
        boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 1));

        if (StringUtils.isNotEmpty(companyDetailDto.getIndustrySecondId())) {
            boolQueryBuilder.must(QueryBuilders.nestedQuery(
                    "category_list",
                    QueryBuilders.termQuery(EsFieldConstant.FIELD_CATEGORY_INFO_ID, companyDetailDto.getIndustrySecondId()),
                    ScoreMode.None
            ));
        }
        // 增加 appId条件
        if (!CollectionUtils.isEmpty(companyDetailDto.getAppNames())) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("name.keyword", companyDetailDto.getAppNames()));
        }
        if (StringUtils.isNotEmpty(companyDetailDto.getCompanyInfoId())) {
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            boolQueryBuilder.must(should);
        }
        NativeSearchQuery appListQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        return super.queryForListData(appListQuery, EsAppInfo.class);
    }

    /**
     * 渠道覆盖率
     *
     * @param channelCoverRateDto
     * @return 返回app对应的渠道列表
     * @throws Exception
     */
    @Override
    public ChannelCoverRateVo channelCoverRateNew(ChannelCoverRateDto channelCoverRateDto) throws Exception {
        PageList pageList = iAppLifeIndexService.getAppLifeIndexList(channelCoverRateDto);
        List<EsAppLifeIndex> appLifeIndices = pageList.getList();
        if (CollectionUtils.isEmpty(appLifeIndices)) {
            return ChannelCoverRateVo.builder().build();
        }
        // appLifeIndices
        List<AppChannelCoverRateVo> appChannelCoverRateVos = new ArrayList<>(appLifeIndices.size());

        for (EsAppLifeIndex esAppInfo : appLifeIndices) {
            // 获取行业id
            AppChannelCoverRateVo appChannelCoverRateVo = AppChannelCoverRateVo.builder()
                    .appId(esAppInfo.getId())
                    .assetName(esAppInfo.getName())
                    .channelCoverRate(BigDecimal.valueOf(esAppInfo.getChannelCoverRatio()))
                    //.industryChannelCoverRate(industryAverage)
                    //.industryChannelCoverRateRanking(rank)
                    .suspectedToBe(esAppInfo.getSuspectedToBe())
                    .appType(esAppInfo.getAppType())
                    .build();
            appChannelCoverRateVos.add(appChannelCoverRateVo);
            if (Objects.nonNull(esAppInfo.getEconomyIndustryInfo()) && StringUtils.isNotEmpty(esAppInfo.getEconomyIndustryInfo().getIndustrySecondId())) {
                String industrySecondId = esAppInfo.getEconomyIndustryInfo().getIndustrySecondId();

                BigDecimal industryAverage = esCommonQueryService.countIndustryAverage(industrySecondId, EsInfoConstant.FILED_APP_LIFE_INDEX, "channel_cover_ratio",2);
                // 计算排名
                BigDecimal rank = esCommonQueryService.calculateRankSelectIndustry(industrySecondId, "channel_cover_ratio", esAppInfo.getChannelCoverRatio(),
                        "channel_cover_ratio", "", EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, EsInfoConstant.FILED_APP_LIFE_INDEX, true);

                appChannelCoverRateVo.setIndustryChannelCoverRate(industryAverage);
                appChannelCoverRateVo.setIndustryChannelCoverRateRanking(rank);
                appChannelCoverRateVo.setIndustryId(industrySecondId);
            }
        }

        return ChannelCoverRateVo.builder().total(pageList.getTotal()).appChannelCoverRates(appChannelCoverRateVos).build();
    }


    public static void main(String[] args) {
        Double x = 5.71E10;
        System.out.println(Convert.toLong(x));

        Map<Integer, Set<String>> map = new HashMap<>();
        Set<String> set = new HashSet<>();
        set.add("1");
        map.put(1, set);
        if (map.get(1) != null) {
            Set<String> tt = map.get(1);
            tt.add("2");
        }
        System.out.println(map);
    }

	@Override
	public void aggsSameName(String companyId) {
		try {
			if(redisTemplate.hasKey(RedisStrConstant.SAME_NAME_AGGS + companyId) && redisTemplate.opsForHash().hasKey(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId)) {
				return;
			}
			// 查询最近两年更新的，安卓/ios名称去重后的appid，并缓存到redis
			BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
	        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type.keyword", "1","2"));
	        boolQueryBuilder.must(QueryBuilders.rangeQuery("latest_version_last_publish_time")
	                .gte("now-2y/d"));
	        // 新增应用在架的条件
	        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
	        BoolQueryBuilder should = QueryBuilders.boolQuery();
	        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
	        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
	        boolQueryBuilder.must(should);
	        
	        TermsAggregationBuilder fieldAggs1 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_type.keyword").size(2);
	        
	        TermsAggregationBuilder fieldAggs2 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("name.keyword").size(10000);
	        
	        TopHitsAggregationBuilder fieldAggs3 = AggregationBuilders.topHits(StrConstant.AGGSNAME)
	        		.size(1)
	        		.sort("all_channel_down_total", SortOrder.DESC)
	        		.fetchSource("id", null);
	        fieldAggs1.subAggregation(fieldAggs2);
	        fieldAggs2.subAggregation(fieldAggs3);
	        
	        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
	        searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs1).size(0);
	        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
	        
	        List<String> appIds = new ArrayList<>();
	        
	        MetricAggregation aggregations = searchResult.getAggregations();
	        TermsAggregation termsAggregation1 = aggregations.getTermsAggregation(StrConstant.AGGSNAME);
	        List<TermsAggregation.Entry> buckets = termsAggregation1.getBuckets();
	        if (buckets.size() > 0) {
	            for(TermsAggregation.Entry temp : buckets) {
	            	TermsAggregation termsAggregation2 = temp.getTermsAggregation(StrConstant.AGGSNAME);
	            	List<TermsAggregation.Entry> buckets2 = termsAggregation2.getBuckets();
	            	if (buckets2.size() > 0) {
	            		for(TermsAggregation.Entry temp2 : buckets2) {
	            			TopHitsAggregation topHitsAggregation = temp2.getTopHitsAggregation(StrConstant.AGGSNAME);
            				appIds.add(topHitsAggregation.getFirstHit(EsAppInfo.class).source.getId());
	            		}
	            	}
	            }
	        }
	        
	        if(!CollectionUtils.isEmpty(appIds)) {
	        	redisTemplate.opsForSet().add(RedisStrConstant.SAME_NAME_AGGS + companyId, appIds.toArray(new String[0]));
	        }
	        
	        aggsSameNameCount(companyId, appIds);
		
		} catch (Exception e) {
			logger.error("",e);
		}
	}

    @Override
    public List<EsAppInfo> getAppListByCompanyId(String companyId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type", "1","2"));
        // 新增应用在架的条件
        boolQueryBuilder.mustNot(QueryBuilders.termQuery("is_off_shelf", 1));
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyId), ScoreMode.None));
        boolQueryBuilder.must(should);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "all_channel_down_total", "develop_subject_id", "bussiness_subject_id", "app_type", "name", "first_publish_time", "section_list","record_info"}, null))
                .build();
        SearchHits<EsAppInfo> search = elasticsearchRestTemplate.search(searchQuery, EsAppInfo.class);
        if (!search.hasSearchHits()) {
            return Collections.emptyList();
        }
        return search.getSearchHits().stream()
                .map(SearchHit::getContent)
                .collect(Collectors.toList());
    }

    @Override
    public List<EsAppInfo> getAppInfoFlowDetailByAppIds(List<String> appIds) {
        NativeSearchQuery query = new NativeSearchQueryBuilder()
                .withQuery(QueryBuilders.boolQuery()
                        .must(QueryBuilders.termsQuery("id", appIds))
                )
                .build();
        SearchHits<EsAppInfo> hits = elasticsearchRestTemplate.search(query, EsAppInfo.class);
        return hits.stream().map(SearchHit::getContent).collect(Collectors.toList());
    }

    private void aggsSameNameCount(String companyId, List<String> appIds) {
		
		// 查询最近两年更新的，安卓/ios名称去重后的appid，并缓存到redis
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", appIds));
        
        TermsAggregationBuilder fieldAggs1 = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_type.keyword").size(2);
        
        CardinalityAggregationBuilder fieldAggs2 = AggregationBuilders.cardinality(StrConstant.AGGSNAME).field("id.keyword");
        
        fieldAggs1.subAggregation(fieldAggs2);
        
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs1).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        
        Long android = 0L;
        Long ios = 0L;
        MetricAggregation aggregations = searchResult.getAggregations();
        TermsAggregation termsAggregation1 = aggregations.getTermsAggregation(StrConstant.AGGSNAME);
        List<TermsAggregation.Entry> buckets = termsAggregation1.getBuckets();
        if (buckets.size() > 0) {
            for(TermsAggregation.Entry temp : buckets) {
            	CardinalityAggregation cardinalityAggregation = temp.getCardinalityAggregation(StrConstant.AGGSNAME);
            	if(StrConstant.ANDROID.equals(temp.getKey()) ) {
            		android = cardinalityAggregation.getCardinality();
            	}else if(StrConstant.IOS.equals(temp.getKey()) ) {
            		ios = cardinalityAggregation.getCardinality();
            	}
            }
        }
        
        redisTemplate.opsForHash().put(RedisStrConstant.SAME_NAME_AGGS_COUNT, companyId, StrUtil.join(StrConstant.commaEn, android, ios));
	}
}
