package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.redis.annotation.RateLimiter;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RateLimiterAspectTest {

    private final StringRedisTemplate stringRedisTemplate = mock(StringRedisTemplate.class);
    private final RateLimiterAspect aspect = new RateLimiterAspect(stringRedisTemplate);

    @Test
    void shouldPassWhenLuaReturnsAllowed() throws Exception {
        JoinPoint joinPoint = mockJoinPoint();
        when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(1L);

        assertThatCode(() -> aspect.before(joinPoint, annotation())).doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenLuaReturnsNotAllowed() throws Exception {
        JoinPoint joinPoint = mockJoinPoint();
        when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(-1L);

        assertThatThrownBy(() -> aspect.before(joinPoint, annotation()))
                .isInstanceOf(BusinessException.class);
    }

    private RateLimiter annotation() throws NoSuchMethodException {
        return Target.class.getMethod("limited").getAnnotation(RateLimiter.class);
    }

    private JoinPoint mockJoinPoint() throws NoSuchMethodException {
        JoinPoint joinPoint = mock(JoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        Method method = Target.class.getMethod("limited");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(method);
        return joinPoint;
    }

    static class Target {

        @RateLimiter(time = 10, count = 2, target = RateLimiter.Target.IP)
        public String limited() {
            return "ok";
        }
    }
}
