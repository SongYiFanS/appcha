package cn.ijiami.job.service.offline;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.ijiami.common.enums.company.detail.CompanyIndexTypeEnum;
import cn.ijiami.job.entity.doris.AppChannelOnlyComment;
import cn.ijiami.job.entity.statistics.*;
import cn.ijiami.job.mapper.AppChannelOnlyCommentMapper;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RequestOptions;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilders;
import org.elasticsearch.search.sort.SortOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.ijiami.job.constant.StrConstant;
import cn.ijiami.job.dto.SafeRiskDto;
import cn.ijiami.job.dto.TypeGroup;
import cn.ijiami.job.entity.doris.AppChannelCommentMonthSummary;
import cn.ijiami.job.entity.doris.AppChannelCommentSummary;
import cn.ijiami.job.entity.armp.bulletin.BulletinApp;
import cn.ijiami.job.entity.es.CategoryEntity;
import cn.ijiami.job.entity.es.ChannelEntity;
import cn.ijiami.job.entity.es.EconomyIndustryEntity;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.es.EsAppPackageInfo;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.enums.LawDetect164Enum;
import cn.ijiami.job.enums.PrivacyRiskTypeEnum;
import cn.ijiami.job.enums.YesOrNoEnum;
import cn.ijiami.job.mapper.AppChannelCommentMonthSummaryMapper;
import cn.ijiami.job.mapper.AppChannelCommentSummaryMapper;
import cn.ijiami.job.mapper.armp.bulletin.BulletinAppMapper;
import cn.ijiami.job.util.BeanGroup;
import cn.ijiami.job.util.DateTimeUtils;
import cn.ijiami.job.util.VersionCompare;
import cn.ijiami.job.writer.EsWriter;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;

