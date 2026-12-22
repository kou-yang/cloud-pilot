package com.cloudpilot.common.data.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解，在需要数据权限控制的方法上使用
 *
 * <p>使用前需提供 {@link com.cloudpilot.common.data.provider.DataScopeProvider} 实现类并交由 Spring 管理。</p>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DataScope {

    /**
     * 表名称
     */
    String tableName() default "";

    /**
     * 部门id字段名称
     */
    String departField() default "depart_id";

    /**
     * 用户id字段名称
     */
    String userField() default "create_by";
}
