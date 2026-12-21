package com.cloudpilot.common.redis.aspect;

import com.cloudpilot.common.base.constant.RequestAttributeConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.redis.annotation.RateLimiter;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;

/**
 * 限流切面（滑动窗口 Lua 脚本）
 */
@Slf4j
@Aspect
@Order(-100)
@RequiredArgsConstructor
public class RateLimiterAspect {

    private static final DefaultRedisScript<Long> SLIDING_WINDOW_SCRIPT;

    static {
        SLIDING_WINDOW_SCRIPT = new DefaultRedisScript<>();
        SLIDING_WINDOW_SCRIPT.setLocation(new ClassPathResource("lua/rateLimiter.lua"));
        SLIDING_WINDOW_SCRIPT.setResultType(Long.class);
    }

    private final StringRedisTemplate stringRedisTemplate;

    @Before("@annotation(rateLimiter)")
    public void before(JoinPoint joinPoint, RateLimiter rateLimiter) {
        String key = buildKey(joinPoint, rateLimiter);
        String uuid = UUID.randomUUID().toString();
        String now = String.valueOf(System.currentTimeMillis());
        long millis = rateLimiter.timeUnit().toMillis(rateLimiter.time());
        long seconds = rateLimiter.timeUnit().toSeconds(rateLimiter.time());
        int count = rateLimiter.count();
        Long result = stringRedisTemplate.execute(
                SLIDING_WINDOW_SCRIPT,
                Arrays.asList(key, uuid, now),
                String.valueOf(millis), String.valueOf(seconds), String.valueOf(count)
        );
        // Lua 脚本超限返回 -1
        if (Objects.isNull(result) || result.intValue() == -1) {
            throw new BusinessException(CommonErrorEnum.VISIT_FREQUENTLY_ERROR);
        }
    }

    private String buildKey(JoinPoint joinPoint, RateLimiter rateLimiter) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        String prefix = StringUtils.isBlank(rateLimiter.prefixKey())
                ? method.getDeclaringClass().getName() + "#" + method.getName() + ":"
                : rateLimiter.prefixKey() + ":";
        return switch (rateLimiter.target()) {
            case IP -> prefix + resolveIp();
            case UID -> prefix + resolveUserId();
            case EL -> prefix + KeyExpressionResolver.resolve(rateLimiter.spEl(), joinPoint);
        };
    }

    private String resolveIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "unknown";
        }
        HttpServletRequest request = attributes.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.isNotBlank(realIp)) {
            return realIp.trim();
        }
        return StringUtils.defaultIfBlank(request.getRemoteAddr(), "unknown");
    }

    private String resolveUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return "anonymous";
        }
        Object userId = attributes.getRequest().getAttribute(RequestAttributeConstants.USER_ID);
        return userId == null ? "anonymous" : String.valueOf(userId);
    }
}
