package com.cloudpilot.common.security.interceptor;

import com.cloudpilot.common.base.config.InternalProperties;
import com.cloudpilot.common.base.constant.HeaderConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.annotation.Inner;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.service.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.*;

class AuthInterceptorTest {

    private final TokenService tokenService = mock(TokenService.class);
    private final InternalProperties internalProperties = new InternalProperties();
    private final AuthInterceptor interceptor = new AuthInterceptor(tokenService, internalProperties);

    @AfterEach
    void tearDown() {
        UserHolder.remove();
    }

    @Test
    void shouldLoadLoginUserFromGatewayHeaders() {
        LoginUser loginUser = LoginUser.builder().userId("1").deviceFingerprint("device-1").build();
        when(tokenService.loadLoginUser("1", "device-1")).thenReturn(loginUser);
        MockHttpServletRequest request = gatewayRequest("1", "device-1");

        assertThat(interceptor.preHandle(request, new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(UserHolder.get()).isEqualTo(loginUser);
        verify(tokenService, never()).verifyAccessToken(org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void shouldFallbackToTokenWhenInternalTokenInvalid() {
        LoginUser loginUser = LoginUser.builder().userId("1").build();
        when(tokenService.verifyAccessToken("token-1")).thenReturn(loginUser);
        MockHttpServletRequest request = gatewayRequest("1", "device-1");
        request.removeHeader(HeaderConstants.INTERNAL_TOKEN);
        request.addHeader(HeaderConstants.INTERNAL_TOKEN, "forged-secret");
        request.addHeader(HeaderConstants.AUTHORIZATION, HeaderConstants.BEARER_PREFIX + "token-1");

        assertThat(interceptor.preHandle(request, new MockHttpServletResponse(), new Object())).isTrue();
        assertThat(UserHolder.get()).isEqualTo(loginUser);
        verify(tokenService, never()).loadLoginUser(org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.anyString());
    }

    @Test
    void shouldRejectWhenGatewaySessionMissingInRedis() {
        when(tokenService.loadLoginUser("1", "device-1")).thenReturn(null);
        MockHttpServletRequest request = gatewayRequest("1", "device-1");

        BusinessException ex = catchThrowableOfType(
                () -> interceptor.preHandle(request, new MockHttpServletResponse(), new Object()),
                BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.NOT_LOGIN_ERROR.getCode());
    }

    @Test
    void shouldSkipUserAuthForInnerHandler() throws Exception {
        HandlerMethod handler = new HandlerMethod(new InnerController(), InnerController.class.getMethod("inner"));

        assertThat(interceptor.preHandle(new MockHttpServletRequest(), new MockHttpServletResponse(), handler))
                .isTrue();
        assertThat(UserHolder.get()).isNull();
        verifyNoInteractions(tokenService);
    }

    static class InnerController {

        @Inner
        public void inner() {
        }
    }

    private MockHttpServletRequest gatewayRequest(String userId, String deviceFingerprint) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HeaderConstants.INTERNAL_TOKEN, internalProperties.getSecret());
        request.addHeader(HeaderConstants.USER_ID, userId);
        request.addHeader(HeaderConstants.DEVICE_FINGERPRINT, deviceFingerprint);
        return request;
    }
}
