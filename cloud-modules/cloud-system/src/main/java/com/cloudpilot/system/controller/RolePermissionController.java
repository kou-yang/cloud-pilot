package com.cloudpilot.system.controller;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.system.model.dto.DistributePermissionDTO;
import com.cloudpilot.system.service.SysRolePermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色权限管理接口
 */
@Tag(name = "[后台] sys-角色权限管理")
@RestController
@RequestMapping("/system/rolePermission")
@RequiredArgsConstructor
public class RolePermissionController {

    private final SysRolePermissionService rolePermissionService;

    @Operation(summary = "分配权限")
    @PreAuth("hasPermission('rolePerm:distribute')")
    @PostMapping("/distribute")
    public Result<Void> distribute(@Validated @RequestBody DistributePermissionDTO dto) {
        rolePermissionService.distributePermissions(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "查询角色权限")
    @PreAuth("hasPermission('rolePerm:permissions')")
    @GetMapping("/permissions")
    public Result<List<String>> listRolePermissions(@RequestParam String roleId, @RequestParam String type) {
        List<String> permissionIds = rolePermissionService.listPermissionIds(roleId, type);
        return ResultUtils.success(permissionIds);
    }
}
