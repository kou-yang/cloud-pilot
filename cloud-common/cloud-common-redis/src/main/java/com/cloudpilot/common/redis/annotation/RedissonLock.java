package com.cloudpilot.common.redis.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * Redisson 分布式锁注解
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RedissonLock {

    /**
     * key 前缀，默认取“方法全限定名”
     */
    String prefixKey() default "";

    /**
     * 锁 key 的 SpEL 表达式，为空时直接使用 prefixKey
     */
    String key() default "";

    /**
     * 等待锁的时间，默认 -1（不等待，直接失败）
     */
    int waitTime() default -1;

    /**
     * 时间单位，默认秒
     */
    TimeUnit timeUnit() default TimeUnit.SECONDS;
}
