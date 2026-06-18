package cn.ijiami.pay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;
import tk.mybatis.spring.annotation.MapperScan;

/**
 * Description:
 * All rights Reserved, Designed By ijiami
 * Copyright:	Copyright(C) 2022
 * Company:	ijiami.
 *
 * @version 1.0.0
 * @author: cyl
 * @date: 2022年7月5日 09:40:15
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
@ComponentScan(basePackages = {"cn.ijiami.pay.*", "cn.ijiami.common.*"})
@ServletComponentScan(basePackages = {"cn.ijiami.pay.*"})
@MapperScan("cn.ijiami.pay.mapper")
@EnableCaching
public class PayApiApplication {


    public static void main(String[] args) {
        SpringApplication.run(PayApiApplication.class, args);
    }

}
