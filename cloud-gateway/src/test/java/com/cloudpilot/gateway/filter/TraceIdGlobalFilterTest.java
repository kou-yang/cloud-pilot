package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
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
    void shouldGenerateTraceIdAndRemoveInternalHeaders() {
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenAnswer(invocation -> {
            captured.set(invocation.getArgument(0));
            return Mono.empty();
        });
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/admin/test")
                .header(HeaderConstants.INTERNAL_REQUEST, "true")
                .header(HeaderConstants.INTERNAL_TOKEN, "fake-secret")
                .header(HeaderConstants.USER_ID, "999")
                .header(HeaderConstants.DEVICE_FINGERPRINT, "fake-device").build());

        filter.filter(exchange, chain).block();

        ServerWebExchange mutated = captured.get();
        String traceId = mutated.getRequest().getHeaders().getFirst(TraceConstants.TRACE_ID_HEADER);
        assertThat(traceId).isNotBlank();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_REQUEST)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_TOKEN)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.USER_ID)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.DEVICE_FINGERPRINT)).isNull();
        assertThat(exchange.getResponse().getHeaders().getFirst(TraceConstants.TRACE_ID_HEADER)).isEqualTo(traceId);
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
                .header(TraceConstants.TRACE_ID_HEADER, "trace-1").build());

        filter.filter(exchange, chain).block();

        assertThat(captured.get().getRequest().getHeaders().getFirst(TraceConstants.TRACE_ID_HEADER)).isEqualTo("trace-1");
    }
}
