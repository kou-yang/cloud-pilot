package com.cloudpilot.system.session;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.constant.AuthRedisKeys;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.redis.service.RedisService;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysRolePermissionMapper;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.mapper.SysUserRoleMapper;
import com.cloudpilot.system.support.UserAuthAssembler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 登录会话同步服务：角色、权限或用户信息变更后，同步更新 Redis 中的登录会话
 *
 * <p>数据库读取在调用方事务内完成（能读到本事务未提交的变更），Redis 写入延迟到事务成功提交后执行，
 * 避免事务回滚后会话缓存残留未提交的角色/权限数据。</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginUserSessionService {

    private static final List<String> SESSION_KEY_PREFIXES = List.of(
            AuthRedisKeys.ACCESS_TOKEN_PREFIX, AuthRedisKeys.REFRESH_TOKEN_PREFIX);

    private final RedisService redisService;
    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final UserAuthAssembler authAssembler;

    /**
     * 刷新指定用户的登录会话（角色、权限、用户信息），保留会话原有过期时间
     */
    public void refreshByUserIds(Collection<String> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return;
        }
        // 事务内读取数据库快照，事务提交后再写 Redis
        List<UserSessionSnapshot> snapshots = CollStreamUtils.toDistinctList(userIds, this::snapshotUserSession);
        runAfterCommit(() -> snapshots.forEach(this::applyUserSession));
    }

    /**
     * 刷新拥有指定角色的所有用户的登录会话
     */
    public void refreshByRoleIds(Collection<String> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        List<SysUserRole> userRoles = userRoleMapper.selectList(
                Wrappers.<SysUserRole>lambdaQuery().in(SysUserRole::getRoleId, roleIds));
        refreshByUserIds(CollStreamUtils.toDistinctList(userRoles, SysUserRole::getUserId));
    }

    /**
     * 刷新拥有指定权限的所有用户的登录会话
     */
    public void refreshByPermissionIds(Collection<String> permissionIds) {
        if (CollectionUtils.isEmpty(permissionIds)) {
            return;
        }
        List<SysRolePermission> rolePermissions = rolePermissionMapper.selectList(
                Wrappers.<SysRolePermission>lambdaQuery().in(SysRolePermission::getPermissionId, permissionIds));
        refreshByRoleIds(CollStreamUtils.toDistinctList(rolePermissions, SysRolePermission::getRoleId));
    }

    /**
     * 清理指定用户的全部登录会话，强制其所有设备下线
     */
    public void removeAllSessions(String userId) {
        runAfterCommit(() -> removeAllSessionsNow(userId));
    }

    /**
     * 清理指定账号的登录失败计数与锁定状态
     */
    public void clearLoginFailures(String account) {
        if (StringUtils.isBlank(account)) {
            return;
        }
        String normalizedAccount = account.trim();
        redisService.delete(AuthRedisKeys.loginFail(normalizedAccount));
        redisService.delete(AuthRedisKeys.loginLock(normalizedAccount));
    }

    private UserSessionSnapshot snapshotUserSession(String userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || Boolean.FALSE.equals(user.getStatus())) {
            // 用户已删除或已禁用，提交后清理其全部会话
            return new UserSessionSnapshot(userId, null);
        }
        return new UserSessionSnapshot(userId, authAssembler.assemble(user));
    }

    private void applyUserSession(UserSessionSnapshot snapshot) {
        try {
            if (snapshot.authUser() == null) {
                removeAllSessionsNow(snapshot.userId());
                return;
            }
            String key = AuthRedisKeys.loginUser(snapshot.userId());
            LoginUser cached = redisService.get(key, LoginUser.class);
            if (cached == null) {
                return;
            }
            Long ttlSeconds = redisService.getExpire(key, TimeUnit.SECONDS);
            if (ttlSeconds == null || ttlSeconds == -2) {
                return;
            }
            applyUserInfo(cached, snapshot.authUser());
            if (ttlSeconds > 0) {
                redisService.set(key, cached, Duration.ofSeconds(ttlSeconds));
            } else if (ttlSeconds == -1) {
                redisService.set(key, cached);
            }
        } catch (Exception e) {
            // 事务已提交，缓存刷新失败只记录日志，不影响主流程结果
            log.error("登录会话缓存刷新失败，userId={}", snapshot.userId(), e);
        }
    }

    private void removeAllSessionsNow(String userId) {
        if (StringUtils.isBlank(userId)) {
            return;
        }
        SESSION_KEY_PREFIXES.forEach(prefix ->
                redisService.scan(prefix + userId + ":*", 100).forEach(redisService::delete));
        redisService.delete(AuthRedisKeys.loginUser(userId));
    }

    private void applyUserInfo(LoginUser cached, UserAuthDTO authUser) {
        cached.setAccount(authUser.getAccount());
        cached.setUserName(authUser.getUserName());
        cached.setPhone(authUser.getPhone());
        cached.setGender(authUser.getGender());
        cached.setAvatar(authUser.getAvatar());
        cached.setType(authUser.getType());
        cached.setStatus(authUser.getStatus());
        cached.setRoles(authUser.getRoles() == null ? Set.of() : authUser.getRoles());
        cached.setPermissions(authUser.getPermissions() == null ? Set.of() : authUser.getPermissions());
    }

    /**
     * 存在事务同步时延迟到事务成功提交后执行；无事务时立即执行
     */
    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private record UserSessionSnapshot(String userId, UserAuthDTO authUser) {
    }
}
