package com.cloudpilot.common.security.model;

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
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String userId;

    private String account;

    private String userName;

    private String phone;

    private Boolean gender;

    private String avatar;

    /**
     * 用户类型：0-后台，1-移动端
     */
    private Integer type;

    /**
     * 状态：true-启用，false-禁用
     */
    private Boolean status;

    /**
     * 设备指纹，每次登录生成（暂未接入真实设备指纹采集）
     */
    private String deviceFingerprint;

    @Builder.Default
    private Set<String> roles = Collections.emptySet();

    @Builder.Default
    private Set<String> permissions = Collections.emptySet();
}
