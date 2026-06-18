package cn.ijiami.appcha;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 控制台、官网对外入口
 */
@EnableScheduling
@EnableDiscoveryClient
@ComponentScan(basePackages = { "cn.ijiami.**", "cn.zyn.framework.es.*"})
@EnableFeignClients(basePackages = "cn.ijiami.**")
@SpringBootApplication
public class AppchaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppchaApplication.class, args);
    }

}
