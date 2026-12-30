package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.api.system.enums.UserType;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.SysUser;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysUserMapper;
import com.cloudpilot.system.model.dto.*;
import com.cloudpilot.system.model.vo.UserDetailVO;
import com.cloudpilot.system.model.vo.UserInfoVO;
import com.cloudpilot.system.model.vo.UserPageVO;
import com.cloudpilot.system.service.SysUserRoleService;
import com.cloudpilot.system.service.SysUserService;
import com.cloudpilot.system.session.LoginUserSessionService;
import com.cloudpilot.system.support.UserAuthAssembler;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 用户服务实现
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private static final String BUILT_IN_ADMIN_ID = "1";

    private final SysUserRoleService userRoleService;
    private final LoginUserSessionService sessionService;
    private final UserAuthAssembler authAssembler;
    private final PasswordEncoder passwordEncoder;

    @Override
    public SysUser save(UserSaveDTO dto) {
        if (getBy(SysUser::getAccount, dto.getAccount()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "账号已存在");
        }
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        entity.setPassword(passwordEncoder.encode(dto.getPassword()));
        entity.setType(UserType.ADMIN.getCode());
        entity.setStatus(true);
        if (!this.save(entity)) {
            throw new BusinessException(CommonErrorEnum.SAVE_ERROR);
        }
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(String id) {
        checkNotBuiltInAdmin(id, "删除");
        LoginUser current = UserHolder.get();
        if (current != null && Objects.equals(current.getUserId(), id)) {
            throw new BusinessException(CommonErrorEnum.OPERATION_ERROR, "不能删除当前登录用户");
        }
        if (!this.removeById(id)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
        userRoleService.removeBy(SysUserRole::getUserId, id);
        sessionService.refreshByUserIds(List.of(id));
    }

    @Override
    public SysUser update(UserUpdateDTO dto) {
        if (Boolean.FALSE.equals(dto.getStatus())) {
            checkNotBuiltInAdmin(dto.getId(), "禁用");
            LoginUser current = UserHolder.get();
            if (current != null && Objects.equals(current.getUserId(), dto.getId())) {
                throw new BusinessException(CommonErrorEnum.OPERATION_ERROR, "不能禁用当前登录用户");
            }
        }
        SysUser old = getById(dto.getId());
        if (old == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        SysUser entity = new SysUser();
        BeanUtils.copyProperties(dto, entity);
        if (!this.updateById(entity)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
        sessionService.refreshByUserIds(List.of(dto.getId()));
        return entity;
    }

    @Override
    public CommonPage<UserPageVO> page(UserPageDTO dto) {
        Page<SysUser> page = dto.startMpPage(SysUser.class);
        LambdaQueryChainWrapper<SysUser> wrapper = lambdaQuery();
        wrapper.like(StringUtils.isNotBlank(dto.getAccount()), SysUser::getAccount, dto.getAccount());
        wrapper.like(StringUtils.isNotBlank(dto.getUserName()), SysUser::getUserName, dto.getUserName());
        wrapper.like(StringUtils.isNotBlank(dto.getPhone()), SysUser::getPhone, dto.getPhone());
        page = wrapper.page(page);
        List<UserPageVO> records = CollStreamUtils.toList(page.getRecords(), entity -> {
            UserPageVO vo = new UserPageVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        });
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
        SysUser user = getBy(SysUser::getAccount, account);
        return user == null ? null : authAssembler.assemble(user);
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        UserInfoVO vo = new UserInfoVO();
        BeanUtils.copyProperties(loginUser, vo);
        vo.setId(loginUser.getUserId());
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
        // 密码修改后强制下线所有设备，并清理登录失败锁定状态
        sessionService.removeAllSessions(user.getId());
        sessionService.clearLoginFailures(user.getAccount());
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
        // 重置密码后强制下线所有设备，并清理登录失败锁定状态
        sessionService.removeAllSessions(user.getId());
        sessionService.clearLoginFailures(user.getAccount());
    }

    private void checkNotBuiltInAdmin(String id, String action) {
        if (BUILT_IN_ADMIN_ID.equals(id)) {
            throw new BusinessException(CommonErrorEnum.OPERATION_ERROR, "内置管理员不允许" + action);
        }
    }
}
