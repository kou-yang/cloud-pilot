package com.cloudpilot.gateway.filter;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.jwt.JwtUtils;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.gateway.config.GatewayAuthProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 网关 JWT 验签过滤器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private final JwtUtils jwtUtils;
    private final GatewayAuthProperties authProperties;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        if (HttpMethod.OPTIONS.equals(request.getMethod())) {
            return chain.filter(exchange);
        }
        String path = request.getURI().getPath();
        if (isWhitelisted(path)) {
            return chain.filter(exchange);
        }
        String token = resolveToken(request);
        if (StringUtils.isBlank(token)) {
            return unauthorized(exchange, CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        try {
            jwtUtils.verifyAccessToken(token);
        } catch (JWTVerificationException e) {
            return unauthorized(exchange, CommonErrorEnum.UN_KNOWN_SESSION_ERROR);
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 10;
    }

    private boolean isWhitelisted(String path) {
        return authProperties.getWhitelist().stream()
                .anyMatch(pattern -> pathMatcher.match(pattern, path));
    }

    private String resolveToken(ServerHttpRequest request) {
        String header = request.getHeaders().getFirst(HeaderConstants.AUTHORIZATION);
        if (StringUtils.isBlank(header) || !header.startsWith(HeaderConstants.BEARER_PREFIX)) {
            return null;
        }
        return header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
    }

    @SneakyThrows
    private Mono<Void> unauthorized(ServerWebExchange exchange, CommonErrorEnum errorEnum) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = objectMapper.writeValueAsBytes(ResultUtils.error(errorEnum));
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }
}
