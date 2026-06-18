package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.EsComplaintInfoSpider;
import cn.ijiami.appcha.entity.EsRelationApp;
import cn.ijiami.appcha.service.IComplaintDownsideService;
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
 * 投诉负面实现类
 */
@Service
public class ComplaintDownsideServiceImpl extends EsBaseServiceImpl<EsComplaintInfoSpider> implements IComplaintDownsideService {

    @Override
    public List<DownsideRiskVo> findComplaintDownside(List<String> appId) throws Exception {

        String[] fields = {"complaint_content","relation_clue","data_source","complaint_time","relation_app"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.nestedQuery("relation_app",QueryBuilders.termsQuery("relation_app.app_id",appId), ScoreMode.None));

        SortBuilder builder = new FieldSortBuilder("spider_time");
        builder.order(SortOrder.DESC);
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null)).withSort(builder).build();

        List<EsComplaintInfoSpider> esComplaintInfoSpiderList = super.queryForList(searchQuery,EsComplaintInfoSpider.class);
        List<DownsideRiskVo> downsideRiskVoList = new ArrayList<>();
        if(!CollectionUtils.isEmpty(esComplaintInfoSpiderList)){
            esComplaintInfoSpiderList.stream().forEach(esComplaintInfoSpider -> {
                List<EsRelationApp> esRelationAppList = esComplaintInfoSpider.getRelationApp();
                for(EsRelationApp esRelationApp : esRelationAppList){
                    if(appId.contains(esRelationApp.getAppId())){
                        DownsideRiskVo downsideRiskVo = new DownsideRiskVo();
                        downsideRiskVo.setAppId(esRelationApp.getAppId());
                        downsideRiskVo.setAppName(esComplaintInfoSpider.getRelationClue());
                        downsideRiskVo.setContent(esComplaintInfoSpider.getComplaintContent());
                        downsideRiskVo.setDataSource(esComplaintInfoSpider.getDataSource());
                        downsideRiskVo.setPublishTime(dateFormatConvert(esComplaintInfoSpider.getComplaintTime()));
                        downsideRiskVoList.add(downsideRiskVo);
                    }
                }
            });
        }
        return downsideRiskVoList;
    }
}
