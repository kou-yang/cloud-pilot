package com.cloudpilot.auth.service.impl;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.api.system.feign.SystemUserApi;
import com.cloudpilot.auth.model.dto.LoginDTO;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.model.TokenPair;
import com.cloudpilot.common.security.service.TokenService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    private final SystemUserApi systemUserApi = mock(SystemUserApi.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final TokenService tokenService = mock(TokenService.class);
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(systemUserApi, passwordEncoder, tokenService);
    }

    @AfterEach
    void clear() {
        UserHolder.remove();
    }

    @Test
    void shouldLoginAndCreateToken() {
        UserAuthDTO user = UserAuthDTO.builder()
                .id("1")
                .account("admin")
                .password("encoded")
                .userName("管理员")
                .phone("13800138000")
                .type(0)
                .status(true)
                .roles(Set.of("admin"))
                .permissions(Set.of("user:save"))
                .build();
        when(systemUserApi.getByAccount("admin")).thenReturn(ResultUtils.success(user));
        when(passwordEncoder.matches("123", "encoded")).thenReturn(true);
        TokenPair pair = new TokenPair("access", "refresh", 1800L);
        when(tokenService.createToken(any(LoginUser.class))).thenReturn(pair);

        TokenPair result = authService.login(loginDTO("admin", "123"));

        assertThat(result).isEqualTo(pair);
        ArgumentCaptor<LoginUser> captor = ArgumentCaptor.forClass(LoginUser.class);
        verify(tokenService).createToken(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo("1");
        assertThat(captor.getValue().getPhone()).isEqualTo("13800138000");
        assertThat(captor.getValue().getRoles()).containsExactly("admin");
        assertThat(captor.getValue().getPermissions()).containsExactly("user:save");
    }

    @Test
    void shouldRejectWrongPassword() {
        when(systemUserApi.getByAccount("admin")).thenReturn(ResultUtils.success(activeAdmin()));
        when(passwordEncoder.matches("bad", "encoded")).thenReturn(false);

        BusinessException ex = catchThrowableOfType(
                () -> authService.login(loginDTO("admin", "bad")), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.PASSWORD_ERROR.getCode());
    }

    @Test
    void shouldRejectDisabledUser() {
        UserAuthDTO user = activeAdmin();
        user.setStatus(false);
        when(systemUserApi.getByAccount("admin")).thenReturn(ResultUtils.success(user));

        BusinessException ex = catchThrowableOfType(
                () -> authService.login(loginDTO("admin", "123")), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.FORBIDDEN_ERROR.getCode());
    }

    @Test
    void shouldRejectNonAdminUser() {
        UserAuthDTO user = activeAdmin();
        user.setType(1);
        when(systemUserApi.getByAccount("admin")).thenReturn(ResultUtils.success(user));

        BusinessException ex = catchThrowableOfType(
                () -> authService.login(loginDTO("admin", "123")), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.NO_AUTH_ERROR.getCode());
    }

    @Test
    void shouldRejectUnknownAccount() {
        when(systemUserApi.getByAccount("missing")).thenReturn(ResultUtils.success(null));

        BusinessException ex = catchThrowableOfType(
                () -> authService.login(loginDTO("missing", "123")), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.ACCOUNT_ERROR.getCode());
    }

    @Test
    void shouldRefreshToken() {
        TokenPair pair = new TokenPair("access", "refresh", 1800L);
        when(tokenService.refresh("refresh")).thenReturn(pair);

        assertThat(authService.refresh("refresh")).isEqualTo(pair);
    }

    @Test
    void shouldLogoutCurrentDevice() {
        UserHolder.set(LoginUser.builder().userId("1").deviceFingerprint("device-1").build());

        authService.logout();

        verify(tokenService).logout("1", "device-1");
    }

    private UserAuthDTO activeAdmin() {
        return UserAuthDTO.builder()
                .id("1")
                .account("admin")
                .password("encoded")
                .userName("管理员")
                .type(0)
                .status(true)
                .build();
    }

    private LoginDTO loginDTO(String account, String password) {
        LoginDTO dto = new LoginDTO();
        dto.setAccount(account);
        dto.setPassword(password);
        return dto;
    }
}
