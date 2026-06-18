package cn.ijiami.job.service.offline;

import cn.ijiami.job.constant.EsFieldConstant;
import cn.ijiami.job.constant.EsInfoConstant;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.entity.statistics.EsCompanyLifeIndex;
import cn.ijiami.job.kafka.producer.EnterpriseScoreTaskProducer;
import cn.ijiami.job.util.CalculateUtils;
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
import java.util.*;
import java.util.concurrent.*;

/**
 * @author syf
 * @date 2025-7-31 15:28
 */

@Service
public class CompanyJumpService {

    private static final Logger logger = LoggerFactory.getLogger(CompanyJumpService.class);

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    @Autowired
    private CommonQueryService commonQueryService;

    @Autowired
    private EnterpriseScoreTaskProducer enterpriseScoreTaskProducer;

    @Autowired
    private CompanyOfflineServiceNew companyOfflineServiceNew;

    @Autowired
    private CompanyDigitalAssetOfflineService companyDigitalAssetOfflineService;

    @Autowired
    private RelyOnIndustryIndexCalculationService relyOnIndustryIndexCalculationService;

    private final ExecutorService executorService;

    public CompanyJumpService(ExecutorService executorService) {
        this.executorService = executorService;
    }


    /**
     * 插队企业离线任务
     */
    public void jumpCompanyOfflineTaskStart(String companyId) throws Exception {
        logger.info("根据企业id开始执行离线任务，companyId={}", companyId);
        EsCompanyInfo esCompanyInfo = commonQueryService.findCompanyById(companyId);
        if (null == esCompanyInfo) {
            logger.info("企业原始数据不存在，companyId={}", companyId);
            return;
        }
        if(null == esCompanyInfo.getEconomyIndustryInfo()) {
            logger.info("企业缺少新行业信息，不再处理。name：{}，id：{}", esCompanyInfo.getName(), esCompanyInfo.getId());
            return;
        }
        //查询企业下应用的功能类型
        List<String> categoryIdList = commonQueryService.getCompanyCategoryIdList(esCompanyInfo.getId());
        //1.统计基于行业信息的指标
        companyDigitalAssetOfflineService.industryNumberAssetsCount(categoryIdList);
        logger.info("-------------1、单条企业插队，行业任务执行结束------------");
        //2.计算企业、应用指数
        companyOfflineServiceNew.processTask(esCompanyInfo,true);
        logger.info("-------------2、单条企业插队，企业任务执行结束------------");
        //3.统计行业下数字资产生命力
        companyDigitalAssetOfflineService.industryNumberAssetsLifetimeStart(categoryIdList);
        logger.info("-------------3、单条企业插队，行业下数字资产生命力执行结束------------");
        //4.统计企业竞争力中市场份额以及数字资产生存力指数    如果新的企业的值是排名前一百，就根据当前企业的行业重新触发
        EsCompanyLifeIndex esCompanyLifeIndex = commonQueryService.findAppchaCompanyById(companyId);
        if (esCompanyLifeIndex == null){
            return;
        }
        int[] dateArray = CalculateUtils.getLastYearLastMonth();
        competitivenessIndex(esCompanyLifeIndex, dateArray[0], dateArray[1],true);
        logger.info("-------------4、单条企业插队，企业竞争力中市场份额以及数字资产生存力指数执行结束------------");
        logger.info("-------------休眠10秒钟等待修改完成es数据------------");
        Thread.sleep(10000);
        EsCompanyLifeIndex esCompanyLifeIndex1 = commonQueryService.findAppchaCompanyById(companyId);
        //5.统计企业竞争力指数以及雷达图指数    如果新的企业的值是排名前一百，就根据当前企业的行业重新触发
        competitiveness(esCompanyLifeIndex1,true);
        logger.info("-------------5、单条企业插队，企业竞争力指数以及雷达图指数执行结束------------");

    }


    public void competitivenessIndex(EsCompanyLifeIndex esCompanyLifeIndex,Integer year,Integer month,boolean flag) throws Exception {
        String industrySecondId = esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId();
        if (esCompanyLifeIndex.getCompanyMarketShare() == null && esCompanyLifeIndex.getCompanyNumberAssetsLifetime() == null){
            return;
        }
        relyOnIndustryIndexCalculationService.calculateCompetitivenessIndex(esCompanyLifeIndex,year,month);
        //优化需求，查询当前计算指数在当前行业是否排名前百，如果排名前百，则全量计算当前企业所属行业数据
        if (flag && esCompanyLifeIndex.getCompanyMarketShare() != null) {
            if (commonQueryService.calculateCompanyRanking1(industrySecondId,esCompanyLifeIndex.getRegisterTime(),"company_market_share",esCompanyLifeIndex.getCompanyMarketShare())){
                logger.info("当前企业计算企业市场份额指数排名100，根据当前企业行业全量计算");
                competitivenessIndustryIndex(industrySecondId);
                return;
            }
        }
        if (flag && esCompanyLifeIndex.getCompanyNumberAssetsLifetime() != null) {
            if (commonQueryService.calculateCompanyRanking1(industrySecondId,esCompanyLifeIndex.getRegisterTime(),"company_number_assets_lifetime",esCompanyLifeIndex.getCompanyNumberAssetsLifetime())){
                logger.info("当前企业计算企业数字资产生存力指数排名100，根据当前企业行业全量计算");
                competitivenessIndustryIndex(industrySecondId);
            }
        }

    }

    public void competitiveness(EsCompanyLifeIndex esCompanyLifeIndex,boolean flag) throws Exception {
        relyOnIndustryIndexCalculationService.calculateCompetitiveness(esCompanyLifeIndex);
        if (flag){
            // 发送事件
            enterpriseScoreTaskProducer.sendJumpTask(esCompanyLifeIndex);
            //优化需求，查询当前计算指数在当前行业是否排名前百，如果排名前百，则全量计算当前企业所属行业数据
            if (BigDecimal.valueOf(esCompanyLifeIndex.getCompanyCompetitiveness()).compareTo(BigDecimal.ZERO) != 0) {
                if (commonQueryService.calculateCompanyRanking1(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId(),
                        esCompanyLifeIndex.getRegisterTime(),"company_competitiveness",esCompanyLifeIndex.getCompanyNumberAssetsLifetime())){
                    logger.info("当前企业计算企业竞争力指数排名100，根据当前企业行业全量计算");
                    competitivenessIndustry(esCompanyLifeIndex.getEconomyIndustryInfo().getIndustrySecondId());
                }
            }
        }
    }

    public void competitivenessIndustryIndex(String industrySecondId) {
        int[] dateArray = CalculateUtils.getLastYearLastMonth();
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                //从0页开始查，每页50个结果
                .withPageable(PageRequest.of(0, 50))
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
                            competitivenessIndex(hit.getContent(), dateArray[0], dateArray[1],false);
                        } catch (Exception e) {
                            logger.error("统计插队企业竞争力中市场份额以及数字资产生存力指数失败", e);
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

    public void competitivenessIndustry(String industrySecondId) {
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        boolQueryBuilder.must(QueryBuilders.termQuery(EsFieldConstant.FIELD_ECONOMY_INDUSTRY_INFO_SECOND_ID, industrySecondId));
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withPageable(PageRequest.of(0, 50))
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
                            competitiveness(hit.getContent(),false);
                            // 发送事件
                            enterpriseScoreTaskProducer.sendJumpTask(hit.getContent());
                            //searchDigitalCompetitivenessByCompany(hit.getContent());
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

}
