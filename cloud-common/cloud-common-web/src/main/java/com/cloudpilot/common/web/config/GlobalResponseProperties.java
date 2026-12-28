package com.cloudpilot.common.web.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 统一响应体开关配置（@ConfigurationProperties 在配置刷新时自动重新绑定）
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.global-response-switch")
public class GlobalResponseProperties {

    /**
     * 是否开启统一响应包装，默认关闭
     */
    private boolean enabled = false;
}
