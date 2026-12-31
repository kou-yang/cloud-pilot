package com.cloudpilot.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

/**
 * 网关限流配置
 */
@Configuration
public class RateLimiterConfig {

    /**
     * 按客户端 IP 限流：复用 {@link ClientIpResolver} 的解析结果，与注入下游的 X-Client-IP 保持一致。
     * 默认取 TCP 连接对端地址，避免伪造 X-Forwarded-For 绕过限流
     */
    @Bean
    public KeyResolver remoteAddrKeyResolver(ClientIpResolver clientIpResolver) {
        return exchange -> Mono.just(clientIpResolver.resolve(exchange));
    }
}
