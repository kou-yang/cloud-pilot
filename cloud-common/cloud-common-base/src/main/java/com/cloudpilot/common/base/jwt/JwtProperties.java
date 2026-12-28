package com.cloudpilot.common.base.jwt;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * JWT 配置
 *
 * <p>配置项未配置时使用默认密钥，生产环境请通过环境变量 JWT_SECRET 或配置中心覆盖。</p>
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.security.jwt")
public class JwtProperties {

    public static final String DEFAULT_SECRET = "cloud-pilot-default-jwt-secret-please-change-in-production";

    private String secret = DEFAULT_SECRET;

    private String issuer = "cloud-pilot";

    private Duration accessTokenTtl = Duration.ofMinutes(30);

    private Duration refreshTokenTtl = Duration.ofDays(7);
}
