package com.cloudpilot.common.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全配置
 */
@Data
@ConfigurationProperties(prefix = "security")
public class SecurityProperties {

    private static final List<String> DEFAULT_PERMIT_URLS = List.of(
            "/actuator/**",
            "/error",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/favicon.ico"
    );

    /**
     * 免登录放行路径
     */
    private List<String> permitUrls = new ArrayList<>(DEFAULT_PERMIT_URLS);
}
