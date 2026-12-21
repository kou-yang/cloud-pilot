package com.cloudpilot.common.base.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 内部服务调用配置
 */
@Data
@ConfigurationProperties(prefix = "internal")
public class InternalProperties {

    /**
     * 内部调用凭证，生产环境通过环境变量 INTERNAL_SECRET 或 Nacos 覆盖
     */
    private String secret = "cloudpilot-internal-secret-change-me";
}
