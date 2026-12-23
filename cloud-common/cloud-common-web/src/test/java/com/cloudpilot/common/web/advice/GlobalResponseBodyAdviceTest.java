package com.cloudpilot.common.web.advice;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.web.config.GlobalResponseProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalResponseBodyAdviceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final GlobalResponseBodyAdvice advice = new GlobalResponseBodyAdvice(objectMapper, "", properties(true));

    @Test
    void shouldWrapPlainBody() throws Exception {
        Object body = Map.of("name", "cloud-pilot");
        Object result = advice.beforeBodyWrite(body, methodParameter(), MediaType.APPLICATION_JSON, null,
                request("/api/test"), response());
        assertThat(result).isInstanceOf(Result.class);
        assertThat(((Result<?>) result).getData()).isEqualTo(body);
    }

    @Test
    void shouldWrapStringBodyAsJson() throws Exception {
        Object result = advice.beforeBodyWrite("hello", methodParameter(), MediaType.TEXT_PLAIN, null,
                request("/api/test"), response());
        assertThat(result).isInstanceOf(String.class);
        Result<?> parsed = objectMapper.readValue((String) result, Result.class);
        assertThat(parsed.getData()).isEqualTo("hello");
    }

    @Test
    void shouldKeepExistingResult() throws Exception {
        Result<String> origin = new Result<>(200, "ok", "ok");
        Object result = advice.beforeBodyWrite(origin, methodParameter(), MediaType.APPLICATION_JSON, null,
                request("/api/test"), response());
        assertThat(result).isSameAs(origin);
    }

    @Test
    void shouldSkipActuatorPath() throws Exception {
        Object body = Map.of("status", "UP");
        Object result = advice.beforeBodyWrite(body, methodParameter(), MediaType.APPLICATION_JSON, null,
                request("/actuator/health"), response());
        assertThat(result).isSameAs(body);
    }

    @Test
    void shouldNotSupportWhenDisabled() throws Exception {
        GlobalResponseBodyAdvice disabled = new GlobalResponseBodyAdvice(objectMapper, "", properties(false));
        assertThat(disabled.supports(methodParameter(), null)).isFalse();
    }

    private GlobalResponseProperties properties(boolean enabled) {
        GlobalResponseProperties properties = new GlobalResponseProperties();
        properties.setEnabled(enabled);
        return properties;
    }

    private ServerHttpRequest request(String path) {
        return new ServletServerHttpRequest(new MockHttpServletRequest("GET", path));
    }

    private ServerHttpResponse response() {
        return new ServletServerHttpResponse(new MockHttpServletResponse());
    }

    private MethodParameter methodParameter() throws NoSuchMethodException {
        return new MethodParameter(TestController.class.getMethod("data"), -1);
    }

    static class TestController {
        public Object data() {
            return null;
        }
    }
}
