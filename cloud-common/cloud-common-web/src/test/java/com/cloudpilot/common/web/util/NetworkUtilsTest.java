package com.cloudpilot.common.web.util;

import com.cloudpilot.common.base.constant.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.assertj.core.api.Assertions.assertThat;

class NetworkUtilsTest {

    @Test
    void shouldPreferTrustedClientIpHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.CLIENT_IP, " 10.0.0.8 ");
        request.addHeader("X-Forwarded-For", "6.6.6.6");
        request.addHeader("X-Real-IP", "7.7.7.7");
        request.setRemoteAddr("172.17.0.1");

        assertThat(NetworkUtils.getIpAddress(request)).isEqualTo("10.0.0.8");
    }

    @Test
    void shouldIgnoreForgedHeadersAndFallbackToRemoteAddr() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "6.6.6.6");
        request.addHeader("X-Real-IP", "7.7.7.7");
        request.setRemoteAddr("172.17.0.1");

        assertThat(NetworkUtils.getIpAddress(request)).isEqualTo("172.17.0.1");
    }
}
