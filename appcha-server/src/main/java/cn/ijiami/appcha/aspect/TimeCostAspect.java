package cn.ijiami.appcha.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class TimeCostAspect {

	private static final Logger LOG = LoggerFactory.getLogger(TimeCostAspect.class);

	@Around("execution(* cn.ijiami.appcha.rest..*.*(..))")
	public Object logTimeCost(ProceedingJoinPoint joinPoint) throws Throwable {
		long startTime = System.currentTimeMillis();

		// 获取请求信息（可选）
		ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

		try {
			return joinPoint.proceed(); // 执行目标方法
		} finally {
			LOG.info("[{}] [{}] cost: {}", attributes.getRequest().getRequestURI(),
					joinPoint.getSignature().toShortString(), System.currentTimeMillis() - startTime);
		}
	}

}
