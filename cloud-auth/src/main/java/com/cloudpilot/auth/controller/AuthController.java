package com.cloudpilot.auth.controller;

import com.cloudpilot.auth.model.dto.LoginDTO;
import com.cloudpilot.auth.model.dto.RefreshTokenDTO;
import com.cloudpilot.auth.model.vo.AuthUserInfoVO;
import com.cloudpilot.auth.service.AuthService;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import com.cloudpilot.common.log.annotation.SysLog;
import com.cloudpilot.common.redis.annotation.RateLimiter;
import com.cloudpilot.common.security.model.TokenPair;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证接口
 */
@Tag(name = "[认证] 登录认证")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "登录")
    @SysLog(module = "认证", operation = "登录")
    @RateLimiter(time = 60L, count = 10)
    @PostMapping("/login")
    public Result<TokenPair> login(@Validated @RequestBody LoginDTO dto) {
        TokenPair tokenPair = authService.login(dto);
        return ResultUtils.success(tokenPair);
    }

    @Operation(summary = "刷新令牌")
    @PostMapping("/refresh")
    public Result<TokenPair> refresh(@Validated @RequestBody RefreshTokenDTO dto) {
        TokenPair tokenPair = authService.refresh(dto.getRefreshToken());
        return ResultUtils.success(tokenPair);
    }

    @Operation(summary = "登出")
    @SysLog(module = "认证", operation = "登出")
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout();
        return ResultUtils.success();
    }

    @Operation(summary = "退出全部设备")
    @SysLog(module = "认证", operation = "退出全部设备")
    @PostMapping("/logoutAll")
    public Result<Void> logoutAll() {
        authService.logoutAll();
        return ResultUtils.success();
    }

    @Operation(summary = "当前登录用户信息")
    @GetMapping("/info")
    public Result<AuthUserInfoVO> getCurrentUserInfo() {
        AuthUserInfoVO userInfo = authService.getCurrentUserInfo();
        return ResultUtils.success(userInfo);
    }
}
