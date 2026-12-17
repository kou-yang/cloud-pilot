package com.cloudpilot.common.security.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口权限校验注解，支持 SpEL 表达式
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface PreAuth {

    /**
     * SpEL 表达式，如 hasPermission('user:save')
     */
    String value();

    /**
     * 校验失败提示
     */
    String message() default "";
}
