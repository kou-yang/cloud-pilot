package com.cloudpilot.common.data.provider;

import com.cloudpilot.common.base.context.SpringContextHolder;
import com.cloudpilot.common.base.context.UserContext;
import org.springframework.context.ApplicationContext;

import java.util.List;

/**
 * 数据权限提供者，业务服务实现后交由 Spring 管理
 */
public interface DataScopeProvider {

    /**
     * 获取当前用户数据权限列表
     */
    default List<String> getPermissions() {
        return List.of();
    }

    /**
     * 是否是超级管理员
     */
    default boolean isAdmin() {
        return false;
    }

    /**
     * 获取当前用户ID
     */
    default String getCurrentUserId() {
        ApplicationContext context = SpringContextHolder.getApplicationContext();
        if (context == null) {
            return null;
        }
        UserContext userContext = context.getBeanProvider(UserContext.class).getIfAvailable();
        return userContext == null ? null : userContext.getUserId();
    }

    /**
     * 获取用户部门
     */
    default List<String> getDepartIds() {
        return List.of();
    }

    /**
     * 获取用户部门及子部门
     */
    default List<String> getDepartIdsAndChildren() {
        return List.of();
    }
}
