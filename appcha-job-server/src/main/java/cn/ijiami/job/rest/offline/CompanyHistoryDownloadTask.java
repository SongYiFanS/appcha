package cn.ijiami.job.rest.offline;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.service.offline.CompanyHistoryDownloadService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * @author syf
 * @date 2026-2-26 15:21
 */

@Api(tags = "聚合计算企业历史下载量离线任务-1分钟了解企业使用")
@EnableScheduling
@RestController
@RequestMapping("/company-history-downloads-task/v1")
public class CompanyHistoryDownloadTask {


    private static final Logger logger = LoggerFactory.getLogger(CompanyHistoryDownloadTask.class);

    @Autowired
    private CompanyHistoryDownloadService companyHistoryDownloadService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;

    /**
     * 根据企业id聚合企业历史下载量
     */
    @PostConstruct
    public void calculateCompanyHistoryDownloadTask() {
        new Thread(() -> {
            try {
                companyHistoryDownloadService.calculateCompanyHistoryDownloadTask();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, "calculate-company-download-thread").start();
    }

    @ApiOperation(value = "聚合计算企业历史下载量离线任务---发送所有企业ID到Redis", notes = "聚合计算企业历史下载量离线任务---发送所有企业ID到Redis")
    @RequestMapping(value = "/sendCompanyIdToRedis", method = RequestMethod.GET)
    public void sendOfflineTask() {
        // 加锁，设置锁超时时间10小时（防止任务异常挂死）
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(RedisStrConstant.STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK_LOCK, "1", Duration.ofHours(10));

        if (Boolean.TRUE.equals(success)) {
            logger.info("本节点获取到锁，开始执行聚合计算企业历史下载量离线生产者任务...");
            try {
                scrollAndSendToRedis();
            } catch (Exception e) {
                logger.error("执行聚合计算企业历史下载量离线生产者任务失败", e);
            } finally {
                // 正常执行完毕后删除锁
                redisTemplate.delete(RedisStrConstant.STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK_LOCK);
                logger.info("聚合计算企业历史下载量离线生产者任务执行完毕，锁已释放。");
            }
        } else {
            logger.info("已有其他节点在执行聚合计算企业历史下载量离线生产者任务，本节点跳过。");
        }
    }

    private void scrollAndSendToRedis() {
        String[] fields = {"id"};
        BoolQueryBuilder boolQueryBuilder = QueryBuilders.boolQuery();
        // 每页 100 条
        NativeSearchQuery searchQuery = new NativeSearchQueryBuilder()
                .withQuery(boolQueryBuilder)
                .withSourceFilter(new FetchSourceFilter(fields, null))
                .withPageable(PageRequest.of(0, 100))
                .build();

        try {
            SearchScrollHits<EsCompanyInfo> scroll = elasticsearchRestTemplate.searchScrollStart(
                    60000, // scroll 超时时间 60s
                    searchQuery,
                    EsCompanyInfo.class,
                    IndexCoordinates.of("zy_masp_company_index")
            );
            List<String> buffer = new ArrayList<>(100);
            int page = 0;
            //int maxPage = 100; // 最多 100 页
            //while (scroll.hasSearchHits() && page < maxPage) {
            while (scroll.hasSearchHits()) {
                page++;
                if (page % 10 == 0) {
                    logger.info("开始遍历第 {} 页", page);
                }
                for (SearchHit<EsCompanyInfo> hit : scroll) {
                    buffer.add(hit.getContent().getId());
                    // 每 100 条发一次
                    if (buffer.size() >= 100) {
                        sendBatchToRedis(buffer);
                        buffer.clear();
                    }
                }
                // 下一页
                scroll = elasticsearchRestTemplate.searchScrollContinue(
                        scroll.getScrollId(),
                        60000,
                        EsCompanyInfo.class,
                        IndexCoordinates.of("zy_masp_company_index")
                );
            }
            // 处理最后不足 100 条的数据
            if (!buffer.isEmpty()) {
                sendBatchToRedis(buffer);
                buffer.clear();
            }
            // 释放资源
            if (scroll.getScrollId() != null) {
                elasticsearchRestTemplate.searchScrollClear(Collections.singletonList(scroll.getScrollId()));
            }
        } catch (Exception e) {
            logger.error("滚动查询并发送 Redis 失败", e);
        }
    }

    private void sendBatchToRedis(List<String> batch) {
        try {
            redisTemplate.opsForList().rightPushAll(RedisStrConstant.STR_APPCHA_COMPANY_HISTORY_DOWNLOAD_TASK, batch);
            logger.info("成功写入 Redis 队列 {} 条数据", batch.size());
        } catch (Exception e) {
            logger.error("批量发送 appcha:company_history_download_task 失败", e);
        }
    }

    @GetMapping(value = "/testCompanyHistoryDownload")
    public void testCompanyHistoryDownload(String companyId){
        companyHistoryDownloadService.processTask(companyId);
    }

}
