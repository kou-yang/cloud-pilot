package com.cloudpilot.common.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 内部服务调用配置
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.internal")
public class InternalProperties {

    public static final String DEFAULT_SECRET = "cloudpilot-internal-secret-change-me";

    /**
     * 内部调用凭证，未配置时使用默认值，生产环境通过环境变量 INTERNAL_SECRET 或 Nacos 覆盖
     */
    private String secret = DEFAULT_SECRET;
}
