package com.cloudpilot.common.data.aspect;

import com.cloudpilot.common.data.annotation.DataScope;
import com.cloudpilot.common.data.context.DataScopeContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * 数据权限设置上下文切面
 */
@Aspect
public class DataScopeAspect {

    @Around("@annotation(dataScope)")
    public Object doAround(ProceedingJoinPoint joinPoint, DataScope dataScope) throws Throwable {
        try {
            DataScopeContext.set(dataScope);
            return joinPoint.proceed();
        } finally {
            DataScopeContext.clear();
        }
    }
}
