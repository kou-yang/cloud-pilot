package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.gateway.config.ClientIpResolver;
import io.micrometer.observation.Observation;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import io.micrometer.tracing.handler.TracingObservationHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.util.context.ContextView;

/**
 * 请求头清理与 traceId 响应头回写过滤器：
 * 清理外部传入的内部调用、身份与客户端 IP 请求头，写入网关解析出的可信 X-Client-IP，回写当前链路 traceId
 */
@Component
@RequiredArgsConstructor
public class TraceIdGlobalFilter implements GlobalFilter, Ordered {

    private static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";
    private static final String HEADER_X_REAL_IP = "X-Real-IP";

    private final ClientIpResolver clientIpResolver;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String clientIp = clientIpResolver.resolve(exchange);
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(HeaderConstants.INTERNAL_REQUEST);
                    headers.remove(HeaderConstants.INTERNAL_TOKEN);
                    // 清理外部传入的用户标识头，防止伪造身份
                    headers.remove(HeaderConstants.USER_ID);
                    headers.remove(HeaderConstants.DEVICE_FINGERPRINT);
                    headers.remove(TraceConstants.TRACE_ID_HEADER);
                    // 清理外部传入的客户端 IP 头，统一由网关重新写入可信值
                    headers.remove(HeaderConstants.CLIENT_IP);
                    headers.remove(HEADER_X_FORWARDED_FOR);
                    headers.remove(HEADER_X_REAL_IP);
                    headers.set(HeaderConstants.CLIENT_IP, clientIp);
                })
                .build();
        ServerWebExchange mutated = exchange.mutate().request(request).build();
        return Mono.deferContextual(contextView -> {
            String traceId = resolveTraceId(contextView);
            if (traceId != null) {
                // 下游服务也会写入 X-Trace-Id，网关转发时会 addAll 追加响应头，
                // 因此在响应提交前用 set 覆盖为单值，避免出现两个相同的 X-Trace-Id
                mutated.getResponse().beforeCommit(() -> {
                    mutated.getResponse().getHeaders().set(TraceConstants.TRACE_ID_HEADER, traceId);
                    return Mono.empty();
                });
            }
            return chain.filter(mutated);
        });
    }

    private String resolveTraceId(ContextView contextView) {
        Observation observation = contextView.getOrDefault(ObservationThreadLocalAccessor.KEY, null);
        if (observation == null) {
            return null;
        }
        TracingObservationHandler.TracingContext tracingContext =
                observation.getContext().get(TracingObservationHandler.TracingContext.class);
        if (tracingContext == null || tracingContext.getSpan() == null) {
            return null;
        }
        return tracingContext.getSpan().context().traceId();
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
