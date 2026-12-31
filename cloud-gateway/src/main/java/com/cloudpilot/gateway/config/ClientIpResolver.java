package com.cloudpilot.gateway.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * 客户端 IP 解析器：网关唯一可信来源。
 *
 * <p>默认只取 TCP 对端地址，忽略请求头，防止伪造 X-Forwarded-For；仅当 TCP 对端命中
 * {@code cloudpilot.gateway.client-ip.trusted-proxies} 时，才从 X-Forwarded-For 右侧向左
 * 跳过受信代理，取第一个非受信地址作为客户端 IP（全链受信时回退为对端地址）。</p>
 *
 * <p>返回前只做格式归一，不改变语义：IPv6 回环地址（::1）统一为 127.0.0.1，
 * IPv4 映射的 IPv6 地址（::ffff:a.b.c.d）统一为点分 IPv4。</p>
 */
@Component
public class ClientIpResolver {

    private static final String UNKNOWN = "unknown";
    private static final String IPV4_LOOPBACK = "127.0.0.1";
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
        if (remoteAddress == null || remoteAddress.getAddress() == null) {
            return UNKNOWN;
        }
        String peer = normalizeAddress(remoteAddress.getAddress());
        if (trustedProxyPatterns.isEmpty() || !isTrusted(peer)) {
            return peer;
        }
        String fromForwarded = resolveFromForwardedFor(exchange);
        if (fromForwarded != null) {
            return fromForwarded;
        }
        String realIp = normalizeIp(exchange.getRequest().getHeaders().getFirst(HEADER_X_REAL_IP));
        if (StringUtils.isNotBlank(realIp) && !UNKNOWN.equalsIgnoreCase(realIp) && !isTrusted(realIp)) {
            return realIp;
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
            String candidate = normalizeIp(chain[i]);
            if (StringUtils.isNotBlank(candidate) && !UNKNOWN.equalsIgnoreCase(candidate) && !isTrusted(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private boolean isTrusted(String address) {
        return trustedProxyPatterns.stream().anyMatch(pattern -> pattern.matcher(address).matches());
    }

    /**
     * 对端地址格式归一：IPv4 直接返回；IPv6 回环地址（::1）归一为 127.0.0.1；IPv4 映射地址归一为点分 IPv4
     */
    private String normalizeAddress(InetAddress address) {
        if (address instanceof Inet4Address) {
            return address.getHostAddress();
        }
        if (address.isLoopbackAddress()) {
            return IPV4_LOOPBACK;
        }
        byte[] bytes = address.getAddress();
        if (bytes.length == 16 && isIpv4Mapped(bytes)) {
            return bytesToIpv4(bytes, 12);
        }
        return address.getHostAddress();
    }

    /**
     * 请求头中的 IP 字符串格式归一：::1、0:0:0:0:0:0:0:1 → 127.0.0.1；::ffff:a.b.c.d → a.b.c.d
     */
    private String normalizeIp(String ip) {
        if (StringUtils.isBlank(ip)) {
            return ip;
        }
        String value = ip.trim();
        if (value.startsWith("[") && value.endsWith("]")) {
            value = value.substring(1, value.length() - 1);
        }
        String lower = value.toLowerCase(Locale.ROOT);
        if ("::1".equals(lower) || "0:0:0:0:0:0:0:1".equals(lower)) {
            return IPV4_LOOPBACK;
        }
        if (lower.startsWith("::ffff:")) {
            String ipv4 = value.substring("::ffff:".length());
            if (isIpv4Literal(ipv4)) {
                return ipv4;
            }
        }
        return value;
    }

    private boolean isIpv4Mapped(byte[] bytes) {
        for (int i = 0; i < 10; i++) {
            if (bytes[i] != 0) {
                return false;
            }
        }
        return bytes[10] == (byte) 0xff && bytes[11] == (byte) 0xff;
    }

    private String bytesToIpv4(byte[] bytes, int offset) {
        return (bytes[offset] & 0xFF) + "." + (bytes[offset + 1] & 0xFF) + "."
                + (bytes[offset + 2] & 0xFF) + "." + (bytes[offset + 3] & 0xFF);
    }

    private boolean isIpv4Literal(String value) {
        String[] parts = value.split("\\.", -1);
        if (parts.length != 4) {
            return false;
        }
        for (String part : parts) {
            if (part.isEmpty() || part.length() > 3) {
                return false;
            }
            for (int i = 0; i < part.length(); i++) {
                if (!Character.isDigit(part.charAt(i))) {
                    return false;
                }
            }
            if (Integer.parseInt(part) > 255) {
                return false;
            }
        }
        return true;
    }
}
