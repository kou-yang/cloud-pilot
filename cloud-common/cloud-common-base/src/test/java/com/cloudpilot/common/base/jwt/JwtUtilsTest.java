package com.cloudpilot.common.base.jwt;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtUtilsTest {

    private final JwtProperties properties = createProperties();
    private final JwtUtils jwtUtils = new JwtUtils(properties);

    @Test
    void shouldCreateAndVerifyAccessToken() {
        String token = jwtUtils.createAccessToken("1", "device-1");

        DecodedJWT jwt = jwtUtils.verifyAccessToken(token);

        assertThat(jwtUtils.getUserId(jwt)).isEqualTo("1");
        assertThat(jwtUtils.getDeviceFingerprint(jwt)).isEqualTo("device-1");
        assertThat(jwt.getIssuer()).isEqualTo("cloud-pilot-test");
        assertThat(jwt.getClaim(JwtConstants.CLAIM_TOKEN_TYPE).asString()).isEqualTo("access");
        assertThat(jwt.getExpiresAt()).isNotNull();
        assertThat(jwt.getId()).isNotBlank();
    }

    @Test
    void shouldRejectRefreshTokenWhenVerifyingAccessToken() {
        String refreshToken = jwtUtils.createRefreshToken("1", "device-1");

        assertThatThrownBy(() -> jwtUtils.verifyAccessToken(refreshToken))
                .isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void shouldRejectBlankToken() {
        assertThatThrownBy(() -> jwtUtils.verifyAccessToken(" "))
                .isInstanceOf(JWTVerificationException.class);
    }

    @Test
    void shouldRejectExpiredToken() {
        JwtProperties expiredProperties = createProperties();
        expiredProperties.setAccessTokenTtl(Duration.ofSeconds(-10));
        JwtUtils expiredJwtUtils = new JwtUtils(expiredProperties);

        String token = expiredJwtUtils.createAccessToken("1", "device-1");

        assertThatThrownBy(() -> expiredJwtUtils.verifyAccessToken(token))
                .isInstanceOf(JWTVerificationException.class);
    }

    private JwtProperties createProperties() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret("unit-test-jwt-secret-key-at-least-32-characters");
        jwtProperties.setIssuer("cloud-pilot-test");
        jwtProperties.setAccessTokenTtl(Duration.ofMinutes(30));
        jwtProperties.setRefreshTokenTtl(Duration.ofDays(7));
        return jwtProperties;
    }
}