@Service
public class DrciService extends EsBaseServiceImpl<EsAppInfo> {
    private static final Logger logger = LoggerFactory.getLogger(DrciService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;
    @Autowired
    private EsWriter esWriter;
    @Autowired
    private BulletinAppMapper bulletinAppMapper;
    @Autowired
    private AppChannelCommentSummaryMapper appChannelCommentSummaryMapper;
    @Autowired
    private AppChannelCommentMonthSummaryMapper appChannelCommentMonthSummaryMapper;
    @Autowired
    private RestHighLevelClient restHighLevelClient;
	@Autowired
	private CommonQueryService commonQueryService;
	@Autowired
	private AppChannelOnlyCommentMapper appChannelOnlyCommentMapper;


	/**
	 * 对企业下的app和company的DRCI字段刷新
	 *
	 * @param companyId
	 * @throws ServiceException
	 */
	public void calculateAppAndCompany(String companyId) throws ServiceException {
		//查询企业详情
		EsCompanyInfo esCompanyInfo = selectEsCompanyDetail(companyId);
		if(null == esCompanyInfo) {
			logger.info("企业id不存在，companyId:{}", companyId);
			return;
		}
		if(null == esCompanyInfo.getEconomyIndustryInfo()) {
			logger.info("企业新行业不存在，companyId:{}", companyId);
			return;
		}

		// 查询企业下的所有app
		List<EsAppInfo> esAppInfoList = selectEsCompanyApp(companyId);
		// 计算app的DRCI字段
        List<EsAppLifeIndex> esAppLifeIndexList = new ArrayList<>();
        for(EsAppInfo esAppInfo : esAppInfoList) {
			try {
				EsAppLifeIndex esAppLifeIndex = calculateApp(esAppInfo);
				esAppLifeIndexList.add(esAppLifeIndex);
			} catch (Exception e) {
				logger.info("", e);
			}
        }
//        //app数据入库
//  		try {
//  			esWriter.write(esAppLifeIndexList, EsInfoConstant.FILED_APP_LIFE_INDEX);
//  		} catch (Exception e) {
//  			e.printStackTrace();
//  		}

		// 计算企业的DRCI字段
        EsCompanyLifeIndex calculateCompany = calculateCompany(esCompanyInfo, esAppLifeIndexList, esAppInfoList);
//        //数据入库
//		try {
//			esWriter.write(Arrays.asList(calculateCompany), EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
	}

	private List<EsAppInfo> selectEsCompanyApp(String companyId) throws ServiceException {
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        BoolQueryBuilder should = QueryBuilders.boolQuery();
        should.should(QueryBuilders.nestedQuery("develop_subject_id",QueryBuilders.termQuery("develop_subject_id.id.keyword",companyId), ScoreMode.None));
        should.should(QueryBuilders.nestedQuery("bussiness_subject_id",QueryBuilders.termQuery("bussiness_subject_id.id.keyword",companyId),ScoreMode.None));
        boolQueryBuilder.must(should);
        boolQueryBuilder.must(QueryBuilders.termsQuery("app_type",Arrays.asList("1", "2")));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

        List<EsAppInfo> esAppInfoList = super.queryForList(searchQuery,EsAppInfo.class);
		return esAppInfoList;
	}

	private EsCompanyInfo selectEsCompanyDetail(String companyId) {
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery("id.keyword", companyId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).build();

		SearchHits<EsCompanyInfo> search = elasticsearchRestTemplate.search(searchQuery, EsCompanyInfo.class);
		List<SearchHit<EsCompanyInfo>> searchHits = search.getSearchHits();
		if(CollectionUtils.isEmpty(searchHits)) {
			return null;
		}
		return searchHits.get(0).getContent();
	}

	private EsCompanyLifeIndex calculateCompany(EsCompanyInfo esCompanyInfo, List<EsAppLifeIndex> esAppLifeIndexList, List<EsAppInfo> esAppInfoList) {
		//企业基本信息
		EsCompanyLifeIndex esCompanyLifeIndex = new EsCompanyLifeIndex();
        esCompanyLifeIndex.setId(esCompanyInfo.getId());
        esCompanyLifeIndex.setName(esCompanyInfo.getName());
        esCompanyLifeIndex.setRegisterTime(esCompanyInfo.getRegistrationDate());
        esCompanyLifeIndex.setModifyTime(DateTimeUtils.transformTime(DateTimeUtils.format(new Date(), StrConstant.DATETIME_FORMAT)));
        esCompanyLifeIndex.setEconomyIndustryInfo(esCompanyInfo.getEconomyIndustryInfo());
        // 不存在app，将指数字段置为0
		if(CollectionUtils.isEmpty(esAppLifeIndexList)) {
			logger.info("企业下不存在app，companyId:{}", esCompanyInfo.getId());
//			//企业指数-安全风险个数
//	        esCompanyLifeIndex.setSafeRiskCount(0);
//	        //合规风险评分
//	        esCompanyLifeIndex.setPrivacyRiskScore(80);
			//负面评价数
			esCompanyLifeIndex.setNegativeEvaluationCount(0L);
			//评价总数
			esCompanyLifeIndex.setEvaluationCount(0L);
//	        //企业指数-负面评价数占比
//	        esCompanyLifeIndex.setNegativeEvaluationRatio(0.0);
			//企业指数-数字可信度得分
			esCompanyLifeIndex.setCredibilityScore(0);
			//数字资产企业排行
			esCompanyLifeIndex.setNumberAssetsCompanyIndustryRankingList(Collections.emptyList());
		}else {
			this.calculateCompanyDrci(esCompanyLifeIndex, esAppLifeIndexList, esAppInfoList);
		}
		return esCompanyLifeIndex;
	}


	private EsAppLifeIndex calculateApp(EsAppInfo esAppInfo) throws Exception {
		//基本信息
		EsAppLifeIndex esAppLifeIndex = new EsAppLifeIndex();
		esAppLifeIndex.setId(esAppInfo.getId());
        esAppLifeIndex.setIsOffShelf(esAppInfo.getIsOffShelf() == null ? 2 : esAppInfo.getIsOffShelf());
        esAppLifeIndex.setBussinessSubjectId(esAppInfo.getBussinessSubjectId());
        esAppLifeIndex.setDevelopSubjectId(esAppInfo.getDevelopSubjectId());
        esAppLifeIndex.setName(esAppInfo.getName());
        esAppLifeIndex.setAppType(esAppInfo.getAppType());
        List<CategoryEntity> categoryList = esAppInfo.getCategoryList();
        if(!CollectionUtils.isEmpty(categoryList)) {
			EconomyIndustryEntity economyIndustryEntity = new EconomyIndustryEntity();
			economyIndustryEntity.setId(categoryList.get(0).getId());
			economyIndustryEntity.setIndustrySecondId(categoryList.get(0).getId());
			economyIndustryEntity.setIndustrySecondName(categoryList.get(0).getName());
			esAppLifeIndex.setEconomyIndustryInfo(economyIndustryEntity);
        }
        this.calculateAppDrci(esAppLifeIndex);
		return esAppLifeIndex;
	}

	/**
     * 计算app的安全风险指数（Drci模块）
     * 
     * @param esAppLifeIndex
     * @return
     */
    public EsAppLifeIndex calculateAppDrci(EsAppLifeIndex esAppLifeIndex) {
        // 计算app安全风险数据详情
		SafeRiskDto produceSafeRiskDto = produceSafeRiskDto(esAppLifeIndex.getId());
		esAppLifeIndex.setSafeRisk(produceSafeRiskDto.getSafeRisk());

		// app是否被通报
		Long selectCount = bulletinAppMapper.selectCount(new QueryWrapper<BulletinApp>().eq("armp_app_id", esAppLifeIndex.getId()));
		if(selectCount > 0) {
			esAppLifeIndex.setIsBulletin(YesOrNoEnum.YES.getValue());
		}else {
			esAppLifeIndex.setIsBulletin(YesOrNoEnum.NO.getValue());
		}
		// 从最新版本倒序，查询最新版本存在安全检测结果、隐私检测的apk
		EsAppPackageInfo latestVersionSafeDetectPackageInfo = produceSafeRiskDto.getLatestVersionSafeDetectPackageInfo();
		if(null != latestVersionSafeDetectPackageInfo) {
			esAppLifeIndex.setSafeDetectPackageMd5(latestVersionSafeDetectPackageInfo.getPackageMd5());
			// app是否恶意
			if(null != latestVersionSafeDetectPackageInfo.getIsEvil() && YesOrNoEnum.YES.getValue().equals(latestVersionSafeDetectPackageInfo.getIsEvil())) {
				esAppLifeIndex.setIsEvil(YesOrNoEnum.YES.getValue());
			}else {
				esAppLifeIndex.setIsEvil(YesOrNoEnum.NO.getValue());
			}
		}
		EsAppPackageInfo latestVersionPrivacyDetectPackageInfo = selectPrivacyDetectionPackageInfoAuthChannelPriority(esAppLifeIndex.getId(), null);
		//app合规检测结果：合规评分
		if(null != latestVersionPrivacyDetectPackageInfo) {
			esAppLifeIndex.setPrivacyDetectPackageMd5(latestVersionPrivacyDetectPackageInfo.getPackageMd5());
			// app是否境外传输
			if(NumberUtil.equals(latestVersionPrivacyDetectPackageInfo.getIsOutsideTransmission(), YesOrNoEnum.YES.getValue())) {
				esAppLifeIndex.setIsOutsideTransmission(YesOrNoEnum.YES.getValue());
			}else {
				esAppLifeIndex.setIsOutsideTransmission(YesOrNoEnum.NO.getValue());
			}
			// app是否违规收集个人信息
			if(CollUtil.contains(latestVersionPrivacyDetectPackageInfo.getPrivacyRisk164Type(), LawDetect164Enum.ILLEGAL_COLLECTION_PERSONAL_INFO.getType())) {
				esAppLifeIndex.setIsIllegalCollection(YesOrNoEnum.YES.getValue());
			}else {
				esAppLifeIndex.setIsIllegalCollection(YesOrNoEnum.NO.getValue());
			}
			// app是否存在明文传输
			if(CollUtil.contains(latestVersionPrivacyDetectPackageInfo.getPrivacyRiskType(), PrivacyRiskTypeEnum.STEAL.getValue())) {
				esAppLifeIndex.setIsPlaintextTransmission(YesOrNoEnum.YES.getValue());
			}else {
				esAppLifeIndex.setIsPlaintextTransmission(YesOrNoEnum.NO.getValue());
			}
			//将境外传输、明文传输合并为“数据安全合规风险”   只要检测版本存在境外传输或者明文传输，则显示为“存在风险”，否则显示“安全”
			if(NumberUtil.equals(latestVersionPrivacyDetectPackageInfo.getIsOutsideTransmission(), YesOrNoEnum.YES.getValue()) || CollUtil.contains(latestVersionPrivacyDetectPackageInfo.getPrivacyRiskType(), PrivacyRiskTypeEnum.STEAL.getValue())) {
				esAppLifeIndex.setSecurityComplianceRisks(YesOrNoEnum.YES.getValue());
			}else {
				esAppLifeIndex.setSecurityComplianceRisks(YesOrNoEnum.NO.getValue());
			}
		}

		// 计算app合规风险评分，
		int privacyRiskScore = 0;
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsOutsideTransmission())) {
			privacyRiskScore+=20;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsIllegalCollection())) {
			privacyRiskScore+=15;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsPlaintextTransmission())) {
			privacyRiskScore+=15;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsBulletin())) {
			privacyRiskScore+=50;
		}
		//应用没有获取到合规检测结果，并且未被通报，不需要参与app合规平均化指数计算
		if(null == latestVersionPrivacyDetectPackageInfo && !YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsBulletin())) {
//			esAppLifeIndex.setPrivacyRiskScore(null);
		}else {
			esAppLifeIndex.setPrivacyRiskScore(100 - privacyRiskScore);
		}

		//app的6个月负面评论实体
		//esAppLifeIndex.setNegativeEvaluationRatio(produceNegativeEvaluationRatio(esAppLifeIndex.getId()));

		// app是否仿冒（本迭代不处理，固定值0）
		esAppLifeIndex.setIsCounterfeit(YesOrNoEnum.NO.getValue());

		// app是否盗版（本迭代不处理，固定值0）
		esAppLifeIndex.setIsPiracy(YesOrNoEnum.NO.getValue());

		// app是否签名被盗用（本迭代不处理，固定值0）
		esAppLifeIndex.setIsSignUsurp(YesOrNoEnum.NO.getValue());

		// 计算app可信度（评分）
		int credibilityScore = 0;
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsEvil())) {
			credibilityScore+=30;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsCounterfeit())) {
			credibilityScore+=10;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsPiracy())) {
			credibilityScore+=10;
		}
		if(YesOrNoEnum.YES.getValue().equals(esAppLifeIndex.getIsSignUsurp())) {
			credibilityScore+=10;
		}
		//应用没有获取到可信度检测结果，则不需要参与均值计算。
		if(null == latestVersionSafeDetectPackageInfo) {
//			esAppLifeIndex.setCredibilityScore(null);
		}else {
			esAppLifeIndex.setCredibilityScore(100 - credibilityScore);
		}
		return esAppLifeIndex;
	}
    
    
    /**
	 * 组装app的SafeRisk
	 *
	 * @param appId appId
	 * @return
	 */
	private SafeRiskDto produceSafeRiskDto(String appId) {
		SafeRiskDto result = new SafeRiskDto();

		SafeRisk safeRisk = new SafeRisk();
		//计算app下6个版本的安全风险数量
		//查询app下存在安全检测记录的版本号，版本号倒序返回
		List<String> versions = selectSafeDetectionVersions(appId);
		List<VersionSafeRisk> versionSafeRiskList = new ArrayList<>();
		int i = 6;
		for(String version : versions) {
			//优先取每个版本中权威渠道下载量最大的apk的检测信息
			EsAppPackageInfo esAppPackageInfo = selectSafeDetectionPackageInfoAuthChannelPriority(appId, version);
			//没查到，跳过当前版本
			if(null == esAppPackageInfo) {
				continue;
			}
			VersionSafeRisk versionSafeRisk = new VersionSafeRisk();
			versionSafeRisk.setVersionLogo(i);
			versionSafeRisk.setSafeRiskCount(null == esAppPackageInfo.getDetectionScore() ? 0 : esAppPackageInfo.getDetectionScore().intValue());
			versionSafeRiskList.add(versionSafeRisk);
			//用于企业安全风险指数
			if(null == safeRisk.getSafeRiskCount() && null != esAppPackageInfo.getDetectionScore()) {
				safeRisk.setSafeRiskCount(esAppPackageInfo.getDetectionScore().intValue());
			}
			if(i == 1) {
				break;
			}
			i--;
		}
		// 计算app的最新检测数据，用于可信度评分的计算
		EsAppPackageInfo latestVersionSafeDetectPackageInfo = selectSafeDetectionPackageInfoAuthChannelPriority(appId, null);

		// app最近6个版本的安全风险数量
		safeRisk.setVersionSafeRiskList(versionSafeRiskList);
		result.setLatestVersionSafeDetectPackageInfo(latestVersionSafeDetectPackageInfo);
		result.setSafeRisk(safeRisk);
		return result;
	}


