package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.api.system.enums.UserType;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.*;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.model.dto.*;
import com.cloudpilot.system.model.vo.UserDetailVO;
import com.cloudpilot.system.model.vo.UserInfoVO;
import com.cloudpilot.system.model.vo.UserPageVO;
import com.cloudpilot.system.service.*;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final SysUserRoleService userRoleService;
    private final SysRoleService roleService;
    private final SysRolePermissionService rolePermissionService;
    private final SysPermissionService permissionService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public SysUser save(UserSaveDTO dto) {
        if (getByAccount(dto.getAccount()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "账号已存在");
        }
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        entity.setType(UserType.ADMIN.getCode());
        entity.setStatus(true);
        this.save(entity);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(String id) {
        if (!this.removeById(id)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
        userRoleService.removeBy(SysUserRole::getUserId, id);
    }

    @Override
    public SysUser update(UserUpdateDTO dto) {
        SysUser old = getById(dto.getId());
        if (old == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        if (StringUtils.isNotBlank(dto.getAccount()) && !dto.getAccount().equals(old.getAccount())
                && getByAccount(dto.getAccount()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "账号已存在");
        }
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        if (!this.updateById(entity)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
        return entity;
    }

    @Override
    public CommonPage<UserPageVO> page(UserPageDTO dto) {
        Page<SysUser> page = dto.startMpPage(SysUser.class);
        page = lambdaQuery()
                .like(StringUtils.isNotBlank(dto.getAccount()), SysUser::getAccount, dto.getAccount())
                .like(StringUtils.isNotBlank(dto.getUserName()), SysUser::getUserName, dto.getUserName())
                .like(StringUtils.isNotBlank(dto.getPhone()), SysUser::getPhone, dto.getPhone())
                .page(page);
        List<UserPageVO> records = page.getRecords().stream().map(entity -> {
            UserPageVO vo = new UserPageVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        }).toList();
        return CommonPage.restPage(records, page.getTotal());
    }

    @Override
    public UserDetailVO getDetail(String id) {
        SysUser entity = getById(id);
        if (entity == null) {
            return null;
        }
        UserDetailVO vo = new UserDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public UserAuthDTO getAuthUserByAccount(String account) {
        SysUser user = baseMapper.selectOne(Wrappers.<SysUser>lambdaQuery().eq(SysUser::getAccount, account));
        if (user == null) {
            return null;
        }
        List<SysUserRole> userRoles = userRoleService.listBy(SysUserRole::getUserId, user.getId());
        Set<String> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toSet());
        Set<String> roleCodes = roleIds.isEmpty() ? Set.of()
                : roleService.listByIds(roleIds).stream().map(SysRole::getCode).collect(Collectors.toSet());
        Set<String> permissionCodes = Set.of();
        if (!roleIds.isEmpty()) {
            List<SysRolePermission> rolePermissions = rolePermissionService.listIn(SysRolePermission::getRoleId, roleIds);
            Set<String> permissionIds = rolePermissions.stream()
                    .map(SysRolePermission::getPermissionId)
                    .collect(Collectors.toSet());
            if (!permissionIds.isEmpty()) {
                permissionCodes = permissionService.listIn(SysPermission::getId, permissionIds).stream()
                        .filter(permission -> Boolean.TRUE.equals(permission.getStatus()))
                        .map(SysPermission::getCode)
                        .collect(Collectors.toSet());
            }
        }
        return UserAuthDTO.builder()
                .id(user.getId())
                .account(user.getAccount())
                .password(user.getPassword())
                .userName(user.getUserName())
                .type(user.getType())
                .status(user.getStatus())
                .roles(roleCodes)
                .permissions(permissionCodes)
                .build();
    }

    @Override
    public List<SysPermission> listUserPermissions(String userId, String type) {
        if (StringUtils.isBlank(userId)) {
            return List.of();
        }
        List<SysUserRole> userRoles = userRoleService.listBy(SysUserRole::getUserId, userId);
        if (userRoles.isEmpty()) {
            return List.of();
        }
        List<String> roleIds = userRoles.stream().map(SysUserRole::getRoleId).distinct().toList();
        List<SysRolePermission> rolePermissions = rolePermissionService.listIn(SysRolePermission::getRoleId, roleIds);
        List<String> permissionIds = rolePermissions.stream()
                .filter(rolePermission -> StringUtils.isBlank(type) || type.equals(rolePermission.getType()))
                .map(SysRolePermission::getPermissionId)
                .distinct()
                .toList();
        if (permissionIds.isEmpty()) {
            return List.of();
        }
        return permissionService.listIn(SysPermission::getId, permissionIds).stream()
                .filter(permission -> StringUtils.isBlank(type) || type.equals(permission.getType()))
                .filter(permission -> Boolean.TRUE.equals(permission.getStatus()))
                .sorted(Comparator.comparing(SysPermission::getSort, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        SysUser user = getById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(user, vo);
        vo.setRoles(loginUser.getRoles() == null ? Set.of() : loginUser.getRoles());
        vo.setPermissions(loginUser.getPermissions() == null ? Set.of() : loginUser.getPermissions());
        return vo;
    }

    @Override
    public void changePassword(UserChangePasswordDTO dto) {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        SysUser user = getById(loginUser.getUserId());
        if (user == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        if (StringUtils.isBlank(user.getPassword())
                || !passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "原密码错误");
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        if (!this.updateById(update)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
    }

    @Override
    public void resetPassword(UserResetPasswordDTO dto) {
        SysUser user = getById(dto.getUserId());
        if (user == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        if (!this.updateById(update)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
    }
}
