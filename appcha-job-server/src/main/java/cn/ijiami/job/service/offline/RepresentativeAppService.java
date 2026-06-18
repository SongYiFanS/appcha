package cn.ijiami.job.service.offline;

import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.entity.doris.CompanyRepresentativeApp;
import cn.ijiami.job.entity.es.EsAppInfo;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.mapper.CompanyRepresentativeAppMapper;
import cn.ijiami.job.writer.DorisJdbcWriter;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.core.ElasticsearchRestTemplate;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchScrollHits;
import org.springframework.data.elasticsearch.core.mapping.IndexCoordinates;
import org.springframework.data.elasticsearch.core.query.FetchSourceFilter;
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.stream.Collectors;

/**
 * @author syf
 * @date 2025-12-23 15:20
 *
 * 离线任务企业选取代表性应用任务实现类
 */

@Service
public class RepresentativeAppService {

    private static final Logger logger = LoggerFactory.getLogger(RepresentativeAppService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private CompanyRepresentativeAppMapper companyRepresentativeAppMapper;

    @Autowired
    private DorisJdbcWriter dorisJdbcWriter;

    private final ExecutorService executorService;

    public RepresentativeAppService(ExecutorService executorService) {
        this.executorService = executorService;
    }

    /**
     * 开始循环所有企业寻找代表性应用
     */
    public void representativeAppTaskStart(){
        logger.info("企业寻找代表性应用任务开始");
        String[] fields = {"id", "name"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    logger.info("企业寻找代表性应用开始遍历第{}页", i);
                }
                for (SearchHit<EsCompanyLifeIndex> hit : scroll) {
                    executorService.submit(() -> {
                        try {
                            // 触发任务
                            processTask(hit.getContent());
                        } catch (Exception e) {
                            logger.error("企业寻找代表性应用离线任务异常,id:{}", hit.getContent().getId());
                            logger.error("", e);
                        }
                    });
                }
                //取下一页，scrollId在es服务器上可能会发生变化，需要用最新的。发起continueScroll请求会重新刷新快照保留时间
                scroll = elasticsearchRestTemplate.searchScrollContinue(scroll.getScrollId(), 1000000, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            }
            List<String> scrollIdList = new ArrayList<>();
            scrollIdList.add(scroll.getScrollId());
            //及时释放es服务器资源
            elasticsearchRestTemplate.searchScrollClear(scrollIdList);
        } catch (Exception e) {
            e.printStackTrace();
        }
        logger.info("企业寻找代表性应用任务结束");
    }


    public void processTask(EsCompanyLifeIndex esCompanyLifeIndex) {
        String companyId = esCompanyLifeIndex.getId();
        //获取企业下所有的app
        List<EsAppInfo> list = commonQueryService.findAppInfoByCompanyId(companyId);
        if (list == null || list.isEmpty()) {
            logger.info("根据企业未找到代表性应用，企业ID为：{}",companyId);
            return;
        }
        //同名应用合并，并将渠道的下载量求和
        List<EsAppInfo> resultList = list.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(es -> {
                    String name = es.getName();
                    if (name == null) {
                        return "";
                    }
                    // iOS(type=2)：去掉 "-" 及后面
                    if ("2".equals(es.getAppType())) {
                        int idx = name.indexOf("-");
                        return idx > -1 ? name.substring(0, idx) : name;
                    }
                    return name;
                }))
                .values()
                .stream()
                .map(group -> {
                    // 1.取下载量最大的那条（appId 来源）
                    EsAppInfo maxDownloadApp = group.stream()
                            .max(Comparator.comparingLong(es -> es.getAllChannelDownTotal() == null ? 0L : es.getAllChannelDownTotal())).orElse(null);
                    if (maxDownloadApp == null) {
                        return null;
                    }
                    // 2.下载量 sum
                    long totalDownload = group.stream()
                            .mapToLong(es -> es.getAllChannelDownTotal() == null ? 0L : es.getAllChannelDownTotal()).sum();
                    // 3.最新版本更新时间 max（Instant）
                    Instant latestInstant = group.stream()
                            .map(EsAppInfo::getLatestVersionLastPublishTime)
                            .filter(Objects::nonNull)
                            .map(Instant::parse)
                            .max(Instant::compareTo)
                            .orElse(null);

                    // 4.首次发版时间 min（Instant）
                    Instant firstInstant = group.stream()
                            .map(EsAppInfo::getFirstPublishTime)
                            .filter(Objects::nonNull)
                            .map(Instant::parse)
                            .min(Instant::compareTo)
                            .orElse(null);

                    // 5.组装新对象
                    EsAppInfo result = new EsAppInfo();
                    result.setId(maxDownloadApp.getId());
                    result.setAppType(maxDownloadApp.getAppType());
                    result.setName(maxDownloadApp.getName());
                    result.setAllChannelDownTotal(totalDownload);

                    // Instant → String（仍然是 Z 时间）
                    result.setLatestVersionLastPublishTime(
                            latestInstant == null ? null : latestInstant.toString()
                    );
                    result.setFirstPublishTime(
                            firstInstant == null ? null : firstInstant.toString()
                    );

                    return result;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Instant now = Instant.now();
        Instant oneYearAgo = now.minus(365, ChronoUnit.DAYS);

        EsAppInfo representativeApp = resultList.stream()
                .max(Comparator.<EsAppInfo>comparingLong(es ->
                                        es.getAllChannelDownTotal() == null ? 0L : es.getAllChannelDownTotal()
                                )
                                .thenComparing(es -> {
                                    // 近一年有更新优先
                                    if (es.getLatestVersionLastPublishTime() == null) {
                                        return Instant.MIN;
                                    }
                                    Instant latest = Instant.parse(es.getLatestVersionLastPublishTime());
                                    return latest.isAfter(oneYearAgo) ? Instant.MAX : Instant.MIN;
                                })
                )
                .orElse(null);

        if (representativeApp == null){
            return;
        }
        //插入企业代表性应用关联表
        addCompanyRepresentativeApp(companyId,representativeApp.getId(),representativeApp.getName());
    }

    private void addCompanyRepresentativeApp(String companyId, String appId, String appName) {
        CompanyRepresentativeApp companyRepresentativeApp = new CompanyRepresentativeApp();
        companyRepresentativeApp.setId(companyId);
        companyRepresentativeApp.setAppId(appId);
        companyRepresentativeApp.setAppName(appName);
        companyRepresentativeApp.setIndexType(1);
        companyRepresentativeApp.setCreateTime(LocalDateTime.now());
        dorisJdbcWriter.batchInsert(Collections.singletonList(companyRepresentativeApp));
    }

}
