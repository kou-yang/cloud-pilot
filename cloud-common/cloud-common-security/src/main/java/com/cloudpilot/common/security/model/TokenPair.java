package com.cloudpilot.common.security.model;

import java.io.Serializable;

/**
 * 令牌对
 *
 * @param accessToken  访问令牌
 * @param refreshToken 刷新令牌
 * @param expiresIn    访问令牌有效期（秒）
 */
public record TokenPair(String accessToken, String refreshToken, long expiresIn) implements Serializable {
}
