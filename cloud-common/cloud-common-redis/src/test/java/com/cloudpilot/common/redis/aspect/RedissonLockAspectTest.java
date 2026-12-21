package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.redis.annotation.RedissonLock;
import com.cloudpilot.common.redis.service.RedissonLockService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RedissonLockAspectTest {

    private final RedissonLockService lockService = mock(RedissonLockService.class);
    private final RedissonLockAspect aspect = new RedissonLockAspect(lockService);

    @Test
    void shouldDelegateWithResolvedKey() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        doReturn("ok").when(lockService)
                .executeWithLockThrows(anyString(), anyInt(), any(TimeUnit.class), any());

        Object result = aspect.around(joinPoint, annotation());

        assertThat(result).isEqualTo("ok");
        verify(lockService).executeWithLockThrows(
                eq(Target.class.getName() + "#locked:order-1"), eq(-1), eq(TimeUnit.SECONDS), any());
    }

    private RedissonLock annotation() throws NoSuchMethodException {
        return Target.class.getMethod("locked", String.class).getAnnotation(RedissonLock.class);
    }

    private ProceedingJoinPoint mockJoinPoint() {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(Target.method());
        when(signature.getParameterNames()).thenReturn(new String[]{"orderNo"});
        when(joinPoint.getArgs()).thenReturn(new Object[]{"order-1"});
        return joinPoint;
    }

    static class Target {

        @RedissonLock(key = "#orderNo")
        public String locked(String orderNo) {
            return "ok";
        }

        static java.lang.reflect.Method method() {
            try {
                return Target.class.getMethod("locked", String.class);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
