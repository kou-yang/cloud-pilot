package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.jwt.JwtProperties;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.gateway.config.GatewayAuthProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtAuthGlobalFilterTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private JwtUtils jwtUtils;
    private GatewayFilterChain chain;
    private JwtAuthGlobalFilter filter;

    @BeforeEach
    void setUp() {
        JwtProperties properties = new JwtProperties();
        properties.setSecret("unit-test-jwt-secret-key-at-least-32-characters");
        properties.setIssuer("cloud-pilot-test");
        properties.setAccessTokenTtl(Duration.ofMinutes(30));
        jwtUtils = new JwtUtils(properties);
        chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
        filter = new JwtAuthGlobalFilter(jwtUtils, new GatewayAuthProperties(), objectMapper);
    }

    @Test
    void shouldPassWhitelistedPathWithoutToken() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.post("/api/auth/login").build());

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void shouldReturn401WhenTokenMissing() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/user/page").build());

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Result<?> result = objectMapper.readValue(exchange.getResponse().getBodyAsString().block(), Result.class);
        assertThat(result.getCode()).isEqualTo(40001);
        verify(chain, never()).filter(any());
    }

    @Test
    void shouldReturn401WhenTokenInvalid() throws Exception {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/user/page")
                .header(HeaderConstants.AUTHORIZATION, "Bearer invalid-token").build());

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Result<?> result = objectMapper.readValue(exchange.getResponse().getBodyAsString().block(), Result.class);
        assertThat(result.getCode()).isEqualTo(40009);
        verify(chain, never()).filter(any());
    }

    @Test
    void shouldPassWithValidToken() {
        String token = jwtUtils.createAccessToken("1", "device-1");
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/user/page")
                .header(HeaderConstants.AUTHORIZATION, "Bearer " + token).build());

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }

    @Test
    void shouldPassOptionsRequest() {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.options("/api/admin/user/page").build());

        filter.filter(exchange, chain).block();

        verify(chain).filter(exchange);
    }
}
