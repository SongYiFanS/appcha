package cn.ijiami.openfeign.client.filter;

import cn.ijiami.openfeign.client.config.TransferHeadConfig;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class FeignRequestInterceptor implements RequestInterceptor {
    @Value("${sa-token.token-name:Authorization}")
    private String tokenHead;
    @Autowired
    TransferHeadConfig transferHeadConfig;

    public FeignRequestInterceptor() {
    }

    public void apply(RequestTemplate requestTemplate) {
        Map<String, String> headers = this.getHeaders();
        headers.forEach((x$0, xva$1) -> {
            requestTemplate.header(x$0, new String[]{xva$1});
        });
    }

    private Map<String, String> getHeaders() {
        Map<String, String> map = new LinkedHashMap();
        if (RequestContextHolder.getRequestAttributes() != null) {
            HttpServletRequest request = ((ServletRequestAttributes)RequestContextHolder.getRequestAttributes()).getRequest();
            Enumeration<String> headerNames = request.getHeaderNames();
            Map<String, Object> transferKeyMap = new HashMap();
            transferKeyMap.put(this.tokenHead.toLowerCase(), "");
            if (this.transferHeadConfig != null && this.transferHeadConfig.getHeaders() != null) {
                this.transferHeadConfig.getHeaders().forEach((k) -> {
                    transferKeyMap.put(k.toLowerCase(), "");
                });
            }

            while(headerNames.hasMoreElements()) {
                String key = (String)headerNames.nextElement();
                if (transferKeyMap.containsKey(key.toLowerCase())) {
                    String value = request.getHeader(key);
                    if (this.tokenHead.equalsIgnoreCase(key) && !value.startsWith("Bearer ")) {
                        value = String.format("Bearer %s", value);
                    }

                    map.put(key, value);
                }
            }
        }

        return map;
    }
}
