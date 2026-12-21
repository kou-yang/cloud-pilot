package com.cloudpilot.common.feign.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import feign.RequestTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class FeignRequestInterceptorTest {

    private FeignRequestInterceptor interceptor;

    @BeforeEach
    void setUp() {
        InternalProperties properties = new InternalProperties();
        properties.setSecret("internal-secret");
        interceptor = new FeignRequestInterceptor(properties);
    }

    @AfterEach
    void clear() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void shouldPropagateAuthorizationTraceIdAndInternalToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.AUTHORIZATION, "Bearer token-1");
        request.addHeader(TraceConstants.TRACE_ID_HEADER, "trace-1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertThat(template.headers().get(HeaderConstants.AUTHORIZATION)).containsExactly("Bearer token-1");
        assertThat(template.headers().get(TraceConstants.TRACE_ID_HEADER)).containsExactly("trace-1");
        assertThat(template.headers().get(HeaderConstants.INTERNAL_REQUEST)).containsExactly("true");
        assertThat(template.headers().get(HeaderConstants.INTERNAL_TOKEN)).containsExactly("internal-secret");
    }

    @Test
    void shouldMarkInternalRequestWithoutServletRequest() {
        RequestTemplate template = new RequestTemplate();

        interceptor.apply(template);

        assertThat(template.headers().get(HeaderConstants.INTERNAL_REQUEST)).containsExactly("true");
        assertThat(template.headers().get(HeaderConstants.INTERNAL_TOKEN)).containsExactly("internal-secret");
        assertThat(template.headers()).doesNotContainKey(HeaderConstants.AUTHORIZATION);
    }
}
