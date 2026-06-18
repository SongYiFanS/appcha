package cn.ijiami.appcha.service.impl;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.constant.EsInfoConstant;
import cn.ijiami.appcha.constant.RedisStrConstant;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.statistics.EsAppLifeIndex;
import cn.ijiami.appcha.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.appcha.rest.company.detail.CompanyDetailController;
import cn.ijiami.appcha.service.IAppLifeIndexService;
import cn.ijiami.appcha.service.ICompanyLifeIndexService;
import cn.ijiami.appcha.util.DoubleToBigDecimalUtil;
import cn.ijiami.common.dto.ChannelCoverRateDto;
import cn.ijiami.common.dto.company.detail.CompanyDetailDto;
import cn.ijiami.common.search.OrderItem;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Set;

/**
 * @author moxiaoning
 * @date 2025/2/25
 * @description$
 */
@Service
public class AppLifeIndexServiceImpl extends EsBaseServiceImpl<EsAppLifeIndex> implements IAppLifeIndexService {
    private static final Logger logger = LoggerFactory.getLogger(AppLifeIndexServiceImpl.class);
    @Autowired
    private ICompanyLifeIndexService companyLifeIndexService;
    @Autowired
    private IElasticSearchDao elasticSearchDao;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;


    @Override
    public List<EsAppLifeIndex> getSelfAppList(CompanyDetailDto companyDetailDto) throws ServiceException {
        //获取待清晰app集合数据
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));
        if (StringUtils.isNotEmpty(companyDetailDto.getIndustrySecondId())) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }

        // 增加 appId条件
        if (!CollectionUtils.isEmpty(companyDetailDto.getAppNames())) {
            boolQueryBuilder.must(QueryBuilders.termsQuery("name.keyword", companyDetailDto.getAppNames()));
        }

        // 新增在架的状态
        /*if(StringUtils.isNotEmpty(companyDetailDto.getIsOffShelf())){
            boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", companyDetailDto.getIsOffShelf()));
        }*/
        
        
        if(StringUtils.isNotEmpty(companyDetailDto.getCompanyInfoId())){
            BoolQueryBuilder should = QueryBuilders.boolQuery();
            should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
            boolQueryBuilder.must(should);
            // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
            Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
            if(CollectionUtils.isEmpty(members)) {
            	//如何没有符合条件的Id，这里一条也不让查询出来
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
            }else {
            	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
            }
        }

        NativeSearchQuery appListQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC),
                        SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .build();
        return super.queryForListData(appListQuery, EsAppLifeIndex.class);
    }

    @Override
    public PageList<EsAppLifeIndex> getSelfAppPageList(CompanyDetailDto companyDetailDto) throws ServiceException {
        //获取待清晰app集合数据
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));
        if (companyDetailDto.getIndustrySecondId() != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }
        
        // 构建搜索请求（不限制返回字段）
        NativeSearchQuery appListQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC),
                        SortBuilders.fieldSort("download_count").order(SortOrder.DESC))
                .build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyDetailDto.getPage().intValue() - 1);
        pageArgument.setRows(companyDetailDto.getRows().intValue());
        return super.pageQuery(appListQuery, pageArgument, EsAppLifeIndex.class);
    }

    @Override
    public List<EsAppLifeIndex> getSameIndutrysAppList(CompanyDetailDto companyDetailDto) throws ServiceException {
        //获取待清洗app集合数据 app类型+行业信息条件
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));

        if (companyDetailDto.getIndustrySecondId() != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        NativeSearchQuery appListQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .build();
        return super.queryForListData(appListQuery, EsAppLifeIndex.class);
    }

    @Override
    public BigDecimal countAvgByField(String appType, String industrySecondId, String fieldKey) throws IOException {
        SearchRequest searchRequest = new SearchRequest(EsInfoConstant.FILED_APP_LIFE_INDEX);
        SearchSourceBuilder sourceBuilder = new SearchSourceBuilder();
        // 1. 筛选条件组合
        BoolQueryBuilder boolQuery = QueryBuilders.boolQuery().must(QueryBuilders.termQuery("app_type", appType));
        if (StringUtils.isNotBlank(industrySecondId)) {
            boolQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }
        //排除 null 和 <=0 的数据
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

        //保留4位小数
        if(Double.isInfinite(avgResult.getValue()) || Double.isNaN(avgResult.getValue())) {
        	return null;
        }else {
        	return DoubleToBigDecimalUtil.formatToBigDecimal(NumberUtil.round(avgResult.getValue(), 4).doubleValue(), 2);
        }
    }

    @Override
    public int calculateRank(String appType, String industrySecondId, String fieldKey, Double targetValue, String publishKey, String publishTime) throws IOException {

    	BoolQueryBuilder countQuery = QueryBuilders.boolQuery();
    	//相同类型
    	countQuery.must(QueryBuilders.termQuery("app_type", appType));
    	//相同行业
    	if (StringUtils.isNotBlank(industrySecondId)) {
    		countQuery.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }

    	//时间从小到大排序
    	BoolQueryBuilder eQuery = QueryBuilders.boolQuery();
    	eQuery.must(QueryBuilders.termQuery(fieldKey, targetValue));
    	if(StringUtils.isBlank(publishTime)) {
    		eQuery.must(QueryBuilders.existsQuery(publishKey));
    	}else {
    		eQuery.must(QueryBuilders.rangeQuery(publishKey).lt(publishTime));
    	}

    	countQuery.must(QueryBuilders.existsQuery(fieldKey));
    	//数字资产更新间隔、数字资产依赖数从小到大排序
        if ("number_assets_update_interval".equals(fieldKey) || "number_assets_implant_sdk_api".equals(fieldKey)) {
            BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
        	shouldQuery.should(QueryBuilders.rangeQuery(fieldKey).lt(targetValue));
        	shouldQuery.should(eQuery);
        	countQuery.must(shouldQuery);
        	//过滤大于0的数据
        	countQuery.must(QueryBuilders.rangeQuery(fieldKey).gt(0));
        } else {
            //数字资产寿命、数字资产半年更新频率 从大到小排序
            BoolQueryBuilder shouldQuery = QueryBuilders.boolQuery();
        	shouldQuery.should(QueryBuilders.rangeQuery(fieldKey).gt(targetValue));
        	shouldQuery.should(eQuery);
        	countQuery.must(shouldQuery);
        }

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(countQuery).build();

    	long count = elasticsearchRestTemplate.count(searchQuery, EsAppLifeIndex.class);
    	//计算排名：总数 + 1
        return (int) (count) + 1;
    }

    @Override
    public int calculateTotal(String appType, String industrySecondId, String fieldKey) throws IOException {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(appType)));
        if (industrySecondId != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        }
        //排除 null 和 <=0 的数据
        boolQueryBuilder.must(QueryBuilders.existsQuery(fieldKey));

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder).build();

    	long count = elasticsearchRestTemplate.count(searchQuery, EsAppLifeIndex.class);
    	return (int)count;
    }

    @Override
    public PageList getAppLifeIndexList(ChannelCoverRateDto channelCoverRateDto) throws ServiceException {
        //根据条件查询 app数据
        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(channelCoverRateDto.getPage()-1);
        pageArgument.setRows(channelCoverRateDto.getRows());
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", channelCoverRateDto.getCompanyId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", channelCoverRateDto.getCompanyId()), ScoreMode.None));
        boolQueryBuilder.must(QueryBuilders.termQuery("is_off_shelf", 2));
        //boolQueryBuilder.must(QueryBuilders.existsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID));
        boolQueryBuilder.must(QueryBuilders.termQuery("app_type", channelCoverRateDto.getAppType()));
        boolQueryBuilder.must(should);
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + channelCoverRateDto.getCompanyId());
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }
        NativeSearchQueryBuilder searchQueryBuilder = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(
                        new String[]{"id", "app_type", "economy_industry_info", "channel_cover_ratio", "name", "suspected_to_be"},
                        null));
        //新增排序功能
        List<OrderItem> sortList = channelCoverRateDto.getOrderItemList();
        searchQueryBuilder.withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC));
        if (!CollectionUtils.isEmpty(sortList)) {
            for (OrderItem sort : sortList) {
                String frontField = sort.getColumn();
                if (StringUtils.isNotBlank(frontField) && "channelCoverRate".equals(frontField)) {
                    SortOrder order = "desc".equalsIgnoreCase(sort.getType()) ? SortOrder.DESC : SortOrder.ASC;
                    searchQueryBuilder.withSorts(SortBuilders.fieldSort("channel_cover_ratio").order(order));
                }
            }
        } else {
            searchQueryBuilder.withSorts(
                    SortBuilders.fieldSort("download_count").order(SortOrder.DESC)
            );
        }
        NativeSearchQuery searchQuery = searchQueryBuilder.build();
        return super.pageQuery(searchQuery, pageArgument, EsAppLifeIndex.class);
        //total = pageList.getTotal();
        //return pageList.getList();
    }

    @Override
    public EsAppLifeIndex findById(String id) {
        return elasticsearchRestTemplate.get(id,EsAppLifeIndex.class);
    }

    @Override
    public PageList<EsAppLifeIndex> getSelfAppSortPageList(CompanyDetailDto companyDetailDto) throws ServiceException {
        //获取待清晰app集合数据
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery()
                .must(QueryBuilders.termQuery("app_type", String.valueOf(companyDetailDto.getAppTypeEnum().getValue())));
        if (companyDetailDto.getIndustrySecondId() != null) {
            boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, companyDetailDto.getIndustrySecondId()));
        }
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id", QueryBuilders.termQuery("develop_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id", QueryBuilders.termQuery("bussiness_subject_id.id.keyword", companyDetailDto.getCompanyInfoId()), ScoreMode.None));
        boolQueryBuilder.must(should);
        // TODO 同一个企业下相同相同应用名称合并，这里只查询指定的企业id
        Set<String> members = redisTemplate.opsForSet().members(RedisStrConstant.SAME_NAME_AGGS + companyDetailDto.getCompanyInfoId());
        if(CollectionUtils.isEmpty(members)) {
        	//如何没有符合条件的Id，这里一条也不让查询出来
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", "."));
        }else {
        	boolQueryBuilder.must(QueryBuilders.termsQuery("id.keyword", members));
        }
        NativeSearchQueryBuilder searchQueryBuilder = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder);
        //新增排序功能
        List<OrderItem> sortList = companyDetailDto.getOrderItemList();
        searchQueryBuilder.withSorts(SortBuilders.fieldSort("suspected_to_be").order(SortOrder.ASC));
        if (!CollectionUtils.isEmpty(sortList)) {
            for (OrderItem sort : sortList) {
                String frontField = sort.getColumn();
                if (StringUtils.isNotBlank(frontField) && "numberAssetsImplantSdkApi".equals(frontField)) {
                    SortOrder order = "desc".equalsIgnoreCase(sort.getType()) ? SortOrder.DESC : SortOrder.ASC;
                    searchQueryBuilder.withSorts(SortBuilders.fieldSort("number_assets_implant_sdk_api").order(order));
                }
                if (StringUtils.isNotBlank(frontField) && "numberAssetsUpdateInterval".equals(frontField)) {
                    SortOrder order = "desc".equalsIgnoreCase(sort.getType()) ? SortOrder.DESC : SortOrder.ASC;
                    searchQueryBuilder.withSorts(SortBuilders.fieldSort("number_assets_update_interval").order(order));
                }
            }
        } else {
            searchQueryBuilder.withSorts(
                    SortBuilders.fieldSort("download_count").order(SortOrder.DESC)
            );
        }
        NativeSearchQuery searchQuery = searchQueryBuilder.build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyDetailDto.getPage().intValue() - 1);
        pageArgument.setRows(companyDetailDto.getRows().intValue());
        return super.pageQuery(searchQuery, pageArgument, EsAppLifeIndex.class);
    }

    public static String formatNumber(double input) {
        // 判断是否大于100
        if (input > 100) {
            // 四舍五入取整（兼容科学计数法）
            return String.format("%.0f", input);
        } else {
            // 使用BigDecimal精确处理小数位
            BigDecimal bd = new BigDecimal(Double.toString(input));
            bd = bd.setScale(2, RoundingMode.HALF_UP);
            // 去除末尾无效零（如99.00→99）
            DecimalFormat df = new DecimalFormat("#.##");
            return df.format(bd.doubleValue());
        }
    }
}
