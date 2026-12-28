package com.cloudpilot.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关鉴权配置
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.gateway.auth")
public class GatewayAuthProperties {

    /**
     * 免登录白名单，支持 Ant 风格路径
     */
    private List<String> whitelist = new ArrayList<>(List.of(
            "/api/auth/login",
            "/api/auth/refresh",
            "/actuator/**",
            "/error",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/api/*/v3/api-docs/**"
    ));
}
