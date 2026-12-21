package com.cloudpilot.common.security.interceptor;

import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.constant.RequestAttributeConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.service.TokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录校验拦截器
 */
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final TokenService tokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String token = resolveToken(request);
        LoginUser loginUser = tokenService.verifyAccessToken(token);
        UserHolder.set(loginUser);
        request.setAttribute(RequestAttributeConstants.USER_ID, loginUser.getUserId());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserHolder.remove();
    }

    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HeaderConstants.AUTHORIZATION);
        if (StringUtils.isBlank(header) || !header.startsWith(HeaderConstants.BEARER_PREFIX)) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        return header.substring(HeaderConstants.BEARER_PREFIX.length()).trim();
    }
}
