package com.cloudpilot.common.web.aspect;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Controller 请求日志切面，记录请求方法、路径、处理器和耗时
 */
@Slf4j
@Aspect
@RequiredArgsConstructor
public class RequestLogAspect {

    @Around("@within(org.springframework.web.bind.annotation.RestController)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String httpMethod = "";
        String uri = "";
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            httpMethod = request.getMethod();
            uri = request.getRequestURI();
        }
        String handler = joinPoint.getSignature().toShortString();
        try {
            Object result = joinPoint.proceed();
            log.info("{} {} -> {} cost={}ms", httpMethod, uri, handler, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable e) {
            log.error("{} {} -> {} cost={}ms error={}", httpMethod, uri, handler,
                    System.currentTimeMillis() - start, e.getMessage());
            throw e;
        }
    }
}
