package com.cloudpilot.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import java.net.InetSocketAddress;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ClientIpResolverTest {

    @Test
    void shouldIgnoreForgedForwardedForWhenNoTrustedProxyConfigured() {
        ClientIpResolver resolver = new ClientIpResolver(new ClientIpProperties());
        ServerWebExchange exchange = exchange("203.0.113.7", "6.6.6.6, 7.7.7.7", null);

        assertThat(resolver.resolve(exchange)).isEqualTo("203.0.113.7");
    }

    @Test
    void shouldPickRightmostUntrustedAddressFromForwardedChain() {
        ClientIpProperties properties = new ClientIpProperties();
        properties.setTrustedProxies(List.of("10\\.0\\.0\\.1", "10\\.0\\.0\\.2"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        ServerWebExchange exchange = exchange("10.0.0.1", "6.6.6.6, 198.51.100.9, 10.0.0.2", null);

        assertThat(resolver.resolve(exchange)).isEqualTo("198.51.100.9");
    }

    @Test
    void shouldFallbackToPeerWhenForwardedChainAllTrusted() {
        ClientIpProperties properties = new ClientIpProperties();
        properties.setTrustedProxies(List.of("10\\.0\\.0\\..*"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        ServerWebExchange exchange = exchange("10.0.0.1", "10.0.0.2, 10.0.0.3", null);

        assertThat(resolver.resolve(exchange)).isEqualTo("10.0.0.1");
    }

    @Test
    void shouldFallbackToRealIpWhenTrustedProxyAndForwardedForMissing() {
        ClientIpProperties properties = new ClientIpProperties();
        properties.setTrustedProxies(List.of("10\\.0\\.0\\.1"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        ServerWebExchange exchange = exchange("10.0.0.1", null, "198.51.100.9");

        assertThat(resolver.resolve(exchange)).isEqualTo("198.51.100.9");
    }

    @Test
    void shouldReturnUnknownWhenRemoteAddressMissing() {
        ClientIpResolver resolver = new ClientIpResolver(new ClientIpProperties());
        ServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/auth/login").build());

        assertThat(resolver.resolve(exchange)).isEqualTo("unknown");
    }

    private ServerWebExchange exchange(String remoteIp, String forwardedFor, String realIp) {
        MockServerHttpRequest.BaseBuilder<?> builder = MockServerHttpRequest.get("/api/auth/login")
                .remoteAddress(new InetSocketAddress(remoteIp, 12345));
        if (forwardedFor != null) {
            builder.header("X-Forwarded-For", forwardedFor);
        }
        if (realIp != null) {
            builder.header("X-Real-IP", realIp);
        }
        return MockServerWebExchange.from(builder.build());
    }
}
