package com.cloudpilot.common.security.model;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.BeanUtils;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collections;
import java.util.Set;

/**
 * 登录用户信息（登录时写入 Redis 会话，请求期间直接从 Redis 读取）
 */
@Data
@Builder(toBuilder = true)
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

    /**
     * 由认证用户信息构建登录用户（不包含设备指纹与密码）
     */
    public static LoginUser from(UserAuthDTO authUser) {
        if (authUser == null) {
            return null;
        }
        LoginUser loginUser = new LoginUser();
        loginUser.setUserId(authUser.getId());
        loginUser.applyUserInfo(authUser);
        return loginUser;
    }

    /**
     * 用认证用户信息刷新当前登录用户（保留 userId 与设备指纹等会话字段）
     * <p>同名字段按属性名自动拷贝，源 DTO 与 LoginUser 后续新增同名字段（如 tenantId）无需再改这里；
     * password 等 LoginUser 中不存在的字段不会被拷贝。</p>
     */
    public void applyUserInfo(UserAuthDTO authUser) {
        if (authUser == null) {
            return;
        }
        BeanUtils.copyProperties(authUser, this);
        this.roles = authUser.getRoles() == null ? Collections.emptySet() : authUser.getRoles();
        this.permissions = authUser.getPermissions() == null ? Collections.emptySet() : authUser.getPermissions();
    }

    /**
     * 基于当前对象复制一份并替换设备指纹，避免新增字段时漏拷贝
     */
    public LoginUser withDeviceFingerprint(String deviceFingerprint) {
        return toBuilder().deviceFingerprint(deviceFingerprint).build();
    }
}
