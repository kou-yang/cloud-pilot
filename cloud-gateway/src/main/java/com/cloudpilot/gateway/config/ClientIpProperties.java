package com.cloudpilot.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关客户端 IP 解析配置
 */
@Data
@ConfigurationProperties(prefix = "cloudpilot.gateway.client-ip")
public class ClientIpProperties {

    /**
     * 受信代理地址正则列表，匹配 TCP 对端地址（如 127\.0\.0\.1、10\..*、192\.168\.\d+\.\d+）。
     *
     * <p>为空表示不信任任何代理：直接使用 TCP 对端地址，忽略请求中的 X-Forwarded-For。
     * 网关部署在 Nginx 等代理后面时，把代理地址配置进来，才会从 X-Forwarded-For 右侧向左解析第一个非受信地址。</p>
     */
    private List<String> trustedProxies = new ArrayList<>();
}
