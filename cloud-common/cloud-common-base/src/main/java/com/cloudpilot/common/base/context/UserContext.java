package com.cloudpilot.common.base.context;

/**
 * 当前登录用户上下文接口
 */
public interface UserContext {

    /**
     * 当前登录用户 ID
     */
    String getUserId();

    /**
     * 当前登录用户名
     */
    String getUserName();
}
