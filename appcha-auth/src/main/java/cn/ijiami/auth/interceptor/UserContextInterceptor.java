package cn.ijiami.auth.interceptor;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTPayload;
import cn.ijiami.auth.config.PathExcludeConfig;
import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContext;
import cn.ijiami.auth.user.UserContextHolder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.PathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
public class UserContextInterceptor implements HandlerInterceptor {
    @Value("${sa-token.token-name}")
    private String tokenHead;
    @Value("${sa-token.jwt-secret-key}")
    private String jwtSecretKey;
    @Autowired
    PathExcludeConfig pathExcludeConfig;

    public UserContextInterceptor() {
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String token = request.getHeader("Authorization");
        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        uri = uri.substring(contextPath.length());
        if (!this.shouldSkip(uri) || StringUtils.isNotBlank(token)) {
            if(StringUtils.isBlank(token)){
                throw new AppchaCustomException("token为空");
            }
            if(!(token.length() > this.tokenHead.length() + 20)){
                throw new AppchaCustomException("非法令牌");
            }
            if(!token.startsWith("Bearer ")){
                throw new AppchaCustomException("令牌格式不正确");
            }
            String authToken = token.substring(7);
            JWT jwt = JWT.of(authToken).setKey(this.jwtSecretKey.getBytes());
            JWTPayload payload = jwt.getPayload();
            UserContext userContext = new UserContext();
            userContext.setTenantId(String.valueOf(payload.getClaim("tenantId")));
            userContext.setUserId(Long.valueOf(payload.getClaim("userId") + ""));
            userContext.setUserName(String.valueOf(payload.getClaim("userName")));
            userContext.setUserRole(String.valueOf(payload.getClaim("userRole")));
            userContext.setToken(authToken);
            UserContextHolder.setUserContext(userContext);
        }

        return true;
    }

    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContextHolder.remove();
    }

    private boolean shouldSkip(String currentUrl) {
        PathMatcher pathMatcher = new AntPathMatcher();
        String[] var3 = this.pathExcludeConfig.getShouldSkipUrls();
        int var4 = var3.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            String skipPath = var3[var5];
            if (pathMatcher.match(skipPath, currentUrl)) {
                return true;
            }
        }

        return false;
    }
}
