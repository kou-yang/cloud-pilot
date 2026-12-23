package com.cloudpilot.common.security.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.service.TokenService;
import com.cloudpilot.common.security.util.InnerUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * 登录校验拦截器
 *
 * <p>经过网关的请求已由网关完成验签与会话校验并注入用户请求头，这里直接按用户标识加载登录信息；
 * 未携带可信网关请求头的请求（如直连服务）回退为校验 Authorization 令牌。</p>
 */
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;
    private final InternalProperties internalProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || InnerUtils.isInner(handler)) {
            return true;
        }
        LoginUser loginUser = resolveGatewayUser(request);
        if (loginUser == null) {
            loginUser = tokenService.verifyAccessToken(resolveToken(request));
        }
        UserHolder.set(loginUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserHolder.remove();
    }

    private LoginUser resolveGatewayUser(HttpServletRequest request) {
        if (!isTrustedInternalRequest(request)) {
            return null;
        }
        String userId = request.getHeader(HeaderConstants.USER_ID);
        String deviceFingerprint = request.getHeader(HeaderConstants.DEVICE_FINGERPRINT);
        if (StringUtils.isAnyBlank(userId, deviceFingerprint)) {
            return null;
        }
        LoginUser loginUser = tokenService.loadLoginUser(userId, deviceFingerprint);
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        return loginUser;
    }

    private boolean isTrustedInternalRequest(HttpServletRequest request) {
        String token = request.getHeader(HeaderConstants.INTERNAL_TOKEN);
        String secret = internalProperties.getSecret();
        if (StringUtils.isAnyBlank(token, secret)) {
            return false;
        }
        return MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), secret.getBytes(StandardCharsets.UTF_8));
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HeaderConstants.AUTHORIZATION);
        if (StringUtils.isBlank(header) || !header.startsWith(HeaderConstants.BEARER_PREFIX)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        return header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
    }
}
