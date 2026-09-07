package ar.edu.utn.frba.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(ServiceLoggingAspect.class);

    @Around("@within(org.springframework.stereotype.Service)")
    public Object logServiceOperation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startedAt = System.nanoTime();
        String service = joinPoint.getTarget().getClass().getSimpleName();
        String operation = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            log.info("service={} operation={} outcome=success durationMs={}", service, operation, elapsedMillis(startedAt));
            return result;
        } catch (Throwable exception) {
            log.error("service={} operation={} outcome=error durationMs={}", service, operation,
                    elapsedMillis(startedAt), exception);
            throw exception;
        }
    }

    private long elapsedMillis(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
