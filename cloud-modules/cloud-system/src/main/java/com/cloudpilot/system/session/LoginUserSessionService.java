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
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * 登录会话同步服务：角色、权限或用户信息变更后，同步更新 Redis 中的登录会话
 */
@Service
@RequiredArgsConstructor
public class LoginUserSessionService {

    private static final List<String> SESSION_KEY_PREFIXES = List.of(
            AuthRedisKeys.ACCESS_TOKEN_PREFIX, AuthRedisKeys.REFRESH_TOKEN_PREFIX, AuthRedisKeys.LOGIN_USER_PREFIX);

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
        CollStreamUtils.toDistinctList(userIds, Function.identity()).forEach(this::refreshUserSessions);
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
        if (StringUtils.isBlank(userId)) {
            return;
        }
        SESSION_KEY_PREFIXES.forEach(prefix ->
                redisService.scan(prefix + userId + ":*", 100).forEach(redisService::delete));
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

    private void refreshUserSessions(String userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null || Boolean.FALSE.equals(user.getStatus())) {
            // 用户已删除或已禁用，清理其全部会话
            removeAllSessions(userId);
            return;
        }
        List<String> sessionKeys = redisService.scan(AuthRedisKeys.LOGIN_USER_PREFIX + userId + ":*", 100);
        if (sessionKeys.isEmpty()) {
            return;
        }
        UserAuthDTO authUser = authAssembler.assemble(user);
        for (String key : sessionKeys) {
            LoginUser cached = redisService.get(key, LoginUser.class);
            if (cached == null) {
                continue;
            }
            Long ttlSeconds = redisService.getExpire(key, TimeUnit.SECONDS);
            if (ttlSeconds == null || ttlSeconds == -2) {
                continue;
            }
            applyUserInfo(cached, authUser);
            if (ttlSeconds > 0) {
                redisService.set(key, cached, Duration.ofSeconds(ttlSeconds));
            } else if (ttlSeconds == -1) {
                redisService.set(key, cached);
            }
        }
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
}
