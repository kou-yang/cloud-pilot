package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.redis.annotation.RedissonLock;
import com.cloudpilot.common.redis.service.RedissonLockService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;

import java.lang.reflect.Method;

/**
 * Redisson 分布式锁切面
 */
@Aspect
@Order(0)
@RequiredArgsConstructor
public class RedissonLockAspect {

    private final RedissonLockService lockService;

    @Around("@annotation(redissonLock)")
    public Object around(ProceedingJoinPoint joinPoint, RedissonLock redissonLock) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        String prefix = StringUtils.isBlank(redissonLock.prefixKey())
                ? method.getDeclaringClass().getName() + "#" + method.getName()
                : redissonLock.prefixKey();
        String key = KeyExpressionResolver.resolve(redissonLock.key(), joinPoint);
        String lockKey = StringUtils.isBlank(key) ? prefix : prefix + ":" + key;
        return lockService.executeWithLockThrows(lockKey, redissonLock.waitTime(), redissonLock.timeUnit(), joinPoint::proceed);
    }
}
