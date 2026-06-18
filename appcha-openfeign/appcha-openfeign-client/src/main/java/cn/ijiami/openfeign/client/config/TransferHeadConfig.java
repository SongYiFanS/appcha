package cn.ijiami.openfeign.client.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Feign透传Header配置
 *
 * @author wutao
 * @date 2023/7/7 11:11
 */
@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "gateway.transfer")
public class TransferHeadConfig {

    private List<String> headers;

}
