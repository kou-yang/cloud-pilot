package com.cloudpilot.common.security.context;

import com.cloudpilot.common.security.model.LoginUser;

/**
 * 当前登录用户上下文
 */
public final class UserHolder {

    private static final ThreadLocal<LoginUser> THREAD_LOCAL = new ThreadLocal<>();

    private UserHolder() {
    }

    public static void set(LoginUser loginUser) {
        THREAD_LOCAL.set(loginUser);
    }

    public static LoginUser get() {
        return THREAD_LOCAL.get();
    }

    public static void remove() {
        THREAD_LOCAL.remove();
    }

    public static String getUserId() {
        LoginUser user = get();
        return user == null ? null : user.getUserId();
    }

    public static String getUserName() {
        LoginUser user = get();
        return user == null ? null : user.getUserName();
    }
}
