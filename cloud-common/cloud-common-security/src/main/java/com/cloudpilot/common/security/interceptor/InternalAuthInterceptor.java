package com.cloudpilot.common.security.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.annotation.Inner;
import com.cloudpilot.common.security.util.InnerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 内部接口调用凭证校验拦截器：仅对标记了 {@link Inner} 的处理器校验服务间调用凭证
 */
@RequiredArgsConstructor
public class InternalAuthInterceptor implements HandlerInterceptor {

    private final InternalProperties internalProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || !InnerUtils.isInner(handler)) {
            return true;
        }
        String token = request.getHeader(HeaderConstants.INTERNAL_TOKEN);
        String secret = internalProperties.getSecret();
        boolean internalRequest = "true".equalsIgnoreCase(request.getHeader(HeaderConstants.INTERNAL_REQUEST));
        if (!internalRequest || StringUtils.isBlank(token) || StringUtils.isBlank(secret)
                || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(CommonErrorEnum.NO_AUTH_ERROR, "内部调用凭证无效");
        }
        return true;
    }
}
