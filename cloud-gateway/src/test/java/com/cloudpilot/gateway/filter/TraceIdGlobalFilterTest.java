package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.gateway.config.ClientIpProperties;
import com.cloudpilot.gateway.config.ClientIpResolver;
import io.micrometer.observation.Observation;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.handler.TracingObservationHandler;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TraceIdGlobalFilterTest {

    private final TraceIdGlobalFilter filter = new TraceIdGlobalFilter(new ClientIpResolver(new ClientIpProperties()));

    @Test
    void shouldRemoveForgedHeadersAndEchoCurrentTraceId() {
        Observation observation = mockObservation("0123456789abcdef0123456789abcdef");
        AtomicReference<ServerWebExchange> captured = new AtomicReference<>();
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenAnswer(invocation -> {
            captured.set(invocation.getArgument(0));
            return Mono.empty();
        });
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/system/test")
                .remoteAddress(new InetSocketAddress("203.0.113.7", 12345))
                .header(HeaderConstants.INTERNAL_REQUEST, "true")
                .header(HeaderConstants.INTERNAL_TOKEN, "fake-secret")
                .header(HeaderConstants.USER_ID, "999")
                .header(HeaderConstants.DEVICE_FINGERPRINT, "fake-device")
                .header(HeaderConstants.CLIENT_IP, "1.2.3.4")
                .header("X-Forwarded-For", "6.6.6.6")
                .header("X-Real-IP", "7.7.7.7")
                .header(TraceConstants.TRACE_ID_HEADER, "forged-trace-id").build());

        filter.filter(exchange, chain)
                .contextWrite(context -> context.put(ObservationThreadLocalAccessor.KEY, observation))
                .block();
        // 模拟网关转发下游响应时 addAll 追加下游服务写入的 X-Trace-Id
        exchange.getResponse().getHeaders().add(TraceConstants.TRACE_ID_HEADER,
                "0123456789abcdef0123456789abcdef");
        exchange.getResponse().setComplete().block();

        ServerWebExchange mutated = captured.get();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_REQUEST)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.INTERNAL_TOKEN)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.USER_ID)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(HeaderConstants.DEVICE_FINGERPRINT)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst(TraceConstants.TRACE_ID_HEADER)).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst("X-Forwarded-For")).isNull();
        assertThat(mutated.getRequest().getHeaders().getFirst("X-Real-IP")).isNull();
        // 外部伪造的 X-Client-IP 被覆盖为 TCP 对端地址
        assertThat(mutated.getRequest().getHeaders().get(HeaderConstants.CLIENT_IP)).containsExactly("203.0.113.7");
        assertThat(exchange.getResponse().getHeaders().get(TraceConstants.TRACE_ID_HEADER))
                .containsExactly("0123456789abcdef0123456789abcdef");
    }

    @Test
    void shouldSkipTraceIdHeaderWhenObservationMissing() {
        GatewayFilterChain chain = mock(GatewayFilterChain.class);
        when(chain.filter(any())).thenReturn(Mono.empty());
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get("/api/system/test").build());

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getHeaders().getFirst(TraceConstants.TRACE_ID_HEADER)).isNull();
    }

    private Observation mockObservation(String traceId) {
        Observation observation = mock(Observation.class);
        Observation.Context observationContext = mock(Observation.Context.class);
        TracingObservationHandler.TracingContext tracingContext = mock(TracingObservationHandler.TracingContext.class);
        Span span = mock(Span.class);
        TraceContext traceContext = mock(TraceContext.class);
        when(observation.getContext()).thenReturn(observationContext);
        when(observationContext.get(TracingObservationHandler.TracingContext.class)).thenReturn(tracingContext);
        when(tracingContext.getSpan()).thenReturn(span);
        when(span.context()).thenReturn(traceContext);
        when(traceContext.traceId()).thenReturn(traceId);
        return observation;
    }
}
