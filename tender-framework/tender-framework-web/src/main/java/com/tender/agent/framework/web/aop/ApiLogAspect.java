package com.tender.agent.framework.web.aop;

import com.tender.agent.framework.core.response.Response;
import com.tender.agent.framework.web.filter.RequestIdFilter;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Logs controller-layer requests and failures with request identifiers and sanitized arguments.
 */
@Aspect
public class ApiLogAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiLogAspect.class);
    private static final int MAX_LOG_LENGTH = 2048;

    /**
     * Logs controller invocations and failures.
     *
     * @param joinPoint the intercepted controller invocation
     * @return the intercepted result
     * @throws Throwable if the invocation fails
     */
    @Around("execution(public * com.tender.agent..controller..*.*(..))")
    public Object logApiInvocation(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        HttpServletRequest request = currentRequest();
        String requestId = MDC.get(RequestIdFilter.REQUEST_ID_MDC_KEY);
        String handler = handlerName(joinPoint);
        String argsSummary = ApiLogSanitizer.sanitize(joinPoint.getArgs(), MAX_LOG_LENGTH);
        String method = request != null ? request.getMethod() : "N/A";
        String uri = request != null ? request.getRequestURI() : "N/A";

        try {
            Object result = joinPoint.proceed();
            long durationMs = System.currentTimeMillis() - startTime;
            LOGGER.info(
                "api_request_completed requestId={} method={} uri={} handler={} durationMs={} responseCode={} args={}",
                requestId, method, uri, handler, durationMs, resolveResponseCode(result), argsSummary
            );
            return result;
        } catch (Throwable throwable) {
            long durationMs = System.currentTimeMillis() - startTime;
            LOGGER.error(
                "api_request_failed requestId={} method={} uri={} handler={} durationMs={} exception={} args={}",
                requestId, method, uri, handler, durationMs, throwable.getClass().getName(), argsSummary, throwable
            );
            throw throwable;
        }
    }

    private HttpServletRequest currentRequest() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private String handlerName(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        return signature.getDeclaringTypeName() + "." + signature.getName();
    }

    private String resolveResponseCode(Object result) {
        if (result instanceof Response<?> response) {
            return response.code();
        }
        return "UNKNOWN";
    }
}
