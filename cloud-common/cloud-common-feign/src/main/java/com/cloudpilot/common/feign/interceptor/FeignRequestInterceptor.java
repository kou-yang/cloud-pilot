package com.cloudpilot.common.feign.interceptor;

import com.cloudpilot.common.base.constant.HeaderConstants;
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

    private static final String MDC_TRACE_ID = "traceId";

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
        String traceId = request.getHeader(HeaderConstants.TRACE_ID);
        if (StringUtils.isBlank(traceId)) {
            traceId = MDC.get(MDC_TRACE_ID);
        }
        if (StringUtils.isNotBlank(traceId)) {
            template.header(HeaderConstants.TRACE_ID, traceId);
        }
        template.header(HeaderConstants.INTERNAL_REQUEST, "true");
    }
}
