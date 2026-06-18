package cn.ijiami.appcha.service.section.impl;

import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.entity.EsCompanyAppName;
import cn.ijiami.appcha.entity.EsCompanyInfo;
import cn.ijiami.appcha.entity.armp.section.SectionRanking;
import cn.ijiami.appcha.mapper.armp.section.SectionRankingMapper;
import cn.ijiami.appcha.service.section.SectionService;
import cn.ijiami.appcha.util.DateUtils;
import cn.ijiami.appcha.util.RsaUtil;
import cn.ijiami.common.dto.section.SectionCompanyDto;
import cn.ijiami.common.dto.section.SectionRankingDto;
import cn.ijiami.common.enums.company.detail.AppTypeEnum;
import cn.ijiami.common.search.CompanyDetail;
import cn.ijiami.common.vo.section.SectionRankingVo;
import cn.zyn.framework.web.page.PageList;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.commons.collections.CollectionUtils;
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
import org.elasticsearch.search.aggregations.BucketOrder;
import org.elasticsearch.search.aggregations.bucket.filter.FilterAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.filter.ParsedFilter;
import org.elasticsearch.search.aggregations.bucket.nested.*;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedLongTerms;
import org.elasticsearch.search.aggregations.bucket.terms.ParsedTerms;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.*;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2025-12-11 11:19
 */

@Service
public class SectionServiceImpl implements SectionService {

    private static final Logger logger = LoggerFactory.getLogger(SectionServiceImpl.class);

    @Autowired
    private SectionRankingMapper sectionRankingMapper;

    @Autowired
    private RestHighLevelClient restHighLevelClient;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Override
    public Map<String, Object> rankingList(SectionRankingDto sectionRankingDto) {
        Map<String, Object> resultMap = new HashMap<>();
        PageList<SectionRankingVo> pageList = new PageList<>();
        if(sectionRankingDto.getPage()<= 0){
            sectionRankingDto.setPage(1);
        }
        if(sectionRankingDto.getRows()<= 0){
            sectionRankingDto.setRows(10);
        }
        //查询排名中最大的年月 用来进行列表查询
        QueryWrapper<SectionRanking> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("year");
        queryWrapper.orderByDesc("month");
        queryWrapper.last(" limit 1 ");
        SectionRanking sectionRanking = sectionRankingMapper.selectOne(queryWrapper);
        if (null == sectionRanking){
            return null;
        }
        sectionRankingDto.setMonth(sectionRanking.getMonth());
        sectionRankingDto.setYear(sectionRanking.getYear());
        //查询上月排名
        List<SectionRankingVo> sectionRankingVos =  sectionRankingMapper.querySectionRankingList(sectionRankingDto);
        //环比  跟上上月对比得到上升或下降排名
        List<SectionRankingVo> sectionRankingVoList =  comparisonRanking(sectionRankingVos,sectionRankingDto);

        List<Long> idList = sectionRankingVoList.stream()
                .map(SectionRankingVo::getSectionId)
                .collect(Collectors.toList());
        //获取应用数量 根据section_id分组
        Map<Long, Long> appNumMap = getAppNum(idList);
        //获取下载量 根据section_id分组
        Map<Long, Long> appTotalDownloadNumMap = getAppTotalDownloadNum(idList);
        //获取企业数量 根据section_id分组
        Map<Long, Long> companyNumMap = getCompanyNum(idList);
        //组装数据
        sectionRankingVoList.forEach(vo -> {
            Long sectionId = vo.getSectionId();
            if (sectionId != null && appNumMap.containsKey(sectionId)) {
                Long appNum = appNumMap.get(sectionId);
                vo.setAppNum(appNum != null ? appNum : 0);
            } else {
                vo.setAppNum(0L);
            }
            if (sectionId != null && appTotalDownloadNumMap.containsKey(sectionId)) {
                Long downloadNum = appTotalDownloadNumMap.get(sectionId);
                vo.setAppTotalDownloadNum(downloadNum != null ? downloadNum : 0);
            } else {
                vo.setAppTotalDownloadNum(0L);
            }
            if (sectionId != null && companyNumMap.containsKey(sectionId)) {
                Long companyNum = companyNumMap.get(sectionId);
                vo.setCompanyNum(companyNum != null ? companyNum : 0);
            } else {
                vo.setCompanyNum(0L);
            }
        });
        long total = sectionRankingMapper.querySectionRankingListCount(sectionRankingDto);
        pageList.setList(sectionRankingVoList);
        pageList.setPageNum(sectionRankingDto.getRows());
        pageList.setPageSize(sectionRankingDto.getPage());
        pageList.setTotal(total);

        String yearMonthStr = sectionRanking.getYear()+"-"+sectionRanking.getMonth();

        resultMap.put("dataList", pageList);
        resultMap.put("dataUpdateTime", getLastDayOfMonth(yearMonthStr));
        return resultMap;
    }

