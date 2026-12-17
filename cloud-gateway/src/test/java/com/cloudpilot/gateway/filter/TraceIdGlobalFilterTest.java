package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TraceIdGlobalFilterTest {

    private final TraceIdGlobalFilter filter = new TraceIdGlobalFilter();

    @Test
    void shouldGenerateTraceIdAndRemoveInternalHeader() {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenAnswer(invocation -> {
            captured.set(invocation.getArgument(0));
            return Mono.empty();
        });
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/test")
                .header(HeaderConstants.INTERNAL_REQUEST, "true").build());

        filter.filter(exchange, chain).block();

        ServerWebExchange mutated = captured.get();
        String traceId = mutated.getRequest().getHeaders().getFirst(HeaderConstants.TRACE_ID);
        assertThat(traceId).isNotBlank();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_REQUEST)).isNull();
        assertThat(exchange.getResponse().getHeaders().getFirst(HeaderConstants.TRACE_ID)).isEqualTo(traceId);
    }

    @Test
    void shouldKeepIncomingTraceId() {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenAnswer(invocation -> {
            captured.set(invocation.getArgument(0));
            return Mono.empty();
        });
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/test")
                .header(HeaderConstants.TRACE_ID, "trace-1").build());

        filter.filter(exchange, chain).block();

        assertThat(captured.get().getRequest().getHeaders().getFirst(HeaderConstants.TRACE_ID)).isEqualTo("trace-1");
    }
}
