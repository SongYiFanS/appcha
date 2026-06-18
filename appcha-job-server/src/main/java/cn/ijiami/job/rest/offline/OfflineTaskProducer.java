package cn.ijiami.job.rest.offline;

import cn.ijiami.job.constant.RedisStrConstant;
import cn.ijiami.job.entity.es.EsCompanyInfo;
import cn.ijiami.job.kafka.KafkaProducerClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.elasticsearch.index.query.BoolQueryBuilder;
import org.elasticsearch.index.query.QueryBuilders;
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
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * @author syf
 * @date 2025-9-2 14:44
 *
 * 离线任务生产者逻辑
 */

@Component
@RequiredArgsConstructor
@Slf4j
public class OfflineTaskProducer {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ElasticsearchRestTemplate elasticsearchRestTemplate;


    //@Scheduled(cron = "0 0 0 1 * ?")
    public void runProducerJob() {
        // 加锁，设置锁超时时间10小时（防止任务异常挂死）
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(RedisStrConstant.STR_APPCHA_APPNAME_OFFLINE_TASK_LOCK, "1", Duration.ofHours(10));

        if (Boolean.TRUE.equals(success)) {
            log.info("本节点获取到锁，开始执行离线任务生产者任务...");
            try {
                scrollAndSendToRedis();
            } catch (Exception e) {
                log.error("执行离线任务生产者任务失败", e);
            } finally {
                // 正常执行完毕后删除锁
                redisTemplate.delete(RedisStrConstant.STR_APPCHA_APPNAME_OFFLINE_TASK_LOCK);
                log.info("离线任务生产者任务执行完毕，锁已释放。");
            }
        } else {
            log.info("已有其他节点在执行离线任务生产者任务，本节点跳过。");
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
                    log.info("开始遍历第 {} 页", page);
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
            log.error("滚动查询并发送 Redis 失败", e);
        }
    }

    private void sendBatchToRedis(List<String> batch) {
        try {
            redisTemplate.opsForList().rightPushAll(RedisStrConstant.STR_APPCHA_APP_OFFLINE_TASK_ALL, batch);
            log.info("成功写入 Redis 队列 {} 条数据", batch.size());
        } catch (Exception e) {
            log.error("批量发送 offline_company_topic 失败", e);
        }
    }

}
