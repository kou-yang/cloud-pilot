package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.redis.annotation.Idempotent;
import com.cloudpilot.common.redis.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.time.Duration;

/**
 * 接口幂等切面
 */
@Aspect
@RequiredArgsConstructor
public class IdempotentAspect {

    private final RedisService redisService;

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String key = KeyExpressionResolver.resolve(idempotent.key(), joinPoint);
        if (StringUtils.isBlank(key)) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "幂等Key不能为空");
        }
        String redisKey = idempotent.prefix() + key;
        Duration ttl = Duration.of(idempotent.expire(), idempotent.timeUnit().toChronoUnit());
        boolean success = redisService.setIfAbsent(redisKey, "1", ttl);
        if (BooleanUtils.isFalse(success)) {
            throw new BusinessException(CommonErrorEnum.REPEAT_SUBMIT_ERROR, idempotent.message());
        }
        try {
            return joinPoint.proceed();
        } catch (Throwable e) {
            // 业务失败时释放 key，允许重试；成功则保留到过期时间，防止重复提交
            redisService.delete(redisKey);
            throw e;
        }
    }
}
