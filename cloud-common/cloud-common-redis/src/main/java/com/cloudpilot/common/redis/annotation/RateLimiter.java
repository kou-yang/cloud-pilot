package com.cloudpilot.common.redis.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 限流注解（基于 Redis 滑动窗口 Lua 脚本）
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

    /**
     * key 前缀，默认取“方法全限定名:”
     */
    String prefixKey() default "";

    /**
     * 滑动窗口大小，默认10
     */
    long time() default 10L;

    /**
     * 时间单位，默认秒
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;

    /**
     * 窗口时间内允许最大访问次数，默认5次
     */
    int count() default 5;

    /**
     * 频控对象，默认 IP
     */
    Target target() default Target.IP;

    /**
     * SpEL 表达式，target = EL 时必填，支持 #参数名、#args[0]
     */
    String spEl() default "";

    enum Target {
        IP,
        UID,
        EL
    }
}
