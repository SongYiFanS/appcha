package cn.ijiami.job.writer;

import com.baomidou.dynamic.datasource.annotation.DS;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.dao.DataAccessException;
import org.springframework.retry.support.RetryTemplate;

import java.net.SocketException;
import java.sql.SQLTimeoutException;

@Aspect
@DS("doris")
public class DorisWriteAspect {

    @Around("@annotation(org.springframework.transaction.annotation.Transactional)")
    public Object handleWriteOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } catch (DataAccessException e) {
            if (isRetryable(e)) {
                // 重试逻辑（指数退避）
                return RetryTemplate.builder()
                        .maxAttempts(3)
                        .fixedBackoff(1000)
                        .build()
                        .execute(ctx -> joinPoint.proceed());
            }
            throw new Exception("写入失败", e);
        }
    }

    private boolean isRetryable(DataAccessException e) {
        return e.getCause() instanceof SQLTimeoutException
                || e.getCause() instanceof SocketException;
    }
}
