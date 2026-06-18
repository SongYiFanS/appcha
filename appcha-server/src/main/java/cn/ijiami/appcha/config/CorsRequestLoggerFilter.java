package cn.ijiami.appcha.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // 确保在CORS过滤器之前执行
public class CorsRequestLoggerFilter implements Filter {

	private static final Logger logger = LoggerFactory.getLogger(CorsRequestLoggerFilter.class);

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		String method = httpRequest.getMethod();
		String uri = httpRequest.getRequestURI();
		String origin = httpRequest.getHeader("Origin");

		// 记录所有进入的请求，包括OPTIONS
		logger.info("=== 过滤器级别请求记录 ===");
		logger.info("方法: {}, URI: {}, Origin: {}", method, uri, origin);

		if ("OPTIONS".equalsIgnoreCase(method)) {
			logger.info("!!!检测到OPTIONS预检请求");
			// 打印预检请求的详细信息
			logger.info("Access-Control-Request-Method: {}", httpRequest.getHeader("Access-Control-Request-Method"));
			logger.info("Access-Control-Request-Headers: {}", httpRequest.getHeader("Access-Control-Request-Headers"));
		}

		chain.doFilter(request, response);

		// 记录响应信息
		logger.info("响应状态: {}, CORS头: {}", httpResponse.getStatus(),
				httpResponse.getHeader("Access-Control-Allow-Origin"));
	}
}
