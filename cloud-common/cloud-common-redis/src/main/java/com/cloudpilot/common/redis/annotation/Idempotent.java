package com.cloudpilot.common.redis.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * 接口幂等注解，防止重复提交
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {

    /**
     * 幂等 key 的 SpEL 表达式，必填，如 #request.orderNo、#args[0]
     */
    String key();

    /**
     * key 前缀，默认 idempotent:
     */
    String prefix() default "idempotent:";

    /**
     * 过期时间，默认5
     */
    long expire() default 5;

    /**
     * 时间单位，默认分钟
     */
    TimeUnit timeUnit() default TimeUnit.MINUTES;

    /**
     * 重复提交时的提示消息
     */
    String message() default "请勿重复提交";
}
