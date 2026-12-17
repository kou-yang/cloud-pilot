package com.cloudpilot.common.security.constant;

/**
 * 认证相关 Redis key
 */
public enum AuthRedisKey {

    ACCESS_TOKEN("cloudpilot:auth:access:"),

    REFRESH_TOKEN("cloudpilot:auth:refresh:"),

    LOGIN_USER("cloudpilot:auth:login:");

    private final String prefix;

    AuthRedisKey(String prefix) {
        this.prefix = prefix;
    }

    public String key(String userId, String deviceFingerprint) {
        return prefix + userId + ":" + deviceFingerprint;
    }
}
