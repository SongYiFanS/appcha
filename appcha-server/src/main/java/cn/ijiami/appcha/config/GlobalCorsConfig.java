package cn.ijiami.appcha.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class GlobalCorsConfig {
	
    @Bean
    public CorsFilter corsFilter() {
        //1. 添加 CORS 配置信息
        CorsConfiguration config = new CorsConfiguration();
        config.addAllowedOriginPattern("*appcha*");
        
        config.addAllowedOriginPattern("http://appcha.cn");
        config.addAllowedOriginPattern("https://appcha.cn");
        
        config.addAllowedOriginPattern("http://m.appcha.cn");
        config.addAllowedOriginPattern("https://m.appcha.cn");
        
        config.addAllowedOriginPattern("http://*.appcha.cn");
        config.addAllowedOriginPattern("https://*.appcha.cn");
        
        config.addAllowedOriginPattern("http://*.appcha.cn*");
        config.addAllowedOriginPattern("https://*.appcha.cn*");
        
        config.addAllowedOriginPattern("http://*.appcha.cn:*");
        config.addAllowedOriginPattern("https://*.appcha.cn:*");
        
        config.addAllowedOriginPattern("http://appcha.cn:*");
        config.addAllowedOriginPattern("https://appcha.cn:*");
        
        config.addAllowedOriginPattern("http://localhost:*");
        config.addAllowedOriginPattern("http://127.0.0.1:*");
        
        config.setAllowCredentials(true);
        
        config.addAllowedMethod("*");

//        config.addAllowedMethod("GET");
//        config.addAllowedMethod("POST");
//        config.addAllowedMethod("PUT");
//        config.addAllowedMethod("DELETE");
//        config.addAllowedMethod("PATCH");
//        config.addAllowedMethod("OPTIONS");
        
        config.addAllowedHeader("*");
        
        config.setMaxAge(3600L);

        //2. 为所有接口路径添加映射路径
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        //3. 返回 CorsFilter
//        return new CorsFilter(source);
     // 创建有日志的CORS过滤器
        return new CorsFilter(source) {
            @Override
            protected void doFilterInternal(HttpServletRequest request, 
                                         HttpServletResponse response, 
                                         FilterChain filterChain) 
                    throws ServletException, IOException {
            	
            	logger.info(String.format("CORS过滤器处理请求: %s, %s", request.getMethod(), request.getRequestURI()));
                
                super.doFilterInternal(request, response, filterChain);
                
                logger.info(String.format("CORS过滤器处理完成，响应头: %s", response.getHeader("Access-Control-Allow-Origin")));
            }
        };
    }
}
