package cn.ijiami.openfeign.client.config;


import cn.ijiami.openfeign.client.filter.FeignRequestInterceptor;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfiguration {
    public FeignConfiguration() {
    }

    @Bean
    public RequestInterceptor headerInterceptor() {
        return new FeignRequestInterceptor();
    }
}
