package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.EsEnterpriseIntelligenceSpider;
import cn.ijiami.appcha.entity.EsRelationApp;
import cn.ijiami.appcha.service.ICompanyDownsideService;
import cn.ijiami.appcha.util.AESUtils;
import cn.ijiami.common.vo.DownsideRiskVo;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.apache.lucene.search.join.ScoreMode;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.sort.FieldSortBuilder;
import org.elasticsearch.search.sort.SortBuilder;
import org.elasticsearch.search.sort.SortOrder;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

import static cn.ijiami.appcha.util.DateUtils.dateFormatConvert;

/**
 * 企业负面实现类
 * @author dzy
 */
@Service
public class CompanyDownsideServiceImpl extends EsBaseServiceImpl<EsEnterpriseIntelligenceSpider> implements ICompanyDownsideService {


    @Override
    public List<DownsideRiskVo> findCompanyDownside(List<String> appId) throws Exception {

        String[] fields = {"intelligence_content","relation_clue","data_source","publish_time","relation_app"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.nestedQuery("relation_app",QueryBuilders.termsQuery("relation_app.app_id",appId), ScoreMode.None));

        SortBuilder builder = new FieldSortBuilder("spider_time");
        builder.order(SortOrder.DESC);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null)).withSort(builder).build();

        List<EsEnterpriseIntelligenceSpider> esEnterpriseIntelligenceSpiderList = super.queryForList(searchQuery,EsEnterpriseIntelligenceSpider.class);
        List<DownsideRiskVo> downsideRiskVoList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(esEnterpriseIntelligenceSpiderList)){
            esEnterpriseIntelligenceSpiderList.stream().forEach(esEnterpriseIntelligenceSpider -> {
                List<EsRelationApp> esRelationAppList = esEnterpriseIntelligenceSpider.getRelationApp();
                for(EsRelationApp esRelationApp : esRelationAppList){
                    if(appId.contains(esRelationApp.getAppId())){
                        DownsideRiskVo downsideRiskVo = new DownsideRiskVo();
                        downsideRiskVo.setAppId(esRelationApp.getAppId());
                        downsideRiskVo.setAppName(esEnterpriseIntelligenceSpider.getRelationClue());
                        downsideRiskVo.setContent(AESUtils.decryptAES(esEnterpriseIntelligenceSpider.getIntelligenceTitle()));
                        downsideRiskVo.setDataSource(AESUtils.decryptAES(esEnterpriseIntelligenceSpider.getDataSource()));
                        downsideRiskVo.setPublishTime(dateFormatConvert(esEnterpriseIntelligenceSpider.getPublishTime()));
                        downsideRiskVoList.add(downsideRiskVo);
                    }
                }
            });
        }
        return downsideRiskVoList;
    }
}
