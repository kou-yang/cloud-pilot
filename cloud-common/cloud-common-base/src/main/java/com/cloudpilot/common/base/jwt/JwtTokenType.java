package com.cloudpilot.common.base.jwt;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * JWT 令牌类型
 */
@Getter
@AllArgsConstructor
public enum JwtTokenType {

    ACCESS("access"),

    REFRESH("refresh");

    private final String value;
}
