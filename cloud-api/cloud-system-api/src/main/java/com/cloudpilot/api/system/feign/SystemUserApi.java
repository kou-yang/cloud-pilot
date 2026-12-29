package com.cloudpilot.api.system.feign;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import com.cloudpilot.common.base.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 系统服务用户接口（服务间内部调用）
 */
@FeignClient(name = "cloud-system", contextId = "systemUserApi", path = "/system/user")
public interface SystemUserApi {

    /**
     * 根据账号查询用户信息、角色和权限
     *
     * @param account 账号
     * @return 用户认证信息
     */
    @GetMapping("/account/{account}")
    Result<UserAuthDTO> getByAccount(@PathVariable("account") String account);
}
