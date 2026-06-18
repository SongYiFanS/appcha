package cn.ijiami.auth.config;

import cn.ijiami.auth.filter.AuthCheckFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    public FilterConfig() {
    }

    @Bean
    public FilterRegistrationBean filterRegistrationBean(AuthCheckFilter authCheckFilter) {
        FilterRegistrationBean filterRegistrationBean = new FilterRegistrationBean();
        filterRegistrationBean.setFilter(authCheckFilter);
        filterRegistrationBean.addUrlPatterns(new String[]{"/*"});
        filterRegistrationBean.setOrder(-2147483648);
        return filterRegistrationBean;
    }
}