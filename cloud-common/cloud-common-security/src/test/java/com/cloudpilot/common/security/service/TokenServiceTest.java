package com.cloudpilot.common.security.service;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.jwt.JwtProperties;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.model.TokenPair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TokenServiceTest {

    private final RedisService redisService = mock(RedisService.class);
    private JwtProperties jwtProperties;
    private JwtUtils jwtUtils;
    private TokenService tokenService;
    private LoginUser loginUser;

    @BeforeEach
    void setUp() {
        jwtProperties = new JwtProperties();
        jwtProperties.setSecret("unit-test-jwt-secret-key-at-least-32-characters");
        jwtProperties.setIssuer("cloud-pilot-test");
        jwtProperties.setAccessTokenTtl(Duration.ofMinutes(30));
        jwtProperties.setRefreshTokenTtl(Duration.ofDays(7));
        jwtUtils = new JwtUtils(jwtProperties);
        tokenService = new TokenService(jwtUtils, jwtProperties, redisService);
        loginUser = LoginUser.builder()
                .userId("1")
                .account("admin")
                .userName("管理员")
                .permissions(Set.of("user:save"))
                .build();
    }

    @Test
    void shouldCreateTokenAndStoreInRedis() {
        TokenPair pair = tokenService.createToken(loginUser);

        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(pair.accessToken()));
        assertThat(deviceFingerprint).isNotBlank();
        assertThat(pair.refreshToken()).isNotBlank();
        assertThat(pair.expiresIn()).isEqualTo(Duration.ofMinutes(30).toSeconds());
        verify(redisService).set("cloudpilot:auth:access:1:" + deviceFingerprint, pair.accessToken(),
                jwtProperties.getAccessTokenTtl());
        verify(redisService).set("cloudpilot:auth:refresh:1:" + deviceFingerprint, pair.refreshToken(),
                jwtProperties.getRefreshTokenTtl());
        ArgumentCaptor<LoginUser> loginUserCaptor = ArgumentCaptor.forClass(LoginUser.class);
        verify(redisService).set(eq("cloudpilot:auth:login:1:" + deviceFingerprint), loginUserCaptor.capture(),
                eq(jwtProperties.getRefreshTokenTtl()));
        assertThat(loginUserCaptor.getValue().getDeviceFingerprint()).isEqualTo(deviceFingerprint);
    }

    @Test
    void shouldKeepOldTokenValidAfterNewLogin() {
        TokenPair first = tokenService.createToken(loginUser);
        String firstDevice = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(first.accessToken()));
        TokenPair second = tokenService.createToken(loginUser);
        String secondDevice = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(second.accessToken()));

        assertThat(secondDevice).isNotEqualTo(firstDevice);
        LoginUser firstLoginUser = LoginUser.builder().userId("1").deviceFingerprint(firstDevice).build();
        LoginUser secondLoginUser = LoginUser.builder().userId("1").deviceFingerprint(secondDevice).build();
        when(redisService.get("cloudpilot:auth:access:1:" + firstDevice, String.class)).thenReturn(first.accessToken());
        when(redisService.get("cloudpilot:auth:login:1:" + firstDevice, LoginUser.class)).thenReturn(firstLoginUser);
        when(redisService.get("cloudpilot:auth:access:1:" + secondDevice, String.class)).thenReturn(second.accessToken());
        when(redisService.get("cloudpilot:auth:login:1:" + secondDevice, LoginUser.class)).thenReturn(secondLoginUser);

        assertThat(tokenService.verifyAccessToken(first.accessToken())).isEqualTo(firstLoginUser);
        assertThat(tokenService.verifyAccessToken(second.accessToken())).isEqualTo(secondLoginUser);
    }

    @Test
    void shouldVerifyAccessToken() {
        TokenPair pair = tokenService.createToken(loginUser);
        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(pair.accessToken()));
        when(redisService.get("cloudpilot:auth:access:1:" + deviceFingerprint, String.class))
                .thenReturn(pair.accessToken());
        when(redisService.get("cloudpilot:auth:login:1:" + deviceFingerprint, LoginUser.class))
                .thenReturn(loginUser);

        LoginUser result = tokenService.verifyAccessToken(pair.accessToken());

        assertThat(result).isEqualTo(loginUser);
    }

    @Test
    void shouldRejectWhenAccessTokenNotMatchRedis() {
        TokenPair pair = tokenService.createToken(loginUser);
        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(pair.accessToken()));
        when(redisService.get("cloudpilot:auth:access:1:" + deviceFingerprint, String.class))
                .thenReturn("another-token");

        BusinessException ex = catchThrowableOfType(
                () -> tokenService.verifyAccessToken(pair.accessToken()), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.UN_KNOWN_SESSION_ERROR.getCode());
    }

    @Test
    void shouldRefreshTokenAndRotateInSameDevice() {
        TokenPair pair = tokenService.createToken(loginUser);
        String deviceFingerprint = jwtUtils.getDeviceFingerprint(jwtUtils.verifyAccessToken(pair.accessToken()));
        when(redisService.get("cloudpilot:auth:refresh:1:" + deviceFingerprint, String.class))
                .thenReturn(pair.refreshToken());
        when(redisService.get("cloudpilot:auth:login:1:" + deviceFingerprint, LoginUser.class))
                .thenReturn(loginUser);

        TokenPair refreshed = tokenService.refresh(pair.refreshToken());

        DecodedJWT refreshedJwt = jwtUtils.verifyAccessToken(refreshed.accessToken());
        assertThat(jwtUtils.getDeviceFingerprint(refreshedJwt)).isEqualTo(deviceFingerprint);
        assertThat(refreshed.accessToken()).isNotEqualTo(pair.accessToken());
        verify(redisService).set("cloudpilot:auth:access:1:" + deviceFingerprint, refreshed.accessToken(),
                jwtProperties.getAccessTokenTtl());
        verify(redisService).set("cloudpilot:auth:refresh:1:" + deviceFingerprint, refreshed.refreshToken(),
                jwtProperties.getRefreshTokenTtl());
    }

    @Test
    void shouldLoadLoginUserBySessionKeys() {
        LoginUser sessionUser = LoginUser.builder().userId("1").deviceFingerprint("device-1").build();
        when(redisService.get("cloudpilot:auth:login:1:device-1", LoginUser.class)).thenReturn(sessionUser);

        assertThat(tokenService.loadLoginUser("1", "device-1")).isEqualTo(sessionUser);
        assertThat(tokenService.loadLoginUser("1", " ")).isNull();
    }

    @Test
    void shouldRejectBlankAccessToken() {
        BusinessException ex = catchThrowableOfType(
                () -> tokenService.verifyAccessToken(" "), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.NOT_LOGIN_ERROR.getCode());
    }

    @Test
    void shouldLogoutCurrentDevice() {
        tokenService.logout("1", "device-1");

        verify(redisService).delete("cloudpilot:auth:access:1:device-1");
        verify(redisService).delete("cloudpilot:auth:refresh:1:device-1");
        verify(redisService).delete("cloudpilot:auth:login:1:device-1");
    }
}
