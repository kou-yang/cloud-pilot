package com.cloudpilot.common.security.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.jwt.JwtProperties;
import com.cloudpilot.common.base.jwt.JwtTokenType;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.model.TokenPair;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.UUID;

/**
 * 令牌服务：负责访问令牌与刷新令牌的签发、校验、续期与注销
 *
 * <p>每次登录生成独立的设备指纹（暂用随机 UUID 模拟），不同设备指纹对应不同会话，
 * 新登录不会影响旧 token，旧 token 在过期前仍然有效。</p>
 */
@RequiredArgsConstructor
public class TokenService {

    private enum AuthRedisKey {
        ACCESS_TOKEN("cloudpilot:auth:access:"),
        REFRESH_TOKEN("cloudpilot:auth:refresh:"),
        LOGIN_USER("cloudpilot:auth:login:");

        private final String prefix;

        AuthRedisKey(String prefix) {
            this.prefix = prefix;
        }

        String key(String userId, String deviceFingerprint) {
            return prefix + userId + ":" + deviceFingerprint;
        }
    }

    private final JwtUtils jwtUtils;
    private final JwtProperties jwtProperties;
    private final RedisService redisService;

    /**
     * 创建访问令牌和刷新令牌并写入 Redis，每次调用生成新的设备指纹
     */
    public TokenPair createToken(LoginUser loginUser) {
        if (loginUser == null || StringUtils.isBlank(loginUser.getUserId())) {
            throw new IllegalArgumentException("用户信息不能为空");
        }
        // 暂不实现真实设备指纹采集，使用随机 UUID 模拟
        return createToken(loginUser, UUID.randomUUID().toString());
    }

    /**
     * 校验访问令牌，返回当前登录用户信息
     */
    public LoginUser verifyAccessToken(String accessToken) {
        if (StringUtils.isBlank(accessToken)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        DecodedJWT jwt = verifyToken(accessToken, JwtTokenType.ACCESS);
        String userId = jwtUtils.getUserId(jwt);
        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwt);
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            throw new BusinessException(CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
        String storedAccessToken = redisService.get(
                AuthRedisKey.ACCESS_TOKEN.key(userId, deviceFingerprint), String.class);
        if (!StringUtils.equals(accessToken, storedAccessToken)) {
            throw new BusinessException(CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
        LoginUser loginUser = redisService.get(
                AuthRedisKey.LOGIN_USER.key(userId, deviceFingerprint), LoginUser.class);
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        return loginUser;
    }

    /**
     * 刷新令牌，在同一设备指纹内轮换访问令牌和刷新令牌
     */
    public TokenPair refresh(String refreshToken) {
        if (StringUtils.isBlank(refreshToken)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        DecodedJWT jwt = verifyToken(refreshToken, JwtTokenType.REFRESH);
        String userId = jwtUtils.getUserId(jwt);
        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwt);
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            throw new BusinessException(CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
        String storedRefreshToken = redisService.get(
                AuthRedisKey.REFRESH_TOKEN.key(userId, deviceFingerprint), String.class);
        if (StringUtils.isBlank(storedRefreshToken)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        if (!StringUtils.equals(refreshToken, storedRefreshToken)) {
            throw new BusinessException(CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
        LoginUser loginUser = redisService.get(
                AuthRedisKey.LOGIN_USER.key(userId, deviceFingerprint), LoginUser.class);
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        // 同一设备指纹内轮换令牌，不影响该用户的其他设备会话
        return createToken(loginUser, deviceFingerprint);
    }

    /**
     * 注销指定设备指纹的登录状态
     */
    public void logout(String userId, String deviceFingerprint) {
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            return;
        }
        redisService.delete(AuthRedisKey.ACCESS_TOKEN.key(userId, deviceFingerprint));
        redisService.delete(AuthRedisKey.REFRESH_TOKEN.key(userId, deviceFingerprint));
        redisService.delete(AuthRedisKey.LOGIN_USER.key(userId, deviceFingerprint));
    }

    private TokenPair createToken(LoginUser loginUser, String deviceFingerprint) {
        String userId = loginUser.getUserId();
        String accessToken = jwtUtils.createAccessToken(userId, deviceFingerprint);
        String refreshToken = jwtUtils.createRefreshToken(userId, deviceFingerprint);
        LoginUser sessionUser = withDeviceFingerprint(loginUser, deviceFingerprint);
        redisService.set(AuthRedisKey.ACCESS_TOKEN.key(userId, deviceFingerprint), accessToken,
                jwtProperties.getAccessTokenTtl());
        redisService.set(AuthRedisKey.REFRESH_TOKEN.key(userId, deviceFingerprint), refreshToken,
                jwtProperties.getRefreshTokenTtl());
        redisService.set(AuthRedisKey.LOGIN_USER.key(userId, deviceFingerprint), sessionUser,
                jwtProperties.getRefreshTokenTtl());
        return new TokenPair(accessToken, refreshToken, jwtProperties.getAccessTokenTtl().toSeconds());
    }

    private LoginUser withDeviceFingerprint(LoginUser loginUser, String deviceFingerprint) {
        return LoginUser.builder()
                .userId(loginUser.getUserId())
                .account(loginUser.getAccount())
                .userName(loginUser.getUserName())
                .deviceFingerprint(deviceFingerprint)
                .roles(loginUser.getRoles())
                .permissions(loginUser.getPermissions())
                .build();
    }

    private DecodedJWT verifyToken(String token, JwtTokenType tokenType) {
        try {
            return jwtUtils.verify(token, tokenType);
        } catch (JWTVerificationException e) {
            throw new BusinessException(CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
    }
}
