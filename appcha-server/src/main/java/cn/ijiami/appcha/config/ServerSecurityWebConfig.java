package cn.ijiami.appcha.config;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.ijiami.auth.config.PathExcludeConfig;
import cn.ijiami.auth.exception.AppchaCustomException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.List;

@Slf4j
@Configuration
public class ServerSecurityWebConfig implements WebMvcConfigurer {

    @Autowired
    PathExcludeConfig pathExcludeConfig;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("权限过滤器被添加");
        //1.加入的顺序就是拦截器执行的顺序，
        //2.按顺序执行所有拦截器的preHandle
        //3.所有的preHandle 执行完再执行全部postHandle 最后是postHandle
        List<String> list = Arrays.asList("*.js", "*.jpg", "*.gif", "*.css", "*.png", "*.ico");
        registry.addInterceptor(new SaInterceptor(handle -> {
            SaRouter.match("/**")
                    .notMatch(list)
                    .notMatch(pathExcludeConfig.getShouldSkipUrls())
                    .check(r -> {
                        String request = SaHolder.getRequest().getRequestPath();
                        try{
                            log.info("请求接口: {}", request);
                            StpUtil.checkLogin();
                        }catch (Exception e){
                            // 登出接口允许未登录状态访问，其他接口抛出异常
                            if (!request.contains("/user/logoff") && !request.contains("/user/logout")) {
                                throw new AppchaCustomException("token无效", 401);
                            }

                        }
                    });
        })).addPathPatterns("/**");
    }

}