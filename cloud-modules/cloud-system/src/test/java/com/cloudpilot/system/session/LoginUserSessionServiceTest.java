package com.cloudpilot.system.session;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import com.cloudpilot.system.support.UserAuthAssembler;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class LoginUserSessionServiceTest {

    private final RedisService redisService = mock(RedisService.class);
    private final SysUserMapper userMapper = mock(SysUserMapper.class);
    private final SysUserRoleMapper userRoleMapper = mock(SysUserRoleMapper.class);
    private final SysRolePermissionMapper rolePermissionMapper = mock(SysRolePermissionMapper.class);
    private final UserAuthAssembler authAssembler = mock(UserAuthAssembler.class);
    private final LoginUserSessionService service = new LoginUserSessionService(
            redisService, userMapper, userRoleMapper, rolePermissionMapper, authAssembler);

    @Test
    void shouldRefreshSharedLoginUserAndKeepTtl() {
        SysUser user = SysUser.builder().id("1").account("admin").userName("新名字").status(true).build();
        when(userMapper.selectById("1")).thenReturn(user);
        LoginUser cached = LoginUser.builder()
                .userId("1")
                .account("admin")
                .userName("旧名字")
                .roles(Set.of("old"))
                .permissions(Set.of("old:perm"))
                .build();
        when(redisService.get("cloudpilot:auth:login:1", LoginUser.class)).thenReturn(cached);
        when(redisService.getExpire("cloudpilot:auth:login:1", TimeUnit.SECONDS)).thenReturn(3600L);
        when(authAssembler.assemble(user)).thenReturn(UserAuthDTO.builder()
                .id("1")
                .account("admin")
                .userName("新名字")
                .status(true)
                .roles(Set.of("admin"))
                .permissions(Set.of("user:save"))
                .build());

        service.refreshByUserIds(List.of("1"));

        ArgumentCaptor<LoginUser> captor = ArgumentCaptor.forClass(LoginUser.class);
        verify(redisService).set(eq("cloudpilot:auth:login:1"), captor.capture(),
                eq(Duration.ofSeconds(3600)));
        LoginUser updated = captor.getValue();
        assertThat(updated.getUserName()).isEqualTo("新名字");
        assertThat(updated.getRoles()).containsExactly("admin");
        assertThat(updated.getPermissions()).containsExactly("user:save");
    }

    @Test
    void shouldDeleteAllSessionKeysWhenUserRemoved() {
        when(userMapper.selectById("1")).thenReturn(null);
        when(redisService.scan("cloudpilot:auth:access:1:*", 100)).thenReturn(List.of("cloudpilot:auth:access:1:d1"));
        when(redisService.scan("cloudpilot:auth:refresh:1:*", 100)).thenReturn(List.of("cloudpilot:auth:refresh:1:d1"));

        service.refreshByUserIds(List.of("1"));

        verify(redisService).delete("cloudpilot:auth:access:1:d1");
        verify(redisService).delete("cloudpilot:auth:refresh:1:d1");
        verify(redisService).delete("cloudpilot:auth:login:1");
    }

    @Test
    void shouldDeleteAllSessionKeysWhenUserDisabled() {
        SysUser user = SysUser.builder().id("1").account("admin").status(false).build();
        when(userMapper.selectById("1")).thenReturn(user);
        when(redisService.scan("cloudpilot:auth:access:1:*", 100)).thenReturn(List.of("cloudpilot:auth:access:1:d1"));
        when(redisService.scan("cloudpilot:auth:refresh:1:*", 100)).thenReturn(List.of("cloudpilot:auth:refresh:1:d1"));

        service.refreshByUserIds(List.of("1"));

        verify(redisService).delete("cloudpilot:auth:access:1:d1");
        verify(redisService).delete("cloudpilot:auth:refresh:1:d1");
        verify(redisService).delete("cloudpilot:auth:login:1");
        verifyNoInteractions(authAssembler);
    }

    @Test
    void shouldRemoveAllSessionsForUser() {
        when(redisService.scan("cloudpilot:auth:access:1:*", 100)).thenReturn(List.of("cloudpilot:auth:access:1:d1"));
        when(redisService.scan("cloudpilot:auth:refresh:1:*", 100)).thenReturn(List.of("cloudpilot:auth:refresh:1:d1"));

        service.removeAllSessions("1");

        verify(redisService).delete("cloudpilot:auth:access:1:d1");
        verify(redisService).delete("cloudpilot:auth:refresh:1:d1");
        verify(redisService).delete("cloudpilot:auth:login:1");
    }

    @Test
    void shouldClearLoginFailures() {
        service.clearLoginFailures(" admin ");

        verify(redisService).delete("cloudpilot:auth:login-fail:admin");
        verify(redisService).delete("cloudpilot:auth:login-lock:admin");
    }

    @Test
    void shouldRefreshRedisOnlyAfterTransactionCommit() {
        SysUser user = SysUser.builder().id("1").account("admin").userName("新名字").status(true).build();
        when(userMapper.selectById("1")).thenReturn(user);
        when(authAssembler.assemble(user)).thenReturn(UserAuthDTO.builder()
                .id("1").account("admin").userName("新名字").status(true)
                .roles(Set.of("admin")).permissions(Set.of("user:save")).build());
        LoginUser cached = LoginUser.builder().userId("1").userName("旧名字").build();
        when(redisService.get("cloudpilot:auth:login:1", LoginUser.class)).thenReturn(cached);
        when(redisService.getExpire("cloudpilot:auth:login:1", TimeUnit.SECONDS)).thenReturn(3600L);

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.refreshByUserIds(List.of("1"));

            // 事务提交前：数据库快照已读取，但不写 Redis
            verify(userMapper).selectById("1");
            verify(authAssembler).assemble(user);
            verifyNoInteractions(redisService);

            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(TransactionSynchronization::afterCommit);
            verify(redisService).set(eq("cloudpilot:auth:login:1"), any(LoginUser.class),
                    eq(Duration.ofSeconds(3600)));
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldNotTouchRedisWhenTransactionRolledBack() {
        SysUser user = SysUser.builder().id("1").account("admin").status(true).build();
        when(userMapper.selectById("1")).thenReturn(user);
        when(authAssembler.assemble(user)).thenReturn(UserAuthDTO.builder()
                .id("1").account("admin").status(true).build());

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.refreshByUserIds(List.of("1"));

            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

            verifyNoInteractions(redisService);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void shouldDeferRemoveAllSessionsUntilAfterCommit() {
        when(redisService.scan("cloudpilot:auth:access:1:*", 100)).thenReturn(List.of("cloudpilot:auth:access:1:d1"));
        when(redisService.scan("cloudpilot:auth:refresh:1:*", 100)).thenReturn(List.of("cloudpilot:auth:refresh:1:d1"));

        TransactionSynchronizationManager.initSynchronization();
        try {
            service.removeAllSessions("1");
            verifyNoInteractions(redisService);

            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(TransactionSynchronization::afterCommit);
            verify(redisService).delete("cloudpilot:auth:access:1:d1");
            verify(redisService).delete("cloudpilot:auth:refresh:1:d1");
            verify(redisService).delete("cloudpilot:auth:login:1");
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
