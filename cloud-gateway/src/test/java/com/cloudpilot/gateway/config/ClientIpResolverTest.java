package com.cloudpilot.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;

import java.net.Inet6Address;
import java.net.InetAddress;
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

    @Test
    void shouldNormalizeIpv6LoopbackPeerToIpv4Loopback() throws Exception {
        ClientIpResolver resolver = new ClientIpResolver(new ClientIpProperties());
        ServerWebExchange exchange = exchange(InetAddress.getByName("::1"), null, null);

        assertThat(resolver.resolve(exchange)).isEqualTo("127.0.0.1");
    }

    @Test
    void shouldNormalizeIpv4MappedPeerToDottedIpv4() throws Exception {
        ClientIpResolver resolver = new ClientIpResolver(new ClientIpProperties());
        byte[] mapped = new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, (byte) 0xff, (byte) 0xff,
                (byte) 192, (byte) 168, 1, 5};
        Inet6Address address = Inet6Address.getByAddress(null, mapped, null);
        ServerWebExchange exchange = exchange(address, null, null);

        assertThat(resolver.resolve(exchange)).isEqualTo("192.168.1.5");
    }

    @Test
    void shouldNormalizeForwardedHeaderAddressesBeforeTrustCheck() {
        ClientIpProperties properties = new ClientIpProperties();
        properties.setTrustedProxies(List.of("10\\.0\\.0\\..*"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        // ::ffff:10.0.0.2 归一为 10.0.0.2 后命中受信代理被跳过；::ffff:198.51.100.9 归一为点分 IPv4 返回
        ServerWebExchange exchange = exchange("10.0.0.1", "::ffff:198.51.100.9, ::ffff:10.0.0.2", null);

        assertThat(resolver.resolve(exchange)).isEqualTo("198.51.100.9");
    }

    @Test
    void shouldNormalizeLoopbackForwardedHeader() {
        ClientIpProperties properties = new ClientIpProperties();
        properties.setTrustedProxies(List.of("10\\.0\\.0\\.1"));
        ClientIpResolver resolver = new ClientIpResolver(properties);
        ServerWebExchange exchange = exchange("10.0.0.1", "::1", null);

        assertThat(resolver.resolve(exchange)).isEqualTo("127.0.0.1");
    }

    private ServerWebExchange exchange(String remoteIp, String forwardedFor, String realIp) {
        InetSocketAddress address = new InetSocketAddress(remoteIp, 12345);
        return exchange(address.getAddress(), forwardedFor, realIp);
    }

    private ServerWebExchange exchange(InetAddress remoteAddress, String forwardedFor, String realIp) {
        MockServerHttpRequest.BaseBuilder<?> builder = MockServerHttpRequest.get("/api/auth/login")
                .remoteAddress(new InetSocketAddress(remoteAddress, 12345));
        if (forwardedFor != null) {
            builder.header("X-Forwarded-For", forwardedFor);
        }
        if (realIp != null) {
            builder.header("X-Real-IP", realIp);
        }
        return MockServerWebExchange.from(builder.build());
    }
}
