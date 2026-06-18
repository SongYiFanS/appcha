package cn.ijiami.job.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.*;

/**
 * @author syf
 * @date 2025-9-1 15:27
 */

@Configuration
public class ThreadPoolConfig {


    @Bean
    public BlockingQueue<String> companyIdsQueue() {
        // 本地阻塞队列，保存待处理的企业ID批任务
        return new LinkedBlockingQueue<>(1000);
    }


    @Bean
    public ExecutorService executorService() {
        return new ThreadPoolExecutor(
                8,
                8,
                60L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1000),
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );
    }

}
