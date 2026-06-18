package cn.ijiami.job.service.offline;

import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.kafka.producer.EnterpriseScoreTaskProducer;
import cn.ijiami.job.mapper.CompanyDownloadMonthDetailMapper;
import cn.ijiami.job.util.CalculateUtils;
import cn.ijiami.job.writer.EsWriter;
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
import org.springframework.data.elasticsearch.core.query.NativeSearchQuery;
import org.springframework.data.elasticsearch.core.query.NativeSearchQueryBuilder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;

/**
 * @author syf
 * @date 2025-9-1 15:14
 *
 * 基于行业进行指数计算
 */

@Service
public class RelyOnIndustryIndexCalculationService {

    private static final Logger logger = LoggerFactory.getLogger(RelyOnIndustryIndexCalculationService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private EsWriter esWriter;

    @Autowired
    private  CommonQueryService commonQueryService;

    @Autowired
    private CompanyDownloadMonthDetailMapper companyDownloadMonthDetailMapper;

    @Autowired
    private EnterpriseScoreTaskProducer enterpriseScoreTaskProducer;

    private final ExecutorService executorService;

    public RelyOnIndustryIndexCalculationService(ExecutorService executorService) {
        this.executorService = executorService;
    }


    /**
     * 统计企业竞争力中市场份额以及数字资产生存力指数
     */
    public void competitivenessIndexStart() {
        int[] dateArray = CalculateUtils.getLastYearLastMonth();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.id"));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {
                i++;
                if (i % 10 == 0) {
                    logger.info("开始遍历第{}页", i);
                }
                for (SearchHit<EsCompanyLifeIndex> hit : scroll) {
                    executorService.submit(() -> {
                        try {
                            // 触发任务
                            calculateCompetitivenessIndex(hit.getContent(), dateArray[0], dateArray[1]);
                        } catch (Exception e) {
                            logger.error("计算企业竞争力中市场份额以及数字资产生存力指数失败", e);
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
    }

    /**
     * 计算企业竞争力指数
     */
    public void competitivenessStart() {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.existsQuery("economy_industry_info.id"));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 20))
                .build();
        try {
            SearchScrollHits<EsCompanyLifeIndex> scroll = elasticsearchRestTemplate.searchScrollStart(1000000, searchQuery, EsCompanyLifeIndex.class, IndexCoordinates.of(EsInfoConstant.FILED_COMPANY_LIFE_INDEX));
            int i = 0;
            while (scroll.hasSearchHits()) {

                i++;
                if (i % 10 == 0) {
                    logger.info("开始遍历第{}页", i);
                }
                for (SearchHit<EsCompanyLifeIndex> hit : scroll) {
                    executorService.submit(() -> {
                        try {
                            // 触发任务
                            calculateCompetitiveness(hit.getContent());
                            // 发送事件
                            enterpriseScoreTaskProducer.send(hit.getContent());
                        } catch (Exception e) {
                            logger.error("发送计算企业得分的任务失败", e);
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
    }

    public void calculateCompetitivenessIndex(EsCompanyLifeIndex esCompanyLifeIndex, Integer year, Integer month) throws Exception {
        EsCompanyLifeIndex updateResult = new EsCompanyLifeIndex();
        updateResult.setId(esCompanyLifeIndex.getId());

        String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        // 查询企业上月下载量
        Long companyDownload = companyDownloadMonthDetailMapper.queryCompanyDownload(esCompanyLifeIndex.getId(), year, month);
        /*if (companyDownload != null) {
            Long industryDownload = companyDownloadMonthDetailMapper.queryIndustryDownload(industrySecondId, year, month);
            if (industryDownload != null && industryDownload > 0) {
                BigDecimal companyShare = BigDecimal.valueOf(companyDownload)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(industryDownload), 6, RoundingMode.HALF_UP)
                        .setScale(4, RoundingMode.HALF_UP);
                updateResult.setCompanyMarketShare(companyShare.doubleValue());
            }
        }*/
        /*else {
            esCompanyLifeIndex.setCompanyMarketShare(0.0);
            updateResult.setCompanyMarketShare(0.0);
        }*/

        // 生存力组成分数
        BigDecimal downloadScore = BigDecimal.ZERO;
        BigDecimal lifetimeScore = BigDecimal.ZERO;
        BigDecimal searchIndexScore = BigDecimal.ZERO;
        // 1. 下载量得分
        if (companyDownload != null) {
            Map<String, Long> map = companyDownloadMonthDetailMapper.findMaxAndMinByIndustryId(industrySecondId, year, month);
            downloadScore = BigDecimal.valueOf(CalculateUtils.calculateScore(companyDownload, map));
        }
        // 2. 存活时间得分
        if (esCompanyLifeIndex.getNumberAssetsLifetime() != null) {
            Map<String, Long> lifetimeMap = commonQueryService.getCompanyMaxAndMin(industrySecondId, "number_assets_lifetime");
            lifetimeScore = BigDecimal.valueOf(
                    CalculateUtils.calculateScore(esCompanyLifeIndex.getNumberAssetsLifetime().longValue(), lifetimeMap));
        }
        // 3. 搜索指数得分
        if (esCompanyLifeIndex.getCompanySearchIndex() != null && esCompanyLifeIndex.getCompanySearchIndex() != 0) {
            Map<String, Long> searchIndexMap = commonQueryService.getCompanyMaxAndMin(industrySecondId, "company_search_index");
            searchIndexScore = BigDecimal.valueOf(
                    CalculateUtils.calculateScore(esCompanyLifeIndex.getCompanySearchIndex(), searchIndexMap));
        }
        if (!downloadScore.equals(BigDecimal.ZERO) || !lifetimeScore.equals(BigDecimal.ZERO) || !searchIndexScore.equals(BigDecimal.ZERO)){
            // 生存力得分 = 下载量95% + 存活时间0.05% + 搜索指数0.05%
            BigDecimal totalScore = downloadScore.multiply(BigDecimal.valueOf(0.9))
                    .add(lifetimeScore.multiply(BigDecimal.valueOf(0.05)))
                    .add(searchIndexScore.multiply(BigDecimal.valueOf(0.05)))
                    .setScale(4, RoundingMode.HALF_UP);
            updateResult.setCompanyNumberAssetsLifetime(totalScore.doubleValue());
        }
        if (updateResult.getCompanyMarketShare() == null && updateResult.getCompanyNumberAssetsLifetime() == null){
            return;
        }
        // 更新 ES
        esWriter.modify(updateResult, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
    }

    public void calculateCompetitiveness(EsCompanyLifeIndex esCompanyLifeIndex) throws Exception {
        if (esCompanyLifeIndex.getCompanyMarketShare() == null && esCompanyLifeIndex.getCompanyNumberAssetsLifetime() == null && esCompanyLifeIndex.getCompanyUserAddSpeed() == null){
            return;
        }
        int count = 0;
        EsCompanyLifeIndex updateResult = new EsCompanyLifeIndex();
        updateResult.setId(esCompanyLifeIndex.getId());
        String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        //企业市场份额得分
        BigDecimal marketShare = BigDecimal.ZERO;
        if (esCompanyLifeIndex.getCompanyMarketShare() != null){
            count++;
            marketShare = commonQueryService.calculateCompanyRanking(industrySecondId,esCompanyLifeIndex.getRegisterTime(),"company_market_share",esCompanyLifeIndex.getCompanyMarketShare());
        }
        //企业数字资产生存力得分
        BigDecimal assetsLifetime = BigDecimal.ZERO;
        if (esCompanyLifeIndex.getCompanyNumberAssetsLifetime() != null){
            count++;
            assetsLifetime = commonQueryService.calculateCompanyRanking(industrySecondId,esCompanyLifeIndex.getRegisterTime(),"company_number_assets_lifetime",esCompanyLifeIndex.getCompanyNumberAssetsLifetime());
        }
        //企业用户增长速度得分
        BigDecimal userAddSpeed = BigDecimal.ZERO;
        if (esCompanyLifeIndex.getCompanyUserAddSpeed() != null){
            count++;
            userAddSpeed = commonQueryService.calculateCompanyRanking(industrySecondId,esCompanyLifeIndex.getRegisterTime(),"company_user_add_speed",esCompanyLifeIndex.getCompanyUserAddSpeed());
        }
        BigDecimal competitiveness = marketShare.add(assetsLifetime).add(userAddSpeed)
                .divide(BigDecimal.valueOf(count), 6, RoundingMode.HALF_UP)
                .setScale(4, RoundingMode.HALF_UP);
        esCompanyLifeIndex.setCompanyCompetitiveness(competitiveness.doubleValue());
        updateResult.setCompanyCompetitiveness(competitiveness.doubleValue());
        // 更新 ES
        esWriter.modify(updateResult, EsInfoConstant.FILED_COMPANY_LIFE_INDEX);
    }


}
