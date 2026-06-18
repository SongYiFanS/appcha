package cn.ijiami.auth.filter;

import cn.hutool.json.JSONUtil;
import cn.ijiami.auth.config.PathExcludeConfig;
import cn.ijiami.auth.enums.AppchaErrorCode;
import cn.ijiami.framework.common.response.BaseResponse;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@Component
@Order(-2147483648)
public class AuthCheckFilter implements Filter {
    private static final Logger log = LogManager.getLogger(AuthCheckFilter.class);
    @Value("${sa-token.token-name}")
    private String tokenHead;
    @Value("${sa-token.jwt-secret-key}")
    private String key;
    @Autowired
    PathExcludeConfig pathExcludeConfig;

    public AuthCheckFilter() {
    }

    public void init(FilterConfig filterConfig) throws ServletException {
    }

    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String contextPath = req.getContextPath();
        String uri = req.getRequestURI();
        uri = uri.substring(contextPath.length());
        if (!this.shouldSkip(uri)) {
            String authToken = req.getHeader(this.tokenHead);
            if (StringUtils.isBlank(authToken)) {
                this.checkFail(response, AppchaErrorCode.TOKEN_ILLEGAL.getCode(), AppchaErrorCode.TOKEN_ILLEGAL.getMessage());
                return;
            }
        }

        chain.doFilter(request, response);
    }

    public void destroy() {
    }

    private boolean shouldSkip(String currentUrl) {
        PathMatcher pathMatcher = new AntPathMatcher();
        String[] var3 = this.pathExcludeConfig.getShouldSkipUrls();
        int var4 = var3.length;

        for (int var5 = 0; var5 < var4; ++var5) {
            String skipPath = var3[var5];
            if (pathMatcher.match(skipPath, currentUrl)) {
                return true;
            }
        }

        return false;
    }

    private void checkFail(ServletResponse resp, int statusCode, String message) {
        BaseResponse baseResponse = new BaseResponse();
        baseResponse.setStatus(statusCode);
        baseResponse.setMessage(message);
        HttpServletResponse response = (HttpServletResponse) resp;
        response.setHeader("Content-Type", "application/json;charset=UTF-8");
        response.setStatus(200);

        try {
            OutputStream outputStream = response.getOutputStream();
            Throwable var7 = null;

            try {
                outputStream.write(JSONUtil.toJsonStr(baseResponse).getBytes(StandardCharsets.UTF_8));
                outputStream.flush();
            } catch (Throwable var17) {
                var7 = var17;
                throw var17;
            } finally {
                if (outputStream != null) {
                    if (var7 != null) {
                        try {
                            outputStream.close();
                        } catch (Throwable var16) {
                            var7.addSuppressed(var16);
                        }
                    } else {
                        outputStream.close();
                    }
                }

            }
        } catch (Exception var19) {
        }

    }
}
