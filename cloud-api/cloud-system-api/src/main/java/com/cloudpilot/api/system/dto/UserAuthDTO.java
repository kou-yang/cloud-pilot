package com.cloudpilot.api.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Set;

/**
 * 认证服务所需的用户信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "认证服务所需的用户信息")
public class UserAuthDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户id")
    private String id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "密码哈希")
    private String password;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别")
    private Boolean gender;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "用户类型：0-后台，1-移动端")
    private Integer type;

    @Schema(description = "状态：true-启用，false-禁用")
    private Boolean status;

    @Schema(description = "角色编码集合")
    private Set<String> roles;

    @Schema(description = "权限标识集合")
    private Set<String> permissions;
}
