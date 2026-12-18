package com.cloudpilot.common.feign.interceptor;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求拦截器：透传 Authorization、traceId 并标记内部调用
 */
public class FeignRequestInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            template.header(HeaderConstants.INTERNAL_REQUEST, "true");
            return;
        }
        HttpServletRequest request = attributes.getRequest();
        String authorization = request.getHeader(HeaderConstants.AUTHORIZATION);
        if (StringUtils.isNotBlank(authorization)) {
            template.header(HeaderConstants.AUTHORIZATION, authorization);
        }
        String traceId = request.getHeader(TraceConstants.TRACE_ID_HEADER);
        if (StringUtils.isBlank(traceId)) {
            traceId = MDC.get(TraceConstants.TRACE_ID_MDC_KEY);
        }
        if (StringUtils.isNotBlank(traceId)) {
            template.header(TraceConstants.TRACE_ID_HEADER, traceId);
        }
        template.header(HeaderConstants.INTERNAL_REQUEST, "true");
    }
}