//	/**
//	 * 查询最新版本的隐私检测数据
//	 * 
//	 * @param appId appId
//	 */
//	private EsAppPackageInfo selectLatestVersionPrivacyDetectPackageInfo(String appId) {
//		//查询app下存在隐私检测记录的版本号，版本号倒序返回
//		List<String> versions = selectPrivacyDetectionVersions(appId);
//		for(String version : versions) {
//			//优先取每个版本中权威渠道下载量最大的apk的检测信息
//			EsAppPackageInfo esAppPackageInfo = selectPrivacyDetectionPackageInfoAuthChannelPriority(appId, version);
//			//没查到，跳过当前版本
//			if(null != esAppPackageInfo) {
//				return esAppPackageInfo;
//			}
//		}
//		return null;
//	}


    /**
     * 优先取每个版本中权威渠道检测时间最近的apk的检测信息
     * 
     * @param version
     * @return
     */
    private EsAppPackageInfo selectSafeDetectionPackageInfoAuthChannelPriority(String appId, String version) {
		BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("app_id.keyword", appId));
        
        
        if(StringUtils.isNotBlank(version)) {
			packageBool.must(QueryBuilders.termQuery("app_version.keyword", version));
        }
        //查询存在安全检测记录的数据
        packageBool.must(QueryBuilders.existsQuery("detection_score"));
        
        //查询条件存在版本号时按照检测分许倒序，不存在时按照检测时间倒序
        FieldSortBuilder order = null;
        if(StringUtils.isBlank(version)) {
			order = SortBuilders.fieldSort("detect_time").order(SortOrder.DESC);
        }else {
			order = SortBuilders.fieldSort("detection_score").order(SortOrder.DESC);
        }

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "detection_score", "download_total","channel_list.channel_id","is_evil","high_risk_count","package_md5"}, null))
                //按照检测分数倒序
                .withSorts(order)
                .build();
        SearchHits<EsAppPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
        if (searchHits.hasSearchHits()) {
			return searchHits.getSearchHits().get(0).getContent();
        }
		return null;
	}
    
    
    /**
     * 优先取每个版本中权威渠道下载量最大的apk的检测信息
     * 
     * @param version
     * @return
     */
    private EsAppPackageInfo selectPrivacyDetectionPackageInfoAuthChannelPriority(String appId, String version) {
		BoolQueryBuilder packageBool = QueryBuilders.boolQuery();
        packageBool.must(QueryBuilders.termQuery("app_id.keyword", appId));
        if(StringUtils.isNotBlank(version)) {
			packageBool.must(QueryBuilders.termQuery("app_version.keyword", version));
        }
        //只查询存在隐私检测记录的数据
        BoolQueryBuilder existsQuery = QueryBuilders.boolQuery();
        existsQuery.should(QueryBuilders.existsQuery("privacy_risk_type"));
        existsQuery.should(QueryBuilders.existsQuery("privacy_risk_164_type"));
        existsQuery.should(QueryBuilders.existsQuery("privacy_risk_191_type"));
        existsQuery.should(QueryBuilders.existsQuery("privacy_detect_time"));
        packageBool.must(existsQuery);

        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(packageBool)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id", "download_total","channel_list.channel_id","is_outside_transmission"
						,"privacy_risk_164_type","privacy_risk_type","package_md5"}, null))
                //按照检测时间倒序
                .withSorts(SortBuilders.fieldSort("privacy_detect_time").order(SortOrder.DESC))
                .build();

        SearchHits<EsAppPackageInfo> searchHits = elasticsearchRestTemplate.search(searchQuery, EsAppPackageInfo.class);
        if (searchHits.hasSearchHits()) {
			//判断是否存在权威渠道
			for(SearchHit<EsAppPackageInfo> searchHit : searchHits.getSearchHits()) {
				List<ChannelEntity> channelList2 = searchHit.getContent().getChannelList();
				if(CollectionUtils.isEmpty(channelList2)) {
					continue;
				}
				boolean exists = channelList2.stream()
                    .anyMatch(temp -> StrConstant.AUTH_CHANNEL_ID_LIST.contains(temp.getChannelId()));
				if(exists) {
					return searchHit.getContent();
				}
			}
			return searchHits.getSearchHits().get(0).getContent();
        }
		return null;
	}


	/**
     * 查询app下存在安全检测记录的版本号，版本号倒序返回
     *
	 * @param appId
     * @return
     */
    private List<String> selectSafeDetectionVersions(String appId) {
        try {
			BoolQueryBuilder versionQuery = QueryBuilders.boolQuery();
            versionQuery.must(QueryBuilders.termQuery("app_id.keyword", appId));
            //只查询存在安全检测记录的数据
            versionQuery.must(QueryBuilders.existsQuery("detection_score"));
            TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_version.keyword").size(2000);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(versionQuery).aggregation(aggregationBuilder).size(0);
            SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();
            Terms groupTerms = aggregations.get(StrConstant.AGGSNAME);
            List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
            if(versionList.size() > 0){
                List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
                versions.sort((x1,x2) -> {
                    String version1 = x1 != null ? x1.replace("V", "").replaceAll("\\u00A0", "") : "";
                    String version2 = x2 != null ? x2.replace("V", "").replaceAll("\\u00A0", "") : "";
                    return VersionCompare.compare(version2, version1);
                });
                return versions;
            }
		} catch (Exception e) {

		}
        return Collections.emptyList();
	}
    
    
    /**
     * 查询app下存在隐私检测记录的版本号，版本号倒序返回
     * 
     * @param appId
     * @return
     */
    private List<String> selectPrivacyDetectionVersions(String appId) {
        try {
			BoolQueryBuilder versionQuery = QueryBuilders.boolQuery();
            versionQuery.must(QueryBuilders.termQuery("app_id.keyword", appId));
            
            //只查询存在隐私检测记录的数据
            BoolQueryBuilder existsQuery = QueryBuilders.boolQuery();
            existsQuery.should(QueryBuilders.existsQuery("privacy_risk_type"));
            existsQuery.should(QueryBuilders.existsQuery("privacy_risk_164_type"));
            existsQuery.should(QueryBuilders.existsQuery("privacy_risk_191_type"));
            existsQuery.should(QueryBuilders.existsQuery("privacy_detect_time"));
            versionQuery.must(existsQuery);
            
            TermsAggregationBuilder aggregationBuilder = AggregationBuilders.terms(StrConstant.AGGSNAME).field("app_version.keyword").size(2000);
            SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder().query(versionQuery).aggregation(aggregationBuilder).size(0);
            SearchRequest searchRequest = new SearchRequest("zy_masp_package_index").source(searchSourceBuilder);
            SearchResponse search = restHighLevelClient.search(searchRequest, RequestOptions.DEFAULT);
            Aggregations aggregations = search.getAggregations();
            Terms groupTerms = aggregations.get(StrConstant.AGGSNAME);
            List<? extends Terms.Bucket> versionList = groupTerms.getBuckets();
            if(versionList.size() > 0){
                List<String> versions = versionList.stream().map(bucket -> bucket.getKeyAsString()).collect(Collectors.toList());
                versions.sort((x1,x2) -> {
                    String version1 = x1 != null ? x1.replace("V", "").replaceAll("\\u00A0", "") : "";
                    String version2 = x2 != null ? x2.replace("V", "").replaceAll("\\u00A0", "") : "";
                    return VersionCompare.compare(version2, version1);
                });
                return versions;
            }
		} catch (Exception e) {

		}
        return Collections.emptyList();
	}


	/**
     * 计算企业的安全风险指数（DRCI字段）
     * 
     * @param esCompanyLifeIndex
     * @param esAppLifeIndexList
	 * @param esAppInfoList
     */
    public void calculateCompanyDrci(EsCompanyLifeIndex esCompanyLifeIndex, List<EsAppLifeIndex> esAppLifeIndexList, List<EsAppInfo> esAppInfoList) {
        // 不存在app，将指数字段置为0
		if(CollectionUtils.isEmpty(esAppLifeIndexList)) {
			logger.info("企业下不存在app，companyId:{}", esCompanyLifeIndex.getId());
//			//企业指数-安全风险个数
//	        esCompanyLifeIndex.setSafeRiskCount(0);
//	        //合规风险评分
//	        esCompanyLifeIndex.setPrivacyRiskScore(80);
//	        //负面评价数
//	        esCompanyLifeIndex.setNegativeEvaluationCount(0L);
//	        //评价总数
//	        esCompanyLifeIndex.setEvaluationCount(0L);
//	        //企业指数-负面评价数占比
//	        esCompanyLifeIndex.setNegativeEvaluationRatio(0.0);
//	        //企业指数-数字可信度得分
//	        esCompanyLifeIndex.setCredibilityScore(0);
//	        //数字资产企业排行
//	        esCompanyLifeIndex.setNumberAssetsCompanyIndustryRankingList(Collections.emptyList());
			return;
		}else {
			//计算企业安全风险指数
			//●如果Android安全风险值、iOS安全风险值为空，则安全风险-企业数值为空
			Map<String, EsAppLifeIndex> appSafeRiskMap = esAppLifeIndexList.stream()
					.filter(temp -> null != temp.getSafeRisk().getSafeRiskCount())
					.collect(Collectors.groupingBy(EsAppLifeIndex::getId,
							Collectors.collectingAndThen(Collectors.toList(), values -> values.get(0))));
			if(!appSafeRiskMap.isEmpty()) {
				Map<String, TypeGroup> groupBeans = BeanGroup.groupBeans(esAppInfoList);

				List<EsAppLifeIndex> tempList = new ArrayList<>();
				//安卓的
				TypeGroup typeGroup = groupBeans.get("1");
				typeGroup.getRecentYearIds().forEach(temp -> {
					EsAppLifeIndex esAppLifeIndex = appSafeRiskMap.get(temp);
					if(null != esAppLifeIndex) {
						tempList.add(esAppLifeIndex);
					}
				});
				if(CollectionUtils.isEmpty(tempList)) {
					typeGroup.getOtherIds().forEach(temp -> {
						EsAppLifeIndex esAppLifeIndex = appSafeRiskMap.get(temp);
						if(null != esAppLifeIndex) {
							tempList.add(esAppLifeIndex);
						}
					});
				}
				//ios
				if(CollectionUtils.isEmpty(tempList)) {
					typeGroup = groupBeans.get("2");
					typeGroup.getRecentYearIds().forEach(temp -> {
						EsAppLifeIndex esAppLifeIndex = appSafeRiskMap.get(temp);
						if(null != esAppLifeIndex) {
							tempList.add(esAppLifeIndex);
						}
					});
					if(CollectionUtils.isEmpty(tempList)) {
						typeGroup.getOtherIds().forEach(temp -> {
							EsAppLifeIndex esAppLifeIndex = appSafeRiskMap.get(temp);
							if(null != esAppLifeIndex) {
								tempList.add(esAppLifeIndex);
							}
						});
					}
				}
				//取分组后tempList中安全分值最大的那个app
				if(!CollectionUtils.isEmpty(tempList)) {
					EsAppLifeIndex esAppLifeIndex = tempList.stream().max(Comparator.comparing(temp -> temp.getSafeRisk().getSafeRiskCount())).get();
					esCompanyLifeIndex.setSafeRiskCount(esAppLifeIndex.getSafeRisk().getSafeRiskCount());
					//存入此指数计算时用到的代表性应用
					List<CompanyIndexRepresentativeApp> companyIndexRepresentativeAppList =
							commonQueryService.setCompanyIndexRepresentativeApp(esCompanyLifeIndex,esAppLifeIndex.getId(),esAppLifeIndex.getAppType(), CompanyIndexTypeEnum.SAFE_RISK_COUNT.getValue());
					esCompanyLifeIndex.setCompanyIndexRepresentativeApp(companyIndexRepresentativeAppList);
				}
			}
			// 根据app评分计算企业合规风险指数
			Map<String, List<EsAppLifeIndex>> collect = esAppLifeIndexList.stream()
					.filter(temp -> null != temp.getPrivacyRiskScore())
					.collect(Collectors.groupingBy(EsAppLifeIndex::getAppType));
			//Android合规评分、iOS合规评分为空，则合规评-企业数值为空
			if(!collect.isEmpty()) {
				List<Double> tempAvg = new ArrayList<>();
				for(String appType : collect.keySet()) {
					List<EsAppLifeIndex> list = collect.get(appType);
					//每个appType的平均值
					double avgByAppType = list.stream()
							.mapToDouble(temp -> temp.getPrivacyRiskScore())
							.average().getAsDouble();
					tempAvg.add(avgByAppType);
				}
				//所有appType的平均值
				double asDouble = tempAvg.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
				esCompanyLifeIndex.setPrivacyRiskScore((int) asDouble);
			}
			// 计算企业可信度（评分）企业数值=AVG（DISTINCT 在架Android可信度评分）
			Map<String, List<EsAppLifeIndex>> collect3 = esAppLifeIndexList.stream()
					.filter(temp -> null != temp.getCredibilityScore())
					.collect(Collectors.groupingBy(EsAppLifeIndex::getAppType));
			//●如果可信度评分为空，则可信度评分-企业数值为空
			if(!collect3.isEmpty()) {
				List<Double> tempAvg = new ArrayList<>();
				for(String appType : collect3.keySet()) {
					List<EsAppLifeIndex> list = collect3.get(appType);
					//每个appType的平均值
					double avgByAppType = list.stream()
							.mapToDouble(temp -> temp.getCredibilityScore())
							.average().getAsDouble();
					tempAvg.add(avgByAppType);
				}
				//所有appType的平均值
				double asDouble = tempAvg.stream().mapToDouble(Double::doubleValue).average().getAsDouble();
				esCompanyLifeIndex.setCredibilityScore((int) asDouble);
			}

            /*//过滤出行业不为空的
			List<EsAppLifeIndex> filteredList = esAppLifeIndexList.stream()
					.filter(e -> e.getEconomyIndustryInfo() != null)
					.collect(Collectors.toList());
			if (filteredList.size() == 0){
				return;
			}
			// 数字资产企业排行,将app按照app_type+行业进行分组，并统计每组的四个指数
			List<NumberAssetsCompanyIndustryRanking> numberAssetsCompanyIndustryRankingList = new ArrayList<>();
			Map<String, List<EsAppLifeIndex>> groupingByMap = filteredList.stream().collect(Collectors.groupingBy(temp -> temp.getAppType() + temp.getEconomyIndustryInfo().getIndustrySecondId()));
			for (List<EsAppLifeIndex> tempList : groupingByMap.values()) {
				NumberAssetsCompanyIndustryRanking numberAssetsCompanyIndustryRanking = new NumberAssetsCompanyIndustryRanking();
				numberAssetsCompanyIndustryRanking.setAppType(tempList.get(0).getAppType());
				numberAssetsCompanyIndustryRanking.setIndustryId(tempList.get(0).getEconomyIndustryInfo().getIndustrySecondId());
				numberAssetsCompanyIndustryRanking.setIndustryName(tempList.get(0).getEconomyIndustryInfo().getIndustrySecondName());
				//企业半年更新频率
				numberAssetsCompanyIndustryRanking.setNumberAssetsHalfYearUpdateFrequency(tempList.stream()
						.map(EsAppLifeIndex::getNumberAssetsUpdateFrequency)
						.filter(Objects::nonNull)
						.mapToDouble(NumberAssetsUpdateFrequency::getNumberAssetsHalfYearUpdateFrequency)
						.filter(Objects::nonNull)
						.average()
					    .orElse(0.0));
				//企业存活率
				numberAssetsCompanyIndustryRanking.setNumberAssetsSurvivalRate(tempList.stream()
						.filter(temp -> null != temp.getNumberAssetsSurvivalRate())
						.mapToDouble(EsAppLifeIndex::getNumberAssetsSurvivalRate)
						.average()
					    .orElse(0.0));
				//企业指数-安全风险个数
				numberAssetsCompanyIndustryRanking.setSafeRiskCount(tempList.stream()
						.filter(temp -> null != temp.getPrivacyRiskScore())
						.mapToInt(EsAppLifeIndex::getPrivacyRiskScore)
						.sum());
				//企业指数-负面评价数占比
				numberAssetsCompanyIndustryRanking.setNegativeEvaluationRatio(tempList.stream()
						.map(EsAppLifeIndex::getNegativeEvaluationRatio)
						.filter(temp -> null != temp.getNegativeEvaluationRatio())
						.mapToDouble(NegativeEvaluation::getNegativeEvaluationRatio)
						.average()
					    .orElse(0.0));
				numberAssetsCompanyIndustryRankingList.add(numberAssetsCompanyIndustryRanking);
			}
			esCompanyLifeIndex.setNumberAssetsCompanyIndustryRankingList(numberAssetsCompanyIndustryRankingList);*/
		}
	}
}
