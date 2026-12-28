package com.cloudpilot.gateway.filter;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import io.micrometer.observation.Observation;
import io.micrometer.observation.contextpropagation.ObservationThreadLocalAccessor;
import io.micrometer.tracing.handler.TracingObservationHandler;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.util.context.ContextView;

/**
 * 请求头清理与 traceId 响应头回写过滤器：清理外部传入的内部调用与身份请求头，回写当前链路 traceId
 */
@Component
public class TraceIdGlobalFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(HeaderConstants.INTERNAL_REQUEST);
                    headers.remove(HeaderConstants.INTERNAL_TOKEN);
                    // 清理外部传入的用户标识头，防止伪造身份
                    headers.remove(HeaderConstants.USER_ID);
                    headers.remove(HeaderConstants.DEVICE_FINGERPRINT);
                    headers.remove(TraceConstants.TRACE_ID_HEADER);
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
