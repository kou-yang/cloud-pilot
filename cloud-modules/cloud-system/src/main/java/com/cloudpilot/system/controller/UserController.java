package com.cloudpilot.system.controller;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.data.model.response.CommonPage;
import com.cloudpilot.common.security.annotation.Inner;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.web.model.request.PrimaryKeyDTO;
import com.cloudpilot.system.model.dto.*;
import com.cloudpilot.system.model.vo.UserDetailVO;
import com.cloudpilot.system.model.vo.UserInfoVO;
import com.cloudpilot.system.model.vo.UserPageVO;
import com.cloudpilot.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 用户管理接口
 */
@Tag(name = "[后台] sys-用户管理")
@RestController
@RequestMapping("/system/user")
@RequiredArgsConstructor
public class UserController {

    private final SysUserService userService;

    @Inner
    @Operation(summary = "根据账号查询用户认证信息（服务间内部调用）")
    @GetMapping("/account/{account}")
    public Result<UserAuthDTO> getByAccount(@PathVariable("account") String account) {
        return ResultUtils.success(userService.getAuthUserByAccount(account));
    }

    @Operation(summary = "保存")
    @PreAuth("hasPermission('user:save')")
    @PostMapping("/save")
    public Result<Void> save(@Validated @RequestBody UserSaveDTO dto) {
        userService.save(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "删除")
    @PreAuth("hasPermission('user:delete')")
    @PostMapping("/delete")
    public Result<Void> delete(@Validated @RequestBody PrimaryKeyDTO dto) {
        userService.remove(dto.id());
        return ResultUtils.success();
    }

    @Operation(summary = "更新")
    @PreAuth("hasPermission('user:update')")
    @PostMapping("/update")
    public Result<Void> update(@Validated @RequestBody UserUpdateDTO dto) {
        userService.update(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "分页查询")
    @PreAuth("hasPermission('user:page')")
    @PostMapping("/page")
    public Result<CommonPage<UserPageVO>> page(@Validated @RequestBody UserPageDTO dto) {
        return ResultUtils.success(userService.page(dto));
    }

    @Operation(summary = "详情")
    @PreAuth("hasPermission('user:detail')")
    @GetMapping("/detail/{id}")
    public Result<UserDetailVO> getDetail(@PathVariable String id) {
        return ResultUtils.success(userService.getDetail(id));
    }

    @Operation(summary = "当前用户信息")
    @GetMapping("/info")
    public Result<UserInfoVO> getCurrentUserInfo() {
        return ResultUtils.success(userService.getCurrentUserInfo());
    }

    @Operation(summary = "修改密码")
    @PostMapping("/changePassword")
    public Result<Void> changePassword(@Validated @RequestBody UserChangePasswordDTO dto) {
        userService.changePassword(dto);
        return ResultUtils.success();
    }

    @Operation(summary = "重置密码")
    @PreAuth("hasPermission('user:resetPassword')")
    @PostMapping("/resetPassword")
    public Result<Void> resetPassword(@Validated @RequestBody UserResetPasswordDTO dto) {
        userService.resetPassword(dto);
        return ResultUtils.success();
    }
}
