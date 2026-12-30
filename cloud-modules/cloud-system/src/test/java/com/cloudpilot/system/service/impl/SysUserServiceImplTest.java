package com.cloudpilot.system.service.impl;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.model.dto.UserChangePasswordDTO;
import com.cloudpilot.system.model.dto.UserResetPasswordDTO;
import com.cloudpilot.system.model.dto.UserUpdateDTO;
import com.cloudpilot.system.model.vo.UserInfoVO;
import com.cloudpilot.system.service.SysUserRoleService;
import com.cloudpilot.system.session.LoginUserSessionService;
import com.cloudpilot.system.support.UserAuthAssembler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class SysUserServiceImplTest {

    @AfterEach
    void tearDown() {
        UserHolder.remove();
    }

    @Test
    void shouldAssembleAuthUserByAccount() {
        SysUser user = SysUser.builder()
                .id("1")
                .account("admin")
                .password("encoded-password")
                .userName("管理员")
                .type(0)
                .status(true)
                .build();
        UserAuthAssembler assembler = mock(UserAuthAssembler.class);
        UserAuthDTO authUser = UserAuthDTO.builder()
                .id("1")
                .account("admin")
                .password("encoded-password")
                .userName("管理员")
                .roles(Set.of("admin"))
                .permissions(Set.of("user:save"))
                .build();
        when(assembler.assemble(user)).thenReturn(authUser);

        SysUserServiceImpl service = spy(new SysUserServiceImpl(
                mock(SysUserRoleService.class), mock(LoginUserSessionService.class), assembler,
                mock(PasswordEncoder.class)));
        doReturn(user).when(service).getBy(any(), eq("admin"));

        UserAuthDTO result = service.getAuthUserByAccount("admin");

        assertThat(result).isSameAs(authUser);
    }

    @Test
    void shouldReadCurrentUserInfoFromRedisSession() {
        SysUserMapper userMapper = mock(SysUserMapper.class);
        SysUserServiceImpl service = new SysUserServiceImpl(
                mock(SysUserRoleService.class), mock(LoginUserSessionService.class), mock(UserAuthAssembler.class),
                mock(PasswordEncoder.class));
        ReflectionTestUtils.setField(service, "baseMapper", userMapper);
        UserHolder.set(LoginUser.builder()
                .userId("1")
                .account("admin")
                .userName("管理员")
                .phone("13800138000")
                .gender(true)
                .avatar("avatar.png")
                .type(0)
                .status(true)
                .roles(Set.of("admin"))
                .permissions(Set.of("user:save"))
                .build());

        UserInfoVO info = service.getCurrentUserInfo();

        assertThat(info.getId()).isEqualTo("1");
        assertThat(info.getAccount()).isEqualTo("admin");
        assertThat(info.getPhone()).isEqualTo("13800138000");
        assertThat(info.getRoles()).containsExactly("admin");
        assertThat(info.getPermissions()).containsExactly("user:save");
        verifyNoInteractions(userMapper);
    }

    @Test
    void shouldRejectDeletingBuiltInAdmin() {
        SysUserServiceImpl service = newService();

        assertThatThrownBy(() -> service.remove("1"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("内置管理员");
    }

    @Test
    void shouldRejectDeletingCurrentUser() {
        UserHolder.set(LoginUser.builder().userId("2").build());
        SysUserServiceImpl service = newService();

        assertThatThrownBy(() -> service.remove("2"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前登录用户");
    }

    @Test
    void shouldRejectDisablingBuiltInAdmin() {
        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setId("1");
        dto.setStatus(false);
        SysUserServiceImpl service = newService();

        assertThatThrownBy(() -> service.update(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("内置管理员");
    }

    @Test
    void shouldRejectDisablingCurrentUser() {
        UserHolder.set(LoginUser.builder().userId("2").build());
        UserUpdateDTO dto = new UserUpdateDTO();
        dto.setId("2");
        dto.setStatus(false);
        SysUserServiceImpl service = newService();

        assertThatThrownBy(() -> service.update(dto))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前登录用户");
    }

    @Test
    void shouldForceOfflineAfterResetPassword() {
        SysUserMapper userMapper = mock(SysUserMapper.class);
        LoginUserSessionService sessionService = mock(LoginUserSessionService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        SysUser user = SysUser.builder().id("2").account("bob").build();
        when(userMapper.selectById("2")).thenReturn(user);
        when(userMapper.updateById(any(SysUser.class))).thenReturn(1);
        when(passwordEncoder.encode("new-pass")).thenReturn("encoded-new");
        SysUserServiceImpl service = new SysUserServiceImpl(
                mock(SysUserRoleService.class), sessionService, mock(UserAuthAssembler.class), passwordEncoder);
        ReflectionTestUtils.setField(service, "baseMapper", userMapper);
        UserResetPasswordDTO dto = new UserResetPasswordDTO();
        dto.setUserId("2");
        dto.setNewPassword("new-pass");

        service.resetPassword(dto);

        verify(userMapper).updateById(any(SysUser.class));
        verify(sessionService).removeAllSessions("2");
        verify(sessionService).clearLoginFailures("bob");
    }

    @Test
    void shouldForceOfflineAfterChangePassword() {
        UserHolder.set(LoginUser.builder().userId("2").deviceFingerprint("device-1").build());
        SysUserMapper userMapper = mock(SysUserMapper.class);
        LoginUserSessionService sessionService = mock(LoginUserSessionService.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        SysUser user = SysUser.builder().id("2").account("bob").password("encoded-old").build();
        when(userMapper.selectById("2")).thenReturn(user);
        when(userMapper.updateById(any(SysUser.class))).thenReturn(1);
        when(passwordEncoder.matches("old-pass", "encoded-old")).thenReturn(true);
        when(passwordEncoder.encode("new-pass")).thenReturn("encoded-new");
        SysUserServiceImpl service = new SysUserServiceImpl(
                mock(SysUserRoleService.class), sessionService, mock(UserAuthAssembler.class), passwordEncoder);
        ReflectionTestUtils.setField(service, "baseMapper", userMapper);
        UserChangePasswordDTO dto = new UserChangePasswordDTO();
        dto.setOldPassword("old-pass");
        dto.setNewPassword("new-pass");

        service.changePassword(dto);

        verify(userMapper).updateById(any(SysUser.class));
        verify(sessionService).removeAllSessions("2");
        verify(sessionService).clearLoginFailures("bob");
    }

    private SysUserServiceImpl newService() {
        return new SysUserServiceImpl(mock(SysUserRoleService.class), mock(LoginUserSessionService.class),
                mock(UserAuthAssembler.class), mock(PasswordEncoder.class));
    }
}
