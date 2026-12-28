package com.cloudpilot.common.base.constant;

/**
 * 认证相关 Redis key
 */
public final class AuthRedisKeys {

    public static final String ACCESS_TOKEN_PREFIX = "cloudpilot:auth:access:";
    public static final String REFRESH_TOKEN_PREFIX = "cloudpilot:auth:refresh:";
    public static final String LOGIN_USER_PREFIX = "cloudpilot:auth:login:";
    public static final String LOGIN_FAIL_PREFIX = "cloudpilot:auth:login-fail:";
    public static final String LOGIN_LOCK_PREFIX = "cloudpilot:auth:login-lock:";

    private AuthRedisKeys() {
    }

    public static String accessToken(String userId, String deviceFingerprint) {
        return ACCESS_TOKEN_PREFIX + userId + ":" + deviceFingerprint;
    }

    public static String refreshToken(String userId, String deviceFingerprint) {
        return REFRESH_TOKEN_PREFIX + userId + ":" + deviceFingerprint;
    }

    public static String loginUser(String userId, String deviceFingerprint) {
        return LOGIN_USER_PREFIX + userId + ":" + deviceFingerprint;
    }

    public static String loginFail(String account) {
        return LOGIN_FAIL_PREFIX + account;
    }

    public static String loginLock(String account) {
        return LOGIN_LOCK_PREFIX + account;
    }
}
