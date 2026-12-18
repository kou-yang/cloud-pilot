package com.cloudpilot.common.web.filter;

import com.cloudpilot.common.base.constant.TraceConstants;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class TraceIdFilterTest {

    private final TraceIdFilter filter = new TraceIdFilter();

    @Test
    void shouldPropagateTraceIdAndClearMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/user/page");
        request.addHeader(TraceConstants.TRACE_ID_HEADER, "trace-1");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInside = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> mdcInside.set(MDC.get(TraceConstants.TRACE_ID_MDC_KEY)));

        assertThat(mdcInside.get()).isEqualTo("trace-1");
        assertThat(response.getHeader(TraceConstants.TRACE_ID_HEADER)).isEqualTo("trace-1");
        assertThat(MDC.get(TraceConstants.TRACE_ID_MDC_KEY)).isNull();
    }

    @Test
    void shouldGenerateTraceIdWhenHeaderMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/user/page");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicReference<String> mdcInside = new AtomicReference<>();

        filter.doFilter(request, response, (req, res) -> mdcInside.set(MDC.get(TraceConstants.TRACE_ID_MDC_KEY)));

        assertThat(mdcInside.get()).isNotBlank();
        assertThat(response.getHeader(TraceConstants.TRACE_ID_HEADER)).isEqualTo(mdcInside.get());
        assertThat(MDC.get(TraceConstants.TRACE_ID_MDC_KEY)).isNull();
    }
}
