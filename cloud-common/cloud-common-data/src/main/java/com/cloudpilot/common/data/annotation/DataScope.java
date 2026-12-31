package com.cloudpilot.common.data.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据权限注解，支持标注在 Mapper 接口（或其方法）或 Service 方法上
 *
 * <p>标在 Mapper 接口上时对该接口所有方法生效，Mapper 方法上的注解优先于接口上的注解；
 * 标在 Service 方法上时由切面写入线程上下文，适用于直接使用 MyBatis-Plus 通用 CRUD 的场景，
 * Mapper 上已标注时以 Mapper 注解为准。</p>
 *
 * <p>使用前需提供 {@link com.cloudpilot.common.data.provider.DataScopeProvider} 实现类并交由 Spring 管理。</p>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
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
