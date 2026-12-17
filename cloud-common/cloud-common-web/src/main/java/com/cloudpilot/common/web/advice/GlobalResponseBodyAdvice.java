package com.cloudpilot.common.web.advice;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.web.servlet.error.BasicErrorController;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

/**
 * 统一响应体处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private static final String SWAGGER_PATH = "/swagger";
    private static final String API_DOCS_PATH = "/v3/api-docs";
    private static final String ACTUATOR_PATH = "/actuator";

    private final ObjectMapper objectMapper;
    private final String contextPath;
    private final boolean enabled;

    public GlobalResponseBodyAdvice(ObjectMapper objectMapper, String contextPath, boolean enabled) {
        this.objectMapper = objectMapper;
        this.contextPath = contextPath == null ? "" : contextPath;
        this.enabled = enabled;
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        return enabled && !BasicErrorController.class.isAssignableFrom(returnType.getDeclaringClass());
    }

    @SneakyThrows
    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {
        String path = request.getURI().getPath();
        if (path.startsWith(contextPath + SWAGGER_PATH)
                || path.startsWith(contextPath + API_DOCS_PATH)
                || path.startsWith(contextPath + ACTUATOR_PATH)) {
            return body;
        }
        if (body instanceof String) {
            return objectMapper.writeValueAsString(ResultUtils.success(body));
        }
        if (body instanceof Result<?>) {
            return body;
        }
        return ResultUtils.success(body);
    }
}
