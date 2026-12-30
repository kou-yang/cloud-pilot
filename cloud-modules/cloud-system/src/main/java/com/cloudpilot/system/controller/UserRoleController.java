package com.cloudpilot.system.controller;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.system.model.dto.DistributeRoleDTO;
import com.cloudpilot.system.service.SysUserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户角色管理接口
 */
@Tag(name = "[后台] sys-用户角色管理")
@RestController
@RequestMapping("/system/userRole")
@RequiredArgsConstructor
public class UserRoleController {

    private final SysUserRoleService userRoleService;

    @Operation(summary = "分配角色")
    @PreAuth("hasPermission('userRole:distribute')")
    @PostMapping("/distribute")
    public Result<Void> distribute(@Validated @RequestBody DistributeRoleDTO dto) {
        userRoleService.distributeRoles(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "查询用户角色")
    @PreAuth("hasPermission('userRole:roles')")
    @GetMapping("/roles/{userId}")
    public Result<List<String>> listUserRoles(@PathVariable String userId) {
        List<String> roleIds = userRoleService.listRoleIdsByUserId(userId);
        return ResultUtils.success(roleIds);
    }
}
