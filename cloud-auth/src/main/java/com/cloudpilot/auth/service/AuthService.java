package com.cloudpilot.auth.service;

import com.cloudpilot.auth.model.dto.LoginDTO;
import com.cloudpilot.auth.model.vo.AuthUserInfoVO;
import com.cloudpilot.common.security.model.TokenPair;

/**
 * 认证服务
 */
public interface AuthService {

    /**
     * 登录并签发访问令牌和刷新令牌
     */
    TokenPair login(LoginDTO dto);

    /**
     * 使用刷新令牌换取新的令牌对
     */
    TokenPair refresh(String refreshToken);

    /**
     * 注销当前设备登录状态
     */
    void logout();

    /**
     * 注销当前用户全部设备的登录状态
     */
    void logoutAll();

    /**
     * 查询当前登录用户信息
     */
    AuthUserInfoVO getCurrentUserInfo();
}
