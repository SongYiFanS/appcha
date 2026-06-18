package cn.ijiami.appcha.service.impl;

import cn.ijiami.appcha.entity.EsPackageInfo;
import cn.ijiami.appcha.service.IPackageSearchService;
import cn.zyn.framework.es.service.impl.EsBaseServiceImpl;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

@Service
public class PackageSearchServiceImpl extends EsBaseServiceImpl<EsPackageInfo> implements IPackageSearchService {

    @Override
    public EsPackageInfo selectPackageByMd5(String packageMd5) throws Exception{
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("package_md5.keyword",packageMd5));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id","app_id"}, null)).build();

        EsPackageInfo packageInfo = super.queryForObject(searchQuery,EsPackageInfo.class);

        return packageInfo;
    }

    @Override
    public EsPackageInfo selectPackageById(String id) throws Exception {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termsQuery("_id",id));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder().withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(new String[]{"id","app_id"}, null)).build();

        EsPackageInfo packageInfo = super.queryForObject(searchQuery,EsPackageInfo.class);

        return packageInfo;
    }
}
