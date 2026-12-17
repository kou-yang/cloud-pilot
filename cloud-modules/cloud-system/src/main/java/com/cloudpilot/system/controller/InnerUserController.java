package com.cloudpilot.system.controller;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.system.service.SysUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部用户接口，供认证服务调用
 */
@Tag(name = "[内部] sys-用户认证")
@RestController
@RequestMapping("/inner/user")
@RequiredArgsConstructor
public class InnerUserController {

    private final SysUserService userService;

    @Operation(summary = "根据账号查询用户认证信息")
    @GetMapping("/account/{account}")
    public Result<UserAuthDTO> getByAccount(@PathVariable("account") String account) {
        return ResultUtils.success(userService.getAuthUserByAccount(account));
    }
}
