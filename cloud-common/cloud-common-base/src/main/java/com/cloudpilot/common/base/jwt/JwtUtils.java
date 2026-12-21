package com.cloudpilot.common.base.jwt;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 工具
 *
 * <p>令牌采用标准声明：sub（用户ID）、iss（签发者）、iat、exp、jti（唯一标识），
 * 并通过自定义声明 tokenType 区分访问令牌与刷新令牌，deviceFingerprint 标识设备指纹。</p>
 */
@RequiredArgsConstructor
public class JwtUtils {

    private static final String CLAIM_TOKEN_TYPE = "tokenType";
    private static final String CLAIM_DEVICE_FINGERPRINT = "deviceFingerprint";

    private final JwtProperties properties;

    public String createAccessToken(String userId, String deviceFingerprint) {
        return createToken(userId, deviceFingerprint, JwtTokenType.ACCESS, properties.getAccessTokenTtl());
    }

    public String createRefreshToken(String userId, String deviceFingerprint) {
        return createToken(userId, deviceFingerprint, JwtTokenType.REFRESH, properties.getRefreshTokenTtl());
    }

    public DecodedJWT verifyAccessToken(String token) {
        return verify(token, JwtTokenType.ACCESS);
    }

    public DecodedJWT verifyRefreshToken(String token) {
        return verify(token, JwtTokenType.REFRESH);
    }

    public DecodedJWT verify(String token, JwtTokenType expectedType) {
        if (StringUtils.isBlank(token)) {
            throw new JWTVerificationException("token 不能为空");
        }
        DecodedJWT jwt = JWT.require(Algorithm.HMAC256(properties.getSecret()))
                .withIssuer(properties.getIssuer())
                .build()
                .verify(token);
        String tokenType = jwt.getClaim(CLAIM_TOKEN_TYPE).asString();
        if (StringUtils.isBlank(tokenType) || !expectedType.getValue().equalsIgnoreCase(tokenType)) {
            throw new JWTVerificationException("token 类型不匹配");
        }
        return jwt;
    }

    public String getUserId(DecodedJWT jwt) {
        return jwt.getSubject();
    }

    public String getDeviceFingerprint(DecodedJWT jwt) {
        return jwt.getClaim(CLAIM_DEVICE_FINGERPRINT).asString();
    }

    public String getTokenId(DecodedJWT jwt) {
        return jwt.getId();
    }

    private String createToken(String userId, String deviceFingerprint, JwtTokenType tokenType, Duration ttl) {
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            throw new IllegalArgumentException("userId 和 deviceFingerprint 不能为空");
        }
        Instant now = Instant.now();
        JWTCreator.Builder builder = JWT.create()
                .withSubject(userId)
                .withIssuer(properties.getIssuer())
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(ttl)))
                .withJWTId(UUID.randomUUID().toString())
                .withClaim(CLAIM_TOKEN_TYPE, tokenType.getValue())
                .withClaim(CLAIM_DEVICE_FINGERPRINT, deviceFingerprint);
        return builder.sign(Algorithm.HMAC256(properties.getSecret()));
    }
}
