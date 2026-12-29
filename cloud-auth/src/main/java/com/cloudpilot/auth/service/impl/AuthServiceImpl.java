package com.cloudpilot.auth.service.impl;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.api.system.enums.UserType;
import com.cloudpilot.api.system.feign.SystemUserApi;
import com.cloudpilot.auth.model.dto.LoginDTO;
import com.cloudpilot.auth.model.vo.AuthUserInfoVO;
import com.cloudpilot.auth.service.AuthService;
import com.cloudpilot.common.base.constant.AuthRedisKeys;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.security.config.SecurityProperties;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.common.security.model.TokenPair;
import com.cloudpilot.common.security.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Set;

/**
 * 认证服务实现
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SystemUserApi systemUserApi;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final StringRedisTemplate stringRedisTemplate;
    private final SecurityProperties securityProperties;

    @Override
    public TokenPair login(LoginDTO dto) {
        String account = StringUtils.trimToEmpty(dto.getAccount());
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(AuthRedisKeys.loginLock(account)))) {
            throw new BusinessException(CommonErrorEnum.LOGIN_LOCKED_ERROR);
        }
        Result<UserAuthDTO> result = systemUserApi.getByAccount(account);
        if (result == null || result.getCode() == null) {
            throw new BusinessException(CommonErrorEnum.SYSTEM_ERROR);
        }
        if (!Objects.equals(result.getCode(), CommonErrorEnum.SUCCESS.getCode())) {
            throw new BusinessException(result.getCode(), StringUtils.defaultIfBlank(result.getMessage(),
                    CommonErrorEnum.SYSTEM_ERROR.getMessage()));
        }
        UserAuthDTO user = result.getData();
        if (user == null) {
            throw new BusinessException(CommonErrorEnum.LOGIN_FAILED_ERROR);
        }
        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new BusinessException(CommonErrorEnum.ACCOUNT_DISABLED_ERROR);
        }
        if (!UserType.ADMIN.getCode().equals(user.getType())) {
            throw new BusinessException(CommonErrorEnum.NO_AUTH_ERROR, "该账号无权登录后台");
        }
        if (StringUtils.isBlank(user.getPassword()) || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            recordLoginFailure(account);
            throw new BusinessException(CommonErrorEnum.LOGIN_FAILED_ERROR);
        }
        clearLoginFailures(account);
        LoginUser loginUser = LoginUser.builder()
                .userId(user.getId())
                .account(user.getAccount())
                .userName(user.getUserName())
                .phone(user.getPhone())
                .gender(user.getGender())
                .avatar(user.getAvatar())
                .type(user.getType())
                .status(user.getStatus())
                .roles(user.getRoles() == null ? Set.of() : user.getRoles())
                .permissions(user.getPermissions() == null ? Set.of() : user.getPermissions())
                .build();
        return tokenService.createToken(loginUser);
    }

    @Override
    public TokenPair refresh(String refreshToken) {
        return tokenService.refresh(refreshToken);
    }

    @Override
    public void logout() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        tokenService.logout(loginUser.getUserId(), loginUser.getDeviceFingerprint());
    }

    @Override
    public void logoutAll() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        tokenService.logoutAll(loginUser.getUserId());
    }

    @Override
    public AuthUserInfoVO getCurrentUserInfo() {
        LoginUser loginUser = UserHolder.get();
        if (loginUser == null) {
            throw new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR);
        }
        AuthUserInfoVO vo = new AuthUserInfoVO();
        vo.setUserId(loginUser.getUserId());
        vo.setAccount(loginUser.getAccount());
        vo.setUserName(loginUser.getUserName());
        vo.setRoles(loginUser.getRoles() == null ? Set.of() : loginUser.getRoles());
        vo.setPermissions(loginUser.getPermissions() == null ? Set.of() : loginUser.getPermissions());
        return vo;
    }

    private void recordLoginFailure(String account) {
        String failKey = AuthRedisKeys.loginFail(account);
        Long failCount = stringRedisTemplate.opsForValue().increment(failKey);
        if (failCount == null) {
            return;
        }
        if (failCount == 1L) {
            stringRedisTemplate.expire(failKey, securityProperties.getLoginFailWindow());
        }
        if (failCount >= securityProperties.getLoginMaxFailCount()) {
            stringRedisTemplate.opsForValue().set(AuthRedisKeys.loginLock(account), "1",
                    securityProperties.getLoginLockDuration());
            stringRedisTemplate.delete(failKey);
            throw new BusinessException(CommonErrorEnum.LOGIN_LOCKED_ERROR);
        }
    }

    private void clearLoginFailures(String account) {
        stringRedisTemplate.delete(AuthRedisKeys.loginFail(account));
        stringRedisTemplate.delete(AuthRedisKeys.loginLock(account));
    }
}
