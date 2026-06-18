package cn.ijiami.auth.interceptor;

import cn.ijiami.auth.exception.AppchaCustomException;
import cn.ijiami.auth.user.UserContext;
import cn.ijiami.auth.user.UserContextHolder;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * @ClassName RoleResourceRunCheckHandler
 * @Description 拦截器用于获取请求URL，GET请求忽略参数
 * @Author dds
 * @Date 2025/10/14 14:58
 */
@Slf4j
@Component
public class RoleResourceRunCheckInterceptor implements HandlerInterceptor {

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取完整的URL路径（不包括查询参数）
        String contextPath = request.getContextPath();

        String url = request.getRequestURI();
        url = url.substring(contextPath.length());
        log.info("需要校验的url:{}", url);
        UserContext userContext = UserContextHolder.getUserContext();
        if (Objects.isNull(userContext)) {
            userContext = new UserContext();
            // 游客
            userContext.setUserRole("TOURIST");
        }
        // 当存在用户信息,用户角色为空的情况
        String role = userContext.getUserRole();
        if (StringUtils.isEmpty(role) || "null".equals(role)) {
           return true;
        }

        log.info("需要校验的url{},当前拥有的角色:{}", url, role);
        if (StringUtils.equals(role, "vip")) {
            return true;
        }

        // 获取所有需要校验的url
        String allPermissionsStr = redisTemplate.opsForValue().get("role_resources:" + "all");
        Set<String> allPermissions = JSONObject.parseObject(allPermissionsStr, HashSet.class);
        if (!allPermissions.contains(url)) {
            log.info("url:{} 不在校验范围内", url);
            return true;
        }

        // 从Redis中获取权限字符串
        String permissionsStr = redisTemplate.opsForValue().get("role_resources:" + role);

        // 如果Redis中没有找到权限数据，拒绝访问
        if (permissionsStr == null || permissionsStr.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_OK);
            throw new AppchaCustomException("没有访问资源的权限");
        }

        // 将字符串转换为Set<String>
        Set<String> permissions = JSONObject.parseObject(permissionsStr, HashSet.class);

        // 判断URL是否在权限集合中
        if (!permissions.contains(url)) {
            throw new AppchaCustomException("没有访问资源的权限");
        }
        // 继续处理请求
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 请求处理之后进行调用，但是在视图被渲染之前
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 在整个请求结束之后被调用
    }
}
