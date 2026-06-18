package cn.ijiami.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.elasticsearch.ElasticsearchDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.elasticsearch.ReactiveElasticsearchRestClientAutoConfiguration;
import org.springframework.boot.autoconfigure.elasticsearch.ElasticsearchRestClientAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableDiscoveryClient
@EnableScheduling
@ComponentScan(basePackages = { "cn.ijiami.**", "cn.zyn.framework.es.*"})
@EnableFeignClients(basePackages = "cn.ijiami.*")
@SpringBootApplication(exclude = {
	    ElasticsearchDataAutoConfiguration.class,
	    ElasticsearchRestClientAutoConfiguration.class,
	    ReactiveElasticsearchRestClientAutoConfiguration.class
	})
public class AppchaJobApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppchaJobApplication.class,args);
    }
}
