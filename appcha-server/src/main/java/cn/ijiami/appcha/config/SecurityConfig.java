package cn.ijiami.appcha.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author syf
 * @date 2025-11-27 10:51
 */

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(authz -> authz
                        // 禁用 Swagger 相关路径
                        .requestMatchers(
                                "/swagger-resources/**",
                                "/swagger-ui/**",
                                "/v2/api-docs",
                                "/v3/api-docs/**",
                                "/swagger-ui.html"
                        ).denyAll()
                        // 允许其他所有请求
                        .anyRequest().permitAll()
                )
		        // 启用CORS支持，并禁用CSRF（如果API是无状态的，通常需要禁用）
		        .cors(cors -> cors.configure(http)) 
                .csrf(AbstractHttpConfigurer::disable); // 根据需求配置 CSRF

        return http.build();
    }
}