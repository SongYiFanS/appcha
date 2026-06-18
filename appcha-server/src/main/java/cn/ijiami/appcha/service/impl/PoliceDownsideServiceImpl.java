package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.EsPoliceReportSpider;
import cn.ijiami.appcha.entity.EsRelationApp;
import cn.ijiami.appcha.service.IPoliceDownsideService;
import cn.ijiami.common.vo.DownsideRiskVo;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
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
 * 警情负面实现类
 * @author dzy
 */
@Service
public class PoliceDownsideServiceImpl extends EsBaseServiceImpl<EsPoliceReportSpider> implements IPoliceDownsideService {

    @Override
    public List<DownsideRiskVo> findPoliceDownside(List<String> appId) throws Exception {
        String[] fields = {"data_source","publish_time","relation_clue","content","relation_app"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.nestedQuery("relation_app",QueryBuilders.termsQuery("relation_app.app_id",appId), ScoreMode.None));

        SortBuilder builder = new FieldSortBuilder("spider_time");
        builder.order(SortOrder.DESC);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null)).withSort(builder).build();

        List<EsPoliceReportSpider> esPoliceReportSpiderList = super.queryForList(searchQuery,EsPoliceReportSpider.class);
        List<DownsideRiskVo> downsideRiskVoList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(esPoliceReportSpiderList)){
            esPoliceReportSpiderList.stream().forEach(esPoliceReportSpider -> {
                List<EsRelationApp> esRelationAppList = esPoliceReportSpider.getRelationApp();
                for(EsRelationApp esRelationApp : esRelationAppList){
                    if(appId.contains(esRelationApp.getAppId())){
                        DownsideRiskVo downsideRiskVo = new DownsideRiskVo();
                        downsideRiskVo.setAppId(esRelationApp.getAppId());
                        downsideRiskVo.setAppName(esPoliceReportSpider.getRelationClue());
                        downsideRiskVo.setContent(esPoliceReportSpider.getContent());
                        downsideRiskVo.setDataSource(esPoliceReportSpider.getDataSource());
                        downsideRiskVo.setPublishTime(dateFormatConvert(esPoliceReportSpider.getPublishTime()));
                        downsideRiskVoList.add(downsideRiskVo);
                    }
                }
            });
        }
        return downsideRiskVoList;
    }
}
