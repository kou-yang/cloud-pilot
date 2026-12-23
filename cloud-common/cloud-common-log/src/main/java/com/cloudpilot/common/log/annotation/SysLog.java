package com.cloudpilot.common.log.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解：标注在 Controller 方法上，自动记录操作日志并异步上报到 cloud-system 入库
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface SysLog {

    /**
     * 模块名称
     */
    String module() default "";

    /**
     * 操作描述
     */
    String operation() default "";
}
