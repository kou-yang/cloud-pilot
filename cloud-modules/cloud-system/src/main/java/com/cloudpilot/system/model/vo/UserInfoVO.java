package com.cloudpilot.system.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Set;

/**
 * 当前登录用户信息
 */
@Data
@Schema(description = "当前登录用户信息")
public class UserInfoVO {

    @Schema(description = "主键id")
    private String id;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "性别")
    private Boolean gender;

    @Schema(description = "头像地址")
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
