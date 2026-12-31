package com.cloudpilot.gateway.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.net.InetSocketAddress;
import java.util.List;
import java.util.regex.Pattern;

/**
 * 客户端 IP 解析器：网关唯一可信来源。
 *
 * <p>默认只取 TCP 对端地址，忽略请求头，防止伪造 X-Forwarded-For；仅当 TCP 对端命中
 * {@code cloudpilot.gateway.client-ip.trusted-proxies} 时，才从 X-Forwarded-For 右侧向左
 * 跳过受信代理，取第一个非受信地址作为客户端 IP（全链受信时回退为对端地址）。</p>
 */
@Component
public class ClientIpResolver {

    private static final String UNKNOWN = "unknown";
    private static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";
    private static final String HEADER_X_REAL_IP = "X-Real-IP";

    private final List<Pattern> trustedProxyPatterns;

    public ClientIpResolver(ClientIpProperties properties) {
        this.trustedProxyPatterns = properties.getTrustedProxies().stream()
                .filter(StringUtils::isNotBlank)
                .map(Pattern::compile)
                .toList();
    }

    public String resolve(ServerWebExchange exchange) {
        InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
        String peer = remoteAddress != null && remoteAddress.getAddress() != null
                ? remoteAddress.getAddress().getHostAddress()
                : null;
        if (StringUtils.isBlank(peer)) {
            return UNKNOWN;
        }
        if (trustedProxyPatterns.isEmpty() || !isTrusted(peer)) {
            return peer;
        }
        String fromForwarded = resolveFromForwardedFor(exchange);
        if (fromForwarded != null) {
            return fromForwarded;
        }
        String realIp = exchange.getRequest().getHeaders().getFirst(HEADER_X_REAL_IP);
        if (StringUtils.isNotBlank(realIp) && !UNKNOWN.equalsIgnoreCase(realIp.trim()) && !isTrusted(realIp.trim())) {
            return realIp.trim();
        }
        return peer;
    }

    /**
     * 从 X-Forwarded-For 右侧（最靠近网关的一跳）向左查找第一个非受信地址
     */
    private String resolveFromForwardedFor(ServerWebExchange exchange) {
        String forwarded = exchange.getRequest().getHeaders().getFirst(HEADER_X_FORWARDED_FOR);
        if (StringUtils.isBlank(forwarded)) {
            return null;
        }
        String[] chain = forwarded.split(",");
        for (int i = chain.length - 1; i >= 0; i--) {
            String candidate = chain[i].trim();
            if (StringUtils.isNotBlank(candidate) && !UNKNOWN.equalsIgnoreCase(candidate) && !isTrusted(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isTrusted(String address) {
        return trustedProxyPatterns.stream().anyMatch(pattern -> pattern.matcher(address).matches());
    }
}
