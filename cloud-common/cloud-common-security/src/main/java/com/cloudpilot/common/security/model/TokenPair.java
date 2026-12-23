package com.cloudpilot.common.security.model;

import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * 令牌对
 */
@Schema(description = "令牌对")
public record TokenPair(
        @Schema(description = "访问令牌") String accessToken,
        @Schema(description = "刷新令牌") String refreshToken,
        @Schema(description = "访问令牌有效期（秒）") long expiresIn) implements Serializable {
}
