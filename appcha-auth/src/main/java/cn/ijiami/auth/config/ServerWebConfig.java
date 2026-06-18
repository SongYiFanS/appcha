package cn.ijiami.auth.config;

import cn.ijiami.auth.interceptor.RoleResourceRunCheckInterceptor;
import cn.ijiami.auth.interceptor.UserContextInterceptor;
import lombok.extern.java.Log;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE)
@Configuration
public class ServerWebConfig implements WebMvcConfigurer {

    @Resource
    UserContextInterceptor userContextInterceptor;

    @Resource
    private RoleResourceRunCheckInterceptor roleResourceRunCheckInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("用户上下文过滤器被添加");
        //1.加入的顺序就是拦截器执行的顺序，
        //2.按顺序执行所有拦截器的preHandle
        //3.所有的preHandle 执行完再执行全部postHandle 最后是postHandle
        List<String> excludePatterns = Arrays.asList("*.js", "*.jpg", "*.gif", "*.css", "*.png", "*.ico");
        registry.addInterceptor(userContextInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePatterns);
        // 设置拦截器，拦截所有请求，除了js、css、png、ico、jpg、gif,进行权限校验
       registry.addInterceptor(roleResourceRunCheckInterceptor).addPathPatterns("/**").excludePathPatterns(excludePatterns);
    }

}