    @Override
    public PageList<CompanyDetail> companyList(SectionCompanyDto sectionCompanyDto) throws Exception{
        PageList<CompanyDetail> newPageList = new PageList<>();
        if(sectionCompanyDto.getPage() <= 0){
            sectionCompanyDto.setPage(1);
        }
        if(sectionCompanyDto.getRows() <= 0){
            sectionCompanyDto.setRows(10);
        }
        //根据板块id查询应用索引聚合去重后得到企业id集合
        List<String> companyIdList = queryDistinctSubjectIds(sectionCompanyDto.getId());
        if (companyIdList == null){
            return null;
        }
        int page = sectionCompanyDto.getPage();
        int rows = sectionCompanyDto.getRows();
        int total = companyIdList.size();
        int fromIndex = (page - 1) * rows;
        int toIndex = Math.min(fromIndex + rows, total);
        // 避免越界
        List<String> pagedCompanyIdList;
        if (fromIndex >= total) {
            pagedCompanyIdList = new ArrayList<>(); // 返回空列表
        } else {
            pagedCompanyIdList = companyIdList.subList(fromIndex, toIndex);
        }
        List<CompanyDetail> companyDetailList = new ArrayList<>();
        //根据企业id集合查询企业信息
        List<EsCompanyInfo> esCompanyInfoList = findCompaniesByIds(pagedCompanyIdList);
        // 保持原始 id 顺序
        Map<String, EsCompanyInfo> idToCompanyMap = esCompanyInfoList.stream()
                .collect(Collectors.toMap(EsCompanyInfo::getId, c -> c));
        List<EsCompanyInfo> orderedList = pagedCompanyIdList.stream()
                .map(idToCompanyMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        //循环转换
        for (EsCompanyInfo esCompanyInfo : orderedList) {
            if (StringUtils.isNotEmpty(esCompanyInfo.getMailbox()) && StringUtils.isEmpty(RsaUtil.rsaDecodeJs(esCompanyInfo.getMailbox()))) {
                esCompanyInfo.setMailbox(RsaUtil.rsaEncryption(esCompanyInfo.getMailbox()));
            }
            if(StringUtils.isNotEmpty(esCompanyInfo.getRegistrationDate())){
                esCompanyInfo.setRegistrationDate(DateUtils.dateFormatConvert(esCompanyInfo.getRegistrationDate()));
            }
            if(StringUtils.isNotEmpty(esCompanyInfo.getRegistrationCapital()) && "个体工商户".equals(esCompanyInfo.getRegistrationCapital())){
                esCompanyInfo.setRegistrationCapital("-");
            }
            CompanyDetail companyDetail = new CompanyDetail();
            BeanUtils.copyProperties(esCompanyInfo, companyDetail);

            List<EsCompanyAppName> esCompanyAppNames = esCompanyInfo.getAppNameList();
            if(!org.springframework.util.CollectionUtils.isEmpty(esCompanyAppNames)){
                for (EsCompanyAppName esCompanyAppName : esCompanyAppNames) {
                    if(String.valueOf(AppTypeEnum.ANDROID.getValue()).equals(esCompanyAppName.getAppType())){
                        companyDetail.setAndroid(true);
                    } else if(String.valueOf(AppTypeEnum.IOS.getValue()).equals(esCompanyAppName.getAppType())){
                        companyDetail.setIos(true);
                    } else if(String.valueOf(AppTypeEnum.WECHAT.getValue()).equals(esCompanyAppName.getAppType())){
                        companyDetail.setPub(true);
                    }else if(String.valueOf(AppTypeEnum.WECHAT_APPLET.getValue()).equals(esCompanyAppName.getAppType())){
                        companyDetail.setMini(true);
                    }
                }
            }
            companyDetailList.add(companyDetail);
        }

        //判断是否在应用查企业索引中存在
        updateExistAppcha(companyDetailList);

        newPageList.setTotal(total);
        newPageList.setTotalPage((total + (long) rows - 1L) / (long) rows);
        newPageList.setPageNum(page);
        newPageList.setPageSize(rows);
        newPageList.setList(companyDetailList);
        return newPageList;
    }

    private List<EsCompanyInfo> findCompaniesByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return new ArrayList<>();
        }
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", ids));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withMaxResults(ids.size())
                .build();
        SearchHits<EsCompanyInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
        List<EsCompanyInfo> resultList = new ArrayList<>();
        searchHits.forEach(hit -> resultList.add(hit.getContent()));
        return resultList;
    }

    private List<SectionRankingVo> comparisonRanking(List<SectionRankingVo> sectionRankingVoList,SectionRankingDto sectionRankingDto){
        QueryWrapper<SectionRanking> queryWrapper = new QueryWrapper<>();
        //获取上上月  以及年  避免跨年问题
        Integer[] yearMonth = getPreviousYearMonth(sectionRankingDto.getYear(),sectionRankingDto.getMonth());
        queryWrapper.eq("year",yearMonth[0]);
        queryWrapper.eq("month",yearMonth[1]);
        List<SectionRanking> sectionRankingList = sectionRankingMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(sectionRankingList)) {
            return sectionRankingVoList;
        }
        // 构建上月排名Map
        Map<Long, Integer> previousMap = sectionRankingList.stream()
                .filter(item -> item.getSectionId() != null && item.getRanking() != null)
                .collect(Collectors.toMap(
                        SectionRanking::getSectionId,
                        SectionRanking::getRanking
                ));

        // 遍历本月，计算变化（只包含上月有排名的section）
        return sectionRankingVoList.stream()
                .peek(current -> {
                    if (current.getSectionId() == null || current.getRanking() == null) {
                        current.setRelativeRatio(null);
                        return;
                    }
                    Integer previousRank = previousMap.get(current.getSectionId());
                    if (previousRank == null) {
                        current.setRelativeRatio(null);
                        return;
                    }

                    int change = previousRank - current.getRanking();
                    current.setRelativeRatio(change > 0 ? "+" + change : String.valueOf(change));
                })
                .collect(Collectors.toList());
    }

    private Map<Long, Long> getAppNum(List<Long> sectionIds) {
        if (CollectionUtils.isEmpty(sectionIds)) {
            return Collections.emptyMap();
        }
        try {
            SearchRequest searchRequest = new SearchRequest(EsAppInfoConstant.INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            //构建根查询：app_type
            BoolQueryBuilder rootQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("app_type.keyword", "1", "2"));

            //构建 nested 查询，严格限制 section_list.status=1
            BoolQueryBuilder nestedBool = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("section_list.section_id", sectionIds))
                    .must(QueryBuilders.termQuery("section_list.status", 1));

            NestedQueryBuilder nestedQuery = QueryBuilders.nestedQuery(
                    "section_list",
                    nestedBool,
                    ScoreMode.None
            );
            rootQuery.filter(nestedQuery);
            sourceBuilder.query(rootQuery);

            //聚合：nested(section_list) -> filter(status=1) -> terms(section_id)
            NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("sections", "section_list");

            // filter 聚合确保只统计 status=1 的 nested 文档
            FilterAggregationBuilder filterAgg = AggregationBuilders.filter(
                    "filter_section",
                    QueryBuilders.termQuery("section_list.status", 1)
            );

            TermsAggregationBuilder termsAgg = AggregationBuilders.terms("section_groups")
                    .field("section_list.section_id")
                    .size(sectionIds.size());

            filterAgg.subAggregation(termsAgg);
            nestedAgg.subAggregation(filterAgg);
            sourceBuilder.aggregation(nestedAgg);
            sourceBuilder.size(0); // 只要聚合结果

            searchRequest.source(sourceBuilder);

            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            // 解析结果
            return parseAggregationResponse(response, sectionIds);
        } catch (IOException e) {
            logger.error("查询失败", e);
            throw new RuntimeException("ES查询失败", e);
        }
    }


    private Map<Long, Long> getAppTotalDownloadNum(List<Long> sectionIds) {
        if (CollectionUtils.isEmpty(sectionIds)) {
            return Collections.emptyMap();
        }

        Map<Long, Long> resultMap = new HashMap<>();
        sectionIds.forEach(id -> resultMap.put(id, 0L)); // 初始化

        try {
            SearchRequest searchRequest = new SearchRequest(EsAppInfoConstant.INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            // 根查询：app_type
            BoolQueryBuilder rootQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("app_type.keyword", "1", "2"));

            // nested 查询：section_list
            BoolQueryBuilder nestedBool = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("section_list.section_id", sectionIds))
                    .must(QueryBuilders.termQuery("section_list.status", 1));

            NestedQueryBuilder nestedQuery = QueryBuilders.nestedQuery(
                    "section_list",
                    nestedBool,
                    ScoreMode.None
            );

            rootQuery.filter(nestedQuery);
            sourceBuilder.query(rootQuery);

            // 聚合构建
            NestedAggregationBuilder nestedAgg = AggregationBuilders.nested("sections", "section_list");

            FilterAggregationBuilder filterAgg = AggregationBuilders.filter(
                    "filter_section",
                    QueryBuilders.termQuery("section_list.status", 1)
            );

            TermsAggregationBuilder sectionAgg = AggregationBuilders.terms("section_groups")
                    .field("section_list.section_id")
                    .size(sectionIds.size());

            ReverseNestedAggregationBuilder reverseNestedAgg = AggregationBuilders.reverseNested("to_root");

            SumAggregationBuilder sumDownloadNumAgg = AggregationBuilders.sum("total_download_num")
                    .field("all_channel_down_total");

            // 组装聚合层级
            reverseNestedAgg.subAggregation(sumDownloadNumAgg);
            sectionAgg.subAggregation(reverseNestedAgg);
            filterAgg.subAggregation(sectionAgg);
            nestedAgg.subAggregation(filterAgg);

            sourceBuilder.aggregation(nestedAgg);
            sourceBuilder.size(0);

            searchRequest.source(sourceBuilder);

            SearchResponse response = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            return parseCorrectedResponse(response, sectionIds);

        } catch (IOException e) {
            logger.error("查询失败", e);
            return resultMap;
        }
    }


    public Map<Long, Long> getCompanyNum(List<Long> sectionIds) {
        if (CollectionUtils.isEmpty(sectionIds)) {
            return Collections.emptyMap();
        }

        // 初始化结果，防止没数据的 section 丢失
        Map<Long, Long> resultMap = new HashMap<>();
        sectionIds.forEach(id -> resultMap.put(id, 0L));

        try {
            SearchRequest searchRequest = new SearchRequest(EsAppInfoConstant.INDEX_NAME);
            SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();

            BoolQueryBuilder rootQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("app_type.keyword", "1", "2"));

            BoolQueryBuilder sectionExistQuery = QueryBuilders.boolQuery()
                    .must(QueryBuilders.termsQuery("section_list.section_id", sectionIds))
                    .must(QueryBuilders.termQuery("section_list.status", 1));

            NestedQueryBuilder sectionNestedQuery = QueryBuilders.nestedQuery(
                    "section_list",
                    sectionExistQuery,
                    ScoreMode.None
            );

            rootQuery.filter(sectionNestedQuery);
            sourceBuilder.query(rootQuery);

            // 1. 进入 section_list nested
            NestedAggregationBuilder sectionsAgg =
                    AggregationBuilders.nested("sections", "section_list");

            // 2. 过滤有效 section
            FilterAggregationBuilder filterSectionAgg =
                    AggregationBuilders.filter(
                            "filter_section",
                            QueryBuilders.boolQuery()
                                    .must(QueryBuilders.termsQuery("section_list.section_id", sectionIds))
                                    .must(QueryBuilders.termQuery("section_list.status", 1))
                    );

            // 3. 按 section_id 分桶
            TermsAggregationBuilder sectionGroupsAgg =
                    AggregationBuilders.terms("section_groups")
                            .field("section_list.section_id")
                            .size(sectionIds.size());

            // 4. 回到 root（关键！）
            ReverseNestedAggregationBuilder toRootAgg =
                    AggregationBuilders.reverseNested("to_root");

            // 5. 再进入 develop_subject_id nested
            NestedAggregationBuilder subjectNestedAgg =
                    AggregationBuilders.nested("subjects", "develop_subject_id");

            // 6. 公司去重统计
            CardinalityAggregationBuilder companyCountAgg =
                    AggregationBuilders.cardinality("company_count")
                            .field("develop_subject_id.id.keyword")
                            .precisionThreshold(40000);

            subjectNestedAgg.subAggregation(companyCountAgg);
            toRootAgg.subAggregation(subjectNestedAgg);
            sectionGroupsAgg.subAggregation(toRootAgg);
            filterSectionAgg.subAggregation(sectionGroupsAgg);
            sectionsAgg.subAggregation(filterSectionAgg);

            sourceBuilder.aggregation(sectionsAgg);
            sourceBuilder.size(0);
            searchRequest.source(sourceBuilder);


            SearchResponse response =
                    restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);

            if (response.getAggregations() == null) {
                return resultMap;
            }

            ParsedNested sections = response.getAggregations().get("sections");
            if (sections == null) {
                return resultMap;
            }

            ParsedFilter filterSection =
                    sections.getAggregations().get("filter_section");
            if (filterSection == null) {
                return resultMap;
            }

            ParsedLongTerms sectionGroups =
                    filterSection.getAggregations().get("section_groups");
            if (sectionGroups == null) {
                return resultMap;
            }

            for (Terms.Bucket bucket : sectionGroups.getBuckets()) {
                Long sectionId = ((Number) bucket.getKey()).longValue();

                ParsedReverseNested toRoot =
                        bucket.getAggregations().get("to_root");
                if (toRoot == null) {
                    continue;
                }

                ParsedNested subjects =
                        toRoot.getAggregations().get("subjects");
                if (subjects == null) {
                    continue;
                }

                ParsedCardinality companyCount =
                        subjects.getAggregations().get("company_count");
                if (companyCount != null) {
                    resultMap.put(sectionId, companyCount.getValue());
                }
            }

        } catch (IOException e) {
            logger.error("查询公司数量失败", e);
        }

        return resultMap;
    }




    private Map<Long, Long> parseCorrectedResponse(SearchResponse response, List<Long> sectionIds) {
        Map<Long, Long> resultMap = new HashMap<>();
        sectionIds.forEach(id -> resultMap.put(id, 0L)); // 初始化

        if (response.getAggregations() == null) {
            return resultMap;
        }

        try {
            ParsedNested sections = response.getAggregations().get("sections");
            if (sections == null) {
                return resultMap;
            }

            ParsedFilter filterSection = sections.getAggregations().get("filter_section");
            if (filterSection == null) {
                return resultMap;
            }

            ParsedLongTerms sectionGroups = filterSection.getAggregations().get("section_groups");
            if (sectionGroups == null) {
                return resultMap;
            }

            for (Terms.Bucket bucket : sectionGroups.getBuckets()) {
                Long sectionId = ((Number) bucket.getKey()).longValue();
                ParsedReverseNested toRoot = bucket.getAggregations().get("to_root");
                if (toRoot != null) {
                    ParsedSum sum = toRoot.getAggregations().get("total_download_num");
                    if (sum != null) {
                        double value = sum.getValue();
                        if (!Double.isNaN(value) && !Double.isInfinite(value)) {
                            resultMap.put(sectionId, (long) value);
                        }
                    }
                }
            }

        } catch (Exception e) {
            logger.error("解析聚合响应失败", e);
        }
        return resultMap;
    }

    private Map<Long, Long> parseAggregationResponse(SearchResponse response, List<Long> expectedSectionIds) {
        Map<Long, Long> resultMap = new HashMap<>();
        // 先初始化所有预期的sectionId为0
        for (Long sectionId : expectedSectionIds) {
            resultMap.put(sectionId, 0L);
        }
        if (response.getAggregations() == null) {
            return resultMap;
        }
        try {
            ParsedNested sectionsAgg = response.getAggregations().get("sections");
            if (sectionsAgg == null) {
                return resultMap;
            }
            ParsedFilter filterAgg = sectionsAgg.getAggregations().get("filter_section");
            if (filterAgg == null) {
                return resultMap;
            }
            ParsedLongTerms termsAgg = filterAgg.getAggregations().get("section_groups");
            if (termsAgg == null) {
                return resultMap;
            }
            for (Terms.Bucket bucket : termsAgg.getBuckets()) {
                Long sectionId = ((Number) bucket.getKey()).longValue();
                resultMap.put(sectionId, bucket.getDocCount());
            }
        } catch (Exception e) {
            logger.warn("解析聚合响应失败", e);
        }
        return resultMap;
    }

    public String getLastDayOfMonth(String yearMonthStr) {
        // 去空格
        yearMonthStr = yearMonthStr.trim();

        // 处理 yyyyMM
        if (yearMonthStr.length() == 6 && !yearMonthStr.contains("-")) {
            yearMonthStr = yearMonthStr.substring(0, 4) + "-" + yearMonthStr.substring(4);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-M");
        YearMonth yearMonth = YearMonth.parse(yearMonthStr, formatter);

        LocalDate lastDay = yearMonth.atEndOfMonth();
        return lastDay.format(DateTimeFormatter.ISO_DATE);
    }


    private Integer[] getPreviousYearMonth(Integer year, Integer month) {
        if (year == null || month == null) {
            return null;
        }
        int prevYear = year;
        int prevMonth = month - 1;

        if (prevMonth < 1) {
            prevYear--;
            prevMonth = 12;
        }
        return new Integer[]{prevYear, prevMonth};
    }

    public List<String> queryDistinctSubjectIds(Long sectionId) throws IOException {
        BoolQueryBuilder sectionBool = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("section_list.section_id", sectionId))
                .must(QueryBuilders.termQuery("section_list.status", 1));

        NestedQueryBuilder sectionNestedQuery = QueryBuilders.nestedQuery("section_list", sectionBool, ScoreMode.None);

        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        sourceBuilder.size(0);
        sourceBuilder.query(
                QueryBuilders.boolQuery()
                        .filter(sectionNestedQuery)
        );

        NestedAggregationBuilder subjectNestedAgg = AggregationBuilders.nested("subjects", "develop_subject_id");

        TermsAggregationBuilder subjectTermsAgg =
                AggregationBuilders.terms("distinct_subject_id")
                        .field("develop_subject_id.id.keyword")
                        .size(10000)
                        .order(BucketOrder.key(true));

        subjectNestedAgg.subAggregation(subjectTermsAgg);
        sourceBuilder.aggregation(subjectNestedAgg);

        SearchRequest request = new SearchRequest(EsAppInfoConstant.INDEX_NAME);
        request.source(sourceBuilder);

        SearchResponse response = restHighLevelClient.search(request, RequestOptions.DEFAULT);

        // 解析结果
        ParsedNested subjects = response.getAggregations().get("subjects");

        ParsedTerms subjectTerms = subjects.getAggregations().get("distinct_subject_id");

        List<String> subjectIdList = new ArrayList<>();
        for (Terms.Bucket bucket : subjectTerms.getBuckets()) {
            subjectIdList.add(bucket.getKeyAsString());
        }

        return subjectIdList;
    }



    public void updateExistAppcha(List<CompanyDetail> companyDetailList) {
        if (companyDetailList == null || companyDetailList.isEmpty()) {
            return;
        }
        List<String> ids = companyDetailList.stream()
                .map(CompanyDetail::getId)
                .collect(Collectors.toList());

        //查询哪些 id 存在
        Map<String, List<String>> existMap = checkIdsExist(ids);

        Set<String> existSet = new HashSet<>(existMap.getOrDefault("exist", Collections.emptyList()));

        companyDetailList.forEach(company -> {
            if (company.getId() != null && existSet.contains(company.getId())) {
                company.setExistAppcha(true);
            } else {
                company.setExistAppcha(false);
            }
        });
    }

    /**
     * 批量判断哪些 companyId 存在，哪些不存在
     *
     * @param ids       要检查的 id 列表
     * @return Map
     *   - "exist": 存在的 id
     *   - "notExist": 不存在的 id
     */
    public Map<String, List<String>> checkIdsExist(List<String> ids) {
        Map<String, List<String>> resultMap = new HashMap<>();
        resultMap.put("exist", new ArrayList<>());
        resultMap.put("notExist", new ArrayList<>());

        if (ids == null || ids.isEmpty()) {
            return resultMap;
        }
        // 1. 构建 termsQuery 查询所有 ids
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery()
                .must(QueryBuilders.termsQuery("id.keyword", ids));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQuery)
                .withMaxResults(ids.size()) // 返回所有匹配的文档
                .build();
        // 2. 执行查询
        SearchHits<EsCompanyInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
        // 3. 收集存在的 id
        Set<String> existSet = searchHits.getSearchHits().stream()
                .map(hit -> hit.getContent().getId())
                .collect(Collectors.toSet());
        for (String id : ids) {
            if (existSet.contains(id)) {
                resultMap.get("exist").add(id);
            } else {
                resultMap.get("notExist").add(id);
            }
        }
        return resultMap;
    }

}
