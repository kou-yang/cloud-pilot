package com.cloudpilot.common.security.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.security.annotation.Inner;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InternalAuthInterceptorTest {

    private final InternalProperties properties = new InternalProperties();
    private final InternalAuthInterceptor interceptor = new InternalAuthInterceptor(properties);

    @Test
    void shouldPassNonInnerHandlerWithoutInternalToken() throws Exception {
        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(),
                handlerOf("normal"))).isTrue();
    }

    @Test
    void shouldPassInnerHandlerWithValidInternalHeaders() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.INTERNAL_REQUEST, "true");
        request.addHeader(HeaderConstants.INTERNAL_TOKEN, properties.getSecret());

        assertThat(interceptor.preHandle(request, new MockHttpServletResponse(), handlerOf("inner"))).isTrue();
    }

    @Test
    void shouldRejectInnerHandlerWithoutInternalRequestHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.INTERNAL_TOKEN, properties.getSecret());

        assertThatThrownBy(() -> interceptor.preHandle(request, new MockHttpServletResponse(), handlerOf("inner")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldRejectInnerHandlerWithInvalidInternalToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.INTERNAL_REQUEST, "true");
        request.addHeader(HeaderConstants.INTERNAL_TOKEN, "wrong-secret");

        assertThatThrownBy(() -> interceptor.preHandle(request, new MockHttpServletResponse(), handlerOf("inner")))
                .isInstanceOf(BusinessException.class);
    }

    private HandlerMethod handlerOf(String methodName) throws NoSuchMethodException {
        return new HandlerMethod(new TestController(), TestController.class.getMethod(methodName));
    }

    static class TestController {

        @Inner
        public void inner() {
        }

        public void normal() {
        }
    }
}
