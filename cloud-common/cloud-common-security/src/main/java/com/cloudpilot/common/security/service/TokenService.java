package com.cloudpilot.common.security.service;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.cloudpilot.common.base.constant.AuthRedisKeys;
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
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;
import java.util.UUID;

/**
 * 令牌服务：负责访问令牌与刷新令牌的签发、校验、续期与注销
 *
 * <p>每次登录生成独立的设备指纹（暂用随机 UUID 模拟），不同设备指纹对应不同会话，
 * 新登录不会影响旧 token，旧 token 在过期前仍然有效。</p>
 */
@RequiredArgsConstructor
public class TokenService {

    private final JwtUtils jwtUtils;
    private final JwtProperties jwtProperties;
    private final RedisService redisService;
    private final StringRedisTemplate stringRedisTemplate;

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
            throw new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR);
        }
        String storedAccessToken = stringRedisTemplate.opsForValue()
                .get(AuthRedisKeys.accessToken(userId, deviceFingerprint));
        if (!StringUtils.equals(accessToken, storedAccessToken)) {
            throw new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR);
        }
        LoginUser loginUser = loadLoginUser(userId, deviceFingerprint);
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        return loginUser;
    }

    /**
     * 根据用户标识加载登录用户信息，并按请求设备补充设备指纹；不存在时返回 null
     */
    public LoginUser loadLoginUser(String userId, String deviceFingerprint) {
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            return null;
        }
        LoginUser cached = redisService.get(AuthRedisKeys.loginUser(userId), LoginUser.class);
        return cached == null ? null : withDeviceFingerprint(cached, deviceFingerprint);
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
            throw new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR);
        }
        String storedRefreshToken = stringRedisTemplate.opsForValue()
                .get(AuthRedisKeys.refreshToken(userId, deviceFingerprint));
        if (StringUtils.isBlank(storedRefreshToken)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        if (!StringUtils.equals(refreshToken, storedRefreshToken)) {
            // 旧 refreshToken 被重放，判定为令牌重用，吊销该设备会话
            logout(userId, deviceFingerprint);
            throw new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR);
        }
        LoginUser loginUser = loadLoginUser(userId, deviceFingerprint);
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        // 同一设备指纹内轮换令牌，不影响该用户的其他设备会话
        return createToken(loginUser, deviceFingerprint);
    }

    /**
     * 注销指定设备指纹的登录状态（用户信息按用户维度共享，其他设备仍在使用时不删除）
     */
    public void logout(String userId, String deviceFingerprint) {
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            return;
        }
        stringRedisTemplate.delete(AuthRedisKeys.accessToken(userId, deviceFingerprint));
        stringRedisTemplate.delete(AuthRedisKeys.refreshToken(userId, deviceFingerprint));
    }

    /**
     * 注销用户全部设备的登录状态
     */
    public void logoutAll(String userId) {
        if (StringUtils.isBlank(userId)) {
            return;
        }
        List<String> prefixes = List.of(AuthRedisKeys.ACCESS_TOKEN_PREFIX, AuthRedisKeys.REFRESH_TOKEN_PREFIX);
        prefixes.forEach(prefix ->
                redisService.scan(prefix + userId + ":*", 100).forEach(redisService::delete));
        redisService.delete(AuthRedisKeys.loginUser(userId));
    }

    private TokenPair createToken(LoginUser loginUser, String deviceFingerprint) {
        String userId = loginUser.getUserId();
        String accessToken = jwtUtils.createAccessToken(userId, deviceFingerprint);
        String refreshToken = jwtUtils.createRefreshToken(userId, deviceFingerprint);
        stringRedisTemplate.opsForValue().set(AuthRedisKeys.accessToken(userId, deviceFingerprint), accessToken,
                jwtProperties.getAccessTokenTtl());
        stringRedisTemplate.opsForValue().set(AuthRedisKeys.refreshToken(userId, deviceFingerprint), refreshToken,
                jwtProperties.getRefreshTokenTtl());
        // 用户信息按用户维度共享一份，不包含设备指纹；设备维度只保存各自的 token
        redisService.set(AuthRedisKeys.loginUser(userId), withDeviceFingerprint(loginUser, null),
                jwtProperties.getRefreshTokenTtl());
        return new TokenPair(accessToken, refreshToken, jwtProperties.getAccessTokenTtl().toSeconds());
    }

    private LoginUser withDeviceFingerprint(LoginUser loginUser, String deviceFingerprint) {
        return LoginUser.builder()
                .userId(loginUser.getUserId())
                .account(loginUser.getAccount())
                .userName(loginUser.getUserName())
                .phone(loginUser.getPhone())
                .gender(loginUser.getGender())
                .avatar(loginUser.getAvatar())
                .type(loginUser.getType())
                .status(loginUser.getStatus())
                .deviceFingerprint(deviceFingerprint)
                .roles(loginUser.getRoles())
                .permissions(loginUser.getPermissions())
                .build();
    }

    private DecodedJWT verifyToken(String token, JwtTokenType tokenType) {
        try {
            return jwtUtils.verify(token, tokenType);
        } catch (JWTVerificationException e) {
            throw new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR);
        }
    }
}
