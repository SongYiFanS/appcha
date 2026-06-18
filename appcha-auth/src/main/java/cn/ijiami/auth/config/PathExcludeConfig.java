package cn.ijiami.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 权限过滤排除路径
 * @author
 * @since 2022-03-22
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "gateway.auth")
public class PathExcludeConfig {
    private String[] shouldSkipUrls;
}