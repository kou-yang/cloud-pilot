package com.cloudpilot.system.service.impl;

import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.util.CollStreamUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.entity.SysRolePermission;
import com.cloudpilot.system.mapper.SysPermissionMapper;
import com.cloudpilot.system.model.dto.PermissionPageDTO;
import com.cloudpilot.system.model.dto.PermissionSaveDTO;
import com.cloudpilot.system.model.dto.PermissionUpdateDTO;
import com.cloudpilot.system.model.vo.PermissionDetailVO;
import com.cloudpilot.system.model.vo.PermissionPageVO;
import com.cloudpilot.system.service.SysPermissionService;
import com.cloudpilot.system.service.SysRolePermissionService;
import com.cloudpilot.system.session.LoginUserSessionService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 权限服务实现
 */
@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    private final SysRolePermissionService rolePermissionService;
    private final LoginUserSessionService sessionService;

    @Override
    public SysPermission save(PermissionSaveDTO dto) {
        if (getBy(SysPermission::getCode, dto.getCode(), SysPermission::getType, dto.getType()) != null) {
            throw new BusinessException(CommonErrorEnum.PARAMS_ERROR, "权限标识已存在");
        }
        SysPermission entity = new SysPermission();
        BeanUtils.copyProperties(dto, entity);
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(true);
        }
        if (!this.save(entity)) {
            throw new BusinessException(CommonErrorEnum.SAVE_ERROR);
        }
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(String id) {
        List<String> roleIds = CollStreamUtils.toList(
                rolePermissionService.listBy(SysRolePermission::getPermissionId, id),
                SysRolePermission::getRoleId);
        if (!this.removeById(id)) {
            throw new BusinessException(CommonErrorEnum.DELETE_ERROR);
        }
        rolePermissionService.removeBy(SysRolePermission::getPermissionId, id);
        sessionService.refreshByRoleIds(roleIds);
    }

    @Override
    public SysPermission update(PermissionUpdateDTO dto) {
        SysPermission old = getById(dto.getId());
        if (old == null) {
            throw new BusinessException(CommonErrorEnum.NOT_FOUND_ERROR);
        }
        SysPermission entity = new SysPermission();
        BeanUtils.copyProperties(dto, entity);
        if (!this.updateById(entity)) {
            throw new BusinessException(CommonErrorEnum.UPDATE_ERROR);
        }
        boolean changed = (StringUtils.isNotBlank(dto.getCode()) && !dto.getCode().equals(old.getCode()))
                || (dto.getStatus() != null && !Objects.equals(dto.getStatus(), old.getStatus()));
        if (changed) {
            sessionService.refreshByPermissionIds(List.of(dto.getId()));
        }
        return entity;
    }

    @Override
    public CommonPage<PermissionPageVO> page(PermissionPageDTO dto) {
        Page<SysPermission> page = dto.startMpPage(SysPermission.class);
        LambdaQueryChainWrapper<SysPermission> wrapper = lambdaQuery();
        wrapper.like(StringUtils.isNotBlank(dto.getName()), SysPermission::getName, dto.getName());
        wrapper.like(StringUtils.isNotBlank(dto.getCode()), SysPermission::getCode, dto.getCode());
        wrapper.eq(StringUtils.isNotBlank(dto.getType()), SysPermission::getType, dto.getType());
        wrapper.eq(dto.getStatus() != null, SysPermission::getStatus, dto.getStatus());
        wrapper.orderByAsc(SysPermission::getSort);
        page = wrapper.page(page);
        List<PermissionPageVO> records = CollStreamUtils.toList(page.getRecords(), entity -> {
            PermissionPageVO vo = new PermissionPageVO();
            BeanUtils.copyProperties(entity, vo);
            return vo;
        });
        return CommonPage.restPage(records, page.getTotal());
    }

    @Override
    public PermissionDetailVO getDetail(String id) {
        SysPermission entity = getById(id);
        if (entity == null) {
            return null;
        }
        PermissionDetailVO vo = new PermissionDetailVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    @Override
    public List<SysPermission> all(String type, Boolean status) {
        return lambdaQuery()
                .eq(StringUtils.isNotBlank(type), SysPermission::getType, type)
                .eq(status != null, SysPermission::getStatus, status)
                .orderByAsc(SysPermission::getSort)
                .list();
    }
}
