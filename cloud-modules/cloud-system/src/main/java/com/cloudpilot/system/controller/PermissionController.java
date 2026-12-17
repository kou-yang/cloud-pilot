package com.cloudpilot.system.controller;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.web.model.request.PrimaryKeyDTO;
import com.cloudpilot.system.entity.SysPermission;
import com.cloudpilot.system.model.dto.PermissionPageDTO;
import com.cloudpilot.system.model.dto.PermissionSaveDTO;
import com.cloudpilot.system.model.dto.PermissionUpdateDTO;
import com.cloudpilot.system.model.vo.PermissionDetailVO;
import com.cloudpilot.system.model.vo.PermissionPageVO;
import com.cloudpilot.system.service.SysPermissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 权限管理接口
 */
@Tag(name = "[后台] sys-权限管理")
@RestController
@RequestMapping("/admin/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final SysPermissionService permissionService;

    @Operation(summary = "保存")
    @PreAuth("hasPermission('perm:save')")
    @PostMapping("/save")
    public Result<Void> save(@Validated @RequestBody PermissionSaveDTO dto) {
        permissionService.save(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "删除")
    @PreAuth("hasPermission('perm:delete')")
    @PostMapping("/delete")
    public Result<Void> delete(@Validated @RequestBody PrimaryKeyDTO dto) {
        permissionService.remove(dto.id());
        return ResultUtils.success();
    }

    @Operation(summary = "更新")
    @PreAuth("hasPermission('perm:update')")
    @PostMapping("/update")
    public Result<Void> update(@Validated @RequestBody PermissionUpdateDTO dto) {
        permissionService.update(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "分页查询")
    @PreAuth("hasPermission('perm:page')")
    @PostMapping("/page")
    public Result<CommonPage<PermissionPageVO>> page(@Validated @RequestBody PermissionPageDTO dto) {
        return ResultUtils.success(permissionService.page(dto));
    }

    @Operation(summary = "详情")
    @PreAuth("hasPermission('perm:detail')")
    @GetMapping("/detail/{id}")
    public Result<PermissionDetailVO> getDetail(@PathVariable String id) {
        return ResultUtils.success(permissionService.getDetail(id));
    }

    @Operation(summary = "查询全部")
    @PreAuth("hasPermission('perm:all')")
    @GetMapping("/all")
    public Result<List<SysPermission>> listAll(String type, Boolean status) {
        return ResultUtils.success(permissionService.all(type, status));
    }
}
