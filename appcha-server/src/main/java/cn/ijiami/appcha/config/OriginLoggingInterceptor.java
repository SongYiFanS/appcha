package cn.ijiami.appcha.config;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class OriginLoggingInterceptor implements HandlerInterceptor {

	private static final Logger logger = LoggerFactory.getLogger(OriginLoggingInterceptor.class);

	@Override
	public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
			throws Exception {
		String origin = request.getHeader("Origin");
		String method = request.getMethod();
		String requestURI = request.getRequestURI();

		logger.info(String.format("请求来源检测 - Origin: %s, Method: %s, URI: %s", origin != null ? origin : "无Origin头",
				method, requestURI));

		return true;
	}
}