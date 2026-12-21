package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.redis.annotation.Idempotent;
import com.cloudpilot.common.redis.service.RedisService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class IdempotentAspectTest {

    private final RedisService redisService = mock(RedisService.class);
    private final IdempotentAspect aspect = new IdempotentAspect(redisService);

    @Test
    void shouldProceedWhenKeyAcquired() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        when(redisService.setIfAbsent(eq("idempotent:order-1"), eq("1"), eq(Duration.ofSeconds(5)))).thenReturn(true);
        when(joinPoint.proceed()).thenReturn("ok");

        Object result = aspect.around(joinPoint, annotation());

        assertThat(result).isEqualTo("ok");
        verify(redisService, never()).delete(any());
    }

    @Test
    void shouldRejectDuplicateSubmit() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        when(redisService.setIfAbsent(eq("idempotent:order-1"), eq("1"), eq(Duration.ofSeconds(5)))).thenReturn(false);

        assertThatThrownBy(() -> aspect.around(joinPoint, annotation()))
                .isInstanceOf(BusinessException.class);
        verify(joinPoint, never()).proceed();
    }

    @Test
    void shouldDeleteKeyWhenBusinessFails() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        when(redisService.setIfAbsent(eq("idempotent:order-1"), eq("1"), eq(Duration.ofSeconds(5)))).thenReturn(true);
        when(joinPoint.proceed()).thenThrow(new IllegalStateException("boom"));

        assertThatThrownBy(() -> aspect.around(joinPoint, annotation()))
                .isInstanceOf(IllegalStateException.class);
        verify(redisService).delete("idempotent:order-1");
    }

    private Idempotent annotation() throws NoSuchMethodException {
        return Target.class.getMethod("submit", String.class).getAnnotation(Idempotent.class);
    }

    private ProceedingJoinPoint mockJoinPoint() {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getParameterNames()).thenReturn(new String[]{"orderNo"});
        when(joinPoint.getArgs()).thenReturn(new Object[]{"order-1"});
        return joinPoint;
    }

    static class Target {

        @Idempotent(key = "#orderNo", expire = 5, timeUnit = TimeUnit.SECONDS)
        public String submit(String orderNo) {
            return "ok";
        }
    }
}
