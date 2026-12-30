package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.entity.SysUserRole;
import com.cloudpilot.system.mapper.SysRoleMapper;
import com.cloudpilot.system.model.dto.RolePageDTO;
import com.cloudpilot.system.model.dto.RoleSaveDTO;
import com.cloudpilot.system.model.dto.RoleUpdateDTO;
import com.cloudpilot.system.model.vo.RoleDetailVO;
import com.cloudpilot.system.model.vo.RolePageVO;
import com.cloudpilot.system.service.SysRolePermissionService;
import com.cloudpilot.system.service.SysRoleService;
import com.cloudpilot.system.service.SysUserRoleService;
import com.cloudpilot.system.session.LoginUserSessionService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRolePermissionService rolePermissionService;
    private final SysUserRoleService userRoleService;
    private final LoginUserSessionService sessionService;

    @Override
    public SysRole save(RoleSaveDTO dto) {
        if (getBy(SysRole::getCode, dto.getCode()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "角色编码已存在");
        }
        SysRole entity = new SysRole();
        BeanUtils.copyProperties(dto, entity);
        if (!this.save(entity)) {
            throw new BusinessException(CommonErrorEnum.SAVE_ERROR);
        }
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(String id) {
        List<String> userIds = CollStreamUtils.toList(
                userRoleService.listBy(SysUserRole::getRoleId, id), SysUserRole::getUserId);
        if (!this.removeById(id)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
        rolePermissionService.removeBy(SysRolePermission::getRoleId, id);
        userRoleService.removeBy(SysUserRole::getRoleId, id);
        sessionService.refreshByUserIds(userIds);
    }

    @Override
    public SysRole update(RoleUpdateDTO dto) {
        SysRole old = getById(dto.getId());
        if (old == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        boolean codeChanged = StringUtils.isNotBlank(dto.getCode()) && !dto.getCode().equals(old.getCode());
        if (codeChanged && getBy(SysRole::getCode, dto.getCode()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "角色编码已存在");
        }
        SysRole entity = new SysRole();
        BeanUtils.copyProperties(dto, entity);
        if (!this.updateById(entity)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
        if (codeChanged) {
            sessionService.refreshByRoleIds(List.of(dto.getId()));
        }
        return entity;
    }

    @Override
    public CommonPage<RolePageVO> page(RolePageDTO dto) {
        Page<SysRole> page = dto.startMpPage(SysRole.class);
        LambdaQueryChainWrapper<SysRole> wrapper = lambdaQuery();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), SysRole::getName, dto.getName());
        wrapper.like(StringUtils.isNotBlank(dto.getCode()), SysRole::getCode, dto.getCode());
        page = wrapper.page(page);
        List<RolePageVO> records = CollStreamUtils.toList(page.getRecords(), entity -> {
            RolePageVO vo = new RolePageVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        });
        return CommonPage.restPage(records, page.getTotal());
    }

    @Override
    public RoleDetailVO getDetail(String id) {
        SysRole entity = getById(id);
        if (entity == null) {
            return null;
        }
        RoleDetailVO vo = new RoleDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }
}
