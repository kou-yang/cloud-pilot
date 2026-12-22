package com.cloudpilot.common.data.context;

import com.cloudpilot.common.data.annotation.DataScope;

/**
 * 数据权限上下文，保存当前线程正在执行的数据权限注解
 */
public class DataScopeContext {

    private static final ThreadLocal<DataScope> CONTEXT = new ThreadLocal<>();

    public static void set(DataScope dataScope) {
        CONTEXT.set(dataScope);
    }

    public static DataScope get() {
        return CONTEXT.get();
    }

    public static void clear() {
        CONTEXT.remove();
    }
}
