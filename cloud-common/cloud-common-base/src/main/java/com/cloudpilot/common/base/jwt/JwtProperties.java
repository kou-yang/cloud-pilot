package com.cloudpilot.common.base.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 配置
 *
 * <p>生产环境请通过环境变量 SECURITY_JWT_SECRET 或配置中心覆盖默认密钥。</p>
 */
@Data
@ConfigurationProperties(prefix = "security.jwt")
public class JwtProperties {

    private String secret = "cloud-pilot-default-jwt-secret-please-change-in-production";

    private String issuer = "cloud-pilot";

    private Duration accessTokenTtl = Duration.ofMinutes(30);

    private Duration refreshTokenTtl = Duration.ofDays(7);
}
