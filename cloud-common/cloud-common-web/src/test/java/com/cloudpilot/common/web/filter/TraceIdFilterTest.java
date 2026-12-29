package com.cloudpilot.common.web.filter;

import com.cloudpilot.common.base.constant.TraceConstants;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @AfterEach
    void tearDown() {
        MDC.remove(TraceConstants.TRACE_ID_MDC_KEY);
    }

    @Test
    void shouldEchoTraceIdFromMdcToResponseHeader() throws Exception {
        MDC.put(TraceConstants.TRACE_ID_MDC_KEY, "trace-1");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/system/user/page");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getHeader(TraceConstants.TRACE_ID_HEADER)).isEqualTo("trace-1");
    }

    @Test
    void shouldSkipResponseHeaderWhenMdcTraceIdMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/system/user/page");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getHeader(TraceConstants.TRACE_ID_HEADER)).isNull();
    }
}
