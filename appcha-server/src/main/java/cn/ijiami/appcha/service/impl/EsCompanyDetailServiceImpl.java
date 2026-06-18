package cn.ijiami.appcha.service.impl;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.bucket.nested.NestedAggregationBuilder;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import cn.hutool.core.util.NumberUtil;
import cn.ijiami.appcha.constant.EsAppInfoConstant;
import cn.ijiami.appcha.constant.EsFieldConstant;
import cn.ijiami.appcha.entity.EconomyIndustryEntity;
import cn.ijiami.appcha.entity.EsAppInfo;
import cn.ijiami.appcha.entity.IndustryEntity;
import cn.ijiami.appcha.mapper.PackageIosMapper;
import cn.ijiami.appcha.service.IEsCompanyDetailService;
import cn.ijiami.appcha.service.IPackageSearchService;
import cn.ijiami.common.dto.CompanyAppDto;
import cn.ijiami.common.vo.CompanyInnovateChartVO;
import cn.ijiami.common.vo.CompanyInnovateListVO;
import cn.zyn.framework.core.exception.ServiceException;
import cn.zyn.framework.es.dao.IElasticSearchDao;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import cn.zyn.framework.web.page.PageArgument;
import cn.zyn.framework.web.page.PageList;
import io.searchbox.core.SearchResult;
import io.searchbox.core.search.aggregation.MetricAggregation;
import io.searchbox.core.search.aggregation.ScriptedMetricAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation;
import io.searchbox.core.search.aggregation.TermsAggregation.Entry;
import lombok.extern.slf4j.Slf4j;

/**
 * @author zhangheng
 */
@Slf4j
@Service
public class EsCompanyDetailServiceImpl extends EsBaseServiceImpl<EsAppInfo> implements IEsCompanyDetailService {
	
	@Autowired
    private IPackageSearchService packageSearchService;
    @Autowired
    private PackageIosMapper packageIosMapper;
    @Autowired
    private IElasticSearchDao elasticSearchDao;
    
    private static final String AGGSNAME = "group2";
	private static final String AGGS = "aggregations";
	private String[] FIELDS = {"id","first_publish_time","economy_industry_info","name"};
    
    @Override
	public List<CompanyInnovateChartVO> companyInnovateIndustryChart(CompanyAppDto companyAppDto) {
    	List<CompanyInnovateChartVO> result = new ArrayList<>();
    	
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
		
		this.assembleQueryParam(boolQueryBuilder, companyAppDto);

//		NestedAggregationBuilder nestAggs = AggregationBuilders.nested(AGGSNAME, "industry_list");
		TermsAggregationBuilder fieldAggs = AggregationBuilders.terms(AGGSNAME).field("economy_industry_info.name_path.keyword").size(100);
//        nestAggs.subAggregation(fieldAggs);

        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        searchSourceBuilder.query(boolQueryBuilder).aggregation(fieldAggs).size(0);
        SearchResult searchResult = elasticSearchDao.search(EsAppInfoConstant.INDEX_NAME, EsAppInfoConstant.TYPE, searchSourceBuilder.toString());
        
        MetricAggregation aggregations = searchResult.getAggregations();
        
//        ScriptedMetricAggregation scriptedMetricAggregation = aggregations.getScriptedMetricAggregation(AGGSNAME);
        TermsAggregation termsAggregation2 = aggregations.getTermsAggregation(AGGSNAME);
        List<Entry> buckets = termsAggregation2.getBuckets();
        Long sum = buckets.stream().map(Entry::getCount).mapToLong(num -> num).sum();
        for(Entry entry : buckets) {
        	BigDecimal mul = NumberUtil.mul(NumberUtil.div(entry.getCount(), sum, 2), 100);
        	CompanyInnovateChartVO vo = new CompanyInnovateChartVO(entry.getCount(), entry.getKey(), mul.doubleValue());
        	result.add(vo);
        }
        
		return result;
	}
    
    
	@Override
	public PageList<CompanyInnovateListVO> companyInnovateIndustryPagelist(CompanyAppDto companyAppDto) throws ServiceException {
		/*
		BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
		
		this.assembleQueryParam(boolQueryBuilder, companyAppDto);
		
		boolQueryBuilder.must(QueryBuilders.existsQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID));
		
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder).withSourceFilter(new FetchSourceFilter(FIELDS, null)).build();

        PageArgument pageArgument = new PageArgument();
        pageArgument.setPage(companyAppDto.getPage()-1);
        pageArgument.setRows(companyAppDto.getRows());

        PageList pageList = super.pageQuery(searchQuery, pageArgument, EsAppInfo.class);
        
        List<EsAppInfo> esAppInfoList = pageList.getList();
        List<CompanyInnovateListVO> vos = new ArrayList<>();
        pageList.setList(vos);
        pageList.setPageNum(pageList.getPageNum() + 1);
        if(CollectionUtils.isEmpty(esAppInfoList)){
        	return pageList;
        }
        for(EsAppInfo esAppInfo :  esAppInfoList) {
        	CompanyInnovateListVO vo = new CompanyInnovateListVO();
        	vo.setDateTime(dateFormatConvert(esAppInfo.getFirstPublishTime()));
        	vo.setAppName(esAppInfo.getName());
        	
        	EconomyIndustryEntity economyIndustryEntity = esAppInfo.getEconomyIndustryInfo();
        	Long selectCountNo = selectIndustryRank(null, esAppInfo.getFirstPublishTime(), economyIndustryEntity);
        	String format = String.format("所属【%s】行业，企业进入该领域排名第%s位。", economyIndustryEntity.getIndustrySecondName(), selectCountNo+1);
        	vo.setIndustryAnalysisResult(format);
            vos.add(vo);
        }

        return pageList;*/
		return null;
    }


	private void assembleQueryParam(BoolQueryBuilder boolQueryBuilder, CompanyAppDto dto) {
		if(StringUtils.isNotBlank(dto.getId())) {
			BoolQueryBuilder should = QueryBuilders.boolQuery();
	        should.should(QueryBuilders.nestedQuery("develop_subject_id",QueryBuilders.termQuery("develop_subject_id.id.keyword",dto.getId()),ScoreMode.None));
	        should.should(QueryBuilders.nestedQuery("bussiness_subject_id",QueryBuilders.termQuery("bussiness_subject_id.id.keyword",dto.getId()),ScoreMode.None));
	        boolQueryBuilder.must(should);
		}
		
	}


	@Override
	public List<CompanyInnovateChartVO> companyInnovateFunctionChart(CompanyAppDto companyAppDto) {
		// TODO Auto-generated method stub
		return null;
	}
}
