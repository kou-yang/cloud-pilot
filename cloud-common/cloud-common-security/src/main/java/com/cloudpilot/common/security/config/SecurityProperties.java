package com.cloudpilot.common.security.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 安全配置
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.security")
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

    /**
     * 登录连续失败次数上限，达到后锁定账号
     */
    private int loginMaxFailCount = 5;

    /**
     * 登录失败次数统计窗口
     */
    private Duration loginFailWindow = Duration.ofMinutes(15);

    /**
     * 账号锁定时长
     */
    private Duration loginLockDuration = Duration.ofMinutes(15);
}
