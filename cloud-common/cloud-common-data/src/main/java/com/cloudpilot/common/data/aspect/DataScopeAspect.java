package com.cloudpilot.common.data.aspect;

import com.cloudpilot.common.data.annotation.DataScope;
import com.cloudpilot.common.data.context.DataScopeContext;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * Service 层数据权限切面：把方法上的 @DataScope 写入线程上下文，供未定义业务 Mapper 注解的场景使用
 */
@Aspect
public class DataScopeAspect {

    @Around("@annotation(dataScope)")
    public Object doAround(ProceedingJoinPoint joinPoint, DataScope dataScope) throws Throwable {
        DataScope previous = DataScopeContext.get();
        try {
            DataScopeContext.set(dataScope);
            return joinPoint.proceed();
        } finally {
            if (previous == null) {
                DataScopeContext.clear();
            } else {
                DataScopeContext.set(previous);
            }
        }
    }
}
