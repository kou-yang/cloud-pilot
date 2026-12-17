package com.cloudpilot.common.security.constant;

import java.util.List;

/**
 * 安全相关常量
 */
public interface SecurityConstants {

    String AUTHORIZATION_HEADER = "Authorization";

    String BEARER_PREFIX = "Bearer ";

    List<String> DEFAULT_PERMIT_URLS = List.of(
            "/actuator/**",
            "/error",
            "/doc.html",
            "/webjars/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-resources/**",
            "/favicon.ico",
            // 内部服务调用接口，网关不对外暴露
            "/inner/**"
    );
}
