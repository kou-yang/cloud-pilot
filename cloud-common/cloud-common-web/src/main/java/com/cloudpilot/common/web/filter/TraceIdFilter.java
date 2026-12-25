package com.cloudpilot.common.web.filter;

import com.cloudpilot.common.base.constant.TraceConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * traceId 响应头回写过滤器：traceId 由 Micrometer Tracing 写入 MDC，此处回显到响应头
 */
public class TraceIdFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String traceId = MDC.get(TraceConstants.TRACE_ID_MDC_KEY);
        if (StringUtils.isNotBlank(traceId)) {
            response.setHeader(TraceConstants.TRACE_ID_HEADER, traceId);
        }
        filterChain.doFilter(request, response);
    }
}
