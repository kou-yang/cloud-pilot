package com.cloudpilot.common.base.jwt;

/**
 * JWT 令牌类型
 */
public enum JwtTokenType {

    ACCESS("access"),

    REFRESH("refresh");

    private final String value;

    JwtTokenType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
