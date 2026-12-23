package com.cloudpilot.common.security.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * 登录用户信息（登录时写入 Redis 会话，请求期间直接从 Redis 读取）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "登录用户信息")
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户id")
    private String userId;

    @Schema(description = "账号")
    private String account;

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

    @Schema(description = "设备指纹，每次登录生成（暂未接入真实设备指纹采集）")
    private String deviceFingerprint;

    @Schema(description = "角色编码集合")
    @Builder.Default
    private Set<String> roles = Collections.emptySet();

    @Schema(description = "权限标识集合")
    @Builder.Default
    private Set<String> permissions = Collections.emptySet();
}
