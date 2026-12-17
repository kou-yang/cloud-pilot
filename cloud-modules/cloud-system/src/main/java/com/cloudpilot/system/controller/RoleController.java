package com.cloudpilot.system.controller;

import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.web.model.request.PrimaryKeyDTO;
import com.cloudpilot.system.entity.SysRole;
import com.cloudpilot.system.model.dto.RolePageDTO;
import com.cloudpilot.system.model.dto.RoleSaveDTO;
import com.cloudpilot.system.model.dto.RoleUpdateDTO;
import com.cloudpilot.system.model.vo.RoleDetailVO;
import com.cloudpilot.system.model.vo.RolePageVO;
import com.cloudpilot.system.service.SysRoleService;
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
 * 角色管理接口
 */
@Tag(name = "[后台] sys-角色管理")
@RestController
@RequestMapping("/admin/role")
@RequiredArgsConstructor
public class RoleController {

    private final SysRoleService roleService;

    @Operation(summary = "保存")
    @PreAuth("hasPermission('role:save')")
    @PostMapping("/save")
    public Result<Void> save(@Validated @RequestBody RoleSaveDTO dto) {
        roleService.save(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "删除")
    @PreAuth("hasPermission('role:delete')")
    @PostMapping("/delete")
    public Result<Void> delete(@Validated @RequestBody PrimaryKeyDTO dto) {
        roleService.remove(dto.id());
        return ResultUtils.success();
    }

    @Operation(summary = "更新")
    @PreAuth("hasPermission('role:update')")
    @PostMapping("/update")
    public Result<Void> update(@Validated @RequestBody RoleUpdateDTO dto) {
        roleService.update(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "分页查询")
    @PreAuth("hasPermission('role:page')")
    @PostMapping("/page")
    public Result<CommonPage<RolePageVO>> page(@Validated @RequestBody RolePageDTO dto) {
        return ResultUtils.success(roleService.page(dto));
    }

    @Operation(summary = "详情")
    @PreAuth("hasPermission('role:detail')")
    @GetMapping("/detail/{id}")
    public Result<RoleDetailVO> getDetail(@PathVariable String id) {
        return ResultUtils.success(roleService.getDetail(id));
    }

    @Operation(summary = "查询全部")
    @PreAuth("hasPermission('role:all')")
    @GetMapping("/all")
    public Result<List<SysRole>> listAll() {
        return ResultUtils.success(roleService.list());
    }
}
