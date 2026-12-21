package com.cloudpilot.common.feign.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.TraceConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Feign 请求拦截器：透传 Authorization、traceId，并附加内部调用凭证
 */
@RequiredArgsConstructor
public class FeignRequestInterceptor implements RequestInterceptor {

    private final InternalProperties internalProperties;

    @Override
    public void apply(RequestTemplate template) {
        template.header(HeaderConstants.INTERNAL_REQUEST, "true");
        if (StringUtils.isNotBlank(internalProperties.getSecret())) {
            template.header(HeaderConstants.INTERNAL_TOKEN, internalProperties.getSecret());
        }
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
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
    }
}
