package com.cloudpilot.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;

/**
 * 网关限流配置
 */
@Configuration
public class RateLimiterConfig {

    /**
     * 按客户端 IP 限流：取 TCP 连接对端地址，避免伪造 X-Forwarded-For 绕过限流
     */
    @Bean
    public KeyResolver remoteAddrKeyResolver() {
        return exchange -> {
            InetSocketAddress address = exchange.getRequest().getRemoteAddress();
            String ip = address != null && address.getAddress() != null
                    ? address.getAddress().getHostAddress()
                    : "unknown";
            return Mono.just(ip);
        };
    }
}
