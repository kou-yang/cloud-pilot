package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.context.UserContext;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.redis.annotation.RateLimiter;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class RateLimiterAspectTest {

    private final StringRedisTemplate stringRedisTemplate = mock(StringRedisTemplate.class);
    @SuppressWarnings("unchecked")
    private final ObjectProvider<UserContext> userContextProvider = mock(ObjectProvider.class);
    private final RateLimiterAspect aspect = new RateLimiterAspect(stringRedisTemplate, userContextProvider);

    @Test
    void shouldPassWhenLuaReturnsAllowed() throws Exception {
        JoinPoint joinPoint = mockJoinPoint("limited");
        when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(1L);

        assertThatCode(() -> aspect.before(joinPoint, annotation("limited"))).doesNotThrowAnyException();
    }

    @Test
    void shouldThrowWhenLuaReturnsNotAllowed() throws Exception {
        JoinPoint joinPoint = mockJoinPoint("limited");
        when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(-1L);

        assertThatThrownBy(() -> aspect.before(joinPoint, annotation("limited")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldUseUserIdFromUserContextForUidTarget() throws Exception {
        UserContext userContext = mock(UserContext.class);
        when(userContext.getUserId()).thenReturn("u-1");
        when(userContextProvider.getIfAvailable()).thenReturn(userContext);
        when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(1L);
        JoinPoint joinPoint = mockJoinPoint("uidLimited");

        aspect.before(joinPoint, annotation("uidLimited"));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<String>> keys = ArgumentCaptor.forClass(List.class);
        verify(stringRedisTemplate).execute(any(RedisScript.class), keys.capture(), any(Object[].class));
        assertThat(keys.getValue().get(0)).endsWith(":u-1");
    }

    @Test
    void shouldUseTrustedClientIpHeaderInsteadOfForwardedFor() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.CLIENT_IP, "10.0.0.8");
        request.addHeader("X-Forwarded-For", "6.6.6.6");
        request.addHeader("X-Real-IP", "7.7.7.7");
        request.setRemoteAddr("172.17.0.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        try {
            when(stringRedisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class))).thenReturn(1L);
            JoinPoint joinPoint = mockJoinPoint("limited");

            aspect.before(joinPoint, annotation("limited"));

            @SuppressWarnings("unchecked")
            ArgumentCaptor<List<String>> keys = ArgumentCaptor.forClass(List.class);
            verify(stringRedisTemplate).execute(any(RedisScript.class), keys.capture(), any(Object[].class));
            assertThat(keys.getValue().get(0)).endsWith(":10.0.0.8");
        } finally {
            RequestContextHolder.resetRequestAttributes();
        }
    }

    private RateLimiter annotation(String methodName) throws NoSuchMethodException {
        return Target.class.getMethod(methodName).getAnnotation(RateLimiter.class);
    }

    private JoinPoint mockJoinPoint(String methodName) throws NoSuchMethodException {
        JoinPoint joinPoint = mock(JoinPoint.class);
        MethodSignature signature = mock(MethodSignature.class);
        Method method = Target.class.getMethod(methodName);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getMethod()).thenReturn(method);
        return joinPoint;
    }

    static class Target {

        @RateLimiter(time = 10, count = 2, target = RateLimiter.Target.IP)
        public String limited() {
            return "ok";
        }

        @RateLimiter(time = 10, count = 2, target = RateLimiter.Target.UID)
        public String uidLimited() {
            return "ok";
        }
    }
}
