package com.cloudpilot.common.security.model;

import com.cloudpilot.api.system.dto.UserAuthDTO;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LoginUserTest {

    @Test
    void shouldBuildFromAuthUser() {
        UserAuthDTO authUser = UserAuthDTO.builder()
                .id("1")
                .account("admin")
                .password("secret")
                .userName("管理员")
                .phone("13800000000")
                .gender(true)
                .avatar("/avatar.png")
                .type(0)
                .status(true)
                .roles(Set.of("admin"))
                .permissions(Set.of("user:list"))
                .build();

        LoginUser loginUser = LoginUser.from(authUser);

        assertThat(loginUser).isNotNull();
        assertThat(loginUser.getUserId()).isEqualTo("1");
        assertThat(loginUser.getAccount()).isEqualTo("admin");
        assertThat(loginUser.getUserName()).isEqualTo("管理员");
        assertThat(loginUser.getPhone()).isEqualTo("13800000000");
        assertThat(loginUser.getGender()).isTrue();
        assertThat(loginUser.getAvatar()).isEqualTo("/avatar.png");
        assertThat(loginUser.getType()).isEqualTo(0);
        assertThat(loginUser.getStatus()).isTrue();
        assertThat(loginUser.getRoles()).containsExactly("admin");
        assertThat(loginUser.getPermissions()).containsExactly("user:list");
    }

    @Test
    void shouldApplyUserInfoPreservingUserIdAndDeviceFingerprint() {
        LoginUser cached = LoginUser.builder()
                .userId("1")
                .deviceFingerprint("fp-1")
                .build();
        UserAuthDTO authUser = UserAuthDTO.builder()
                .id("2")
                .account("new-account")
                .password("secret")
                .userName("新用户名")
                .status(false)
                .build();

        cached.applyUserInfo(authUser);

        assertThat(cached.getUserId()).isEqualTo("1");
        assertThat(cached.getDeviceFingerprint()).isEqualTo("fp-1");
        assertThat(cached.getAccount()).isEqualTo("new-account");
        assertThat(cached.getUserName()).isEqualTo("新用户名");
        assertThat(cached.getStatus()).isFalse();
        assertThat(cached.getRoles()).isEmpty();
        assertThat(cached.getPermissions()).isEmpty();
    }

    @Test
    void shouldCopyAllFieldsWhenChangingDeviceFingerprint() {
        LoginUser original = LoginUser.builder()
                .userId("1")
                .account("admin")
                .userName("管理员")
                .roles(Set.of("admin"))
                .permissions(Set.of("user:list"))
                .build();

        LoginUser copied = original.withDeviceFingerprint("fp-2");

        assertThat(copied.getDeviceFingerprint()).isEqualTo("fp-2");
        assertThat(copied.getUserId()).isEqualTo("1");
        assertThat(copied.getAccount()).isEqualTo("admin");
        assertThat(copied.getUserName()).isEqualTo("管理员");
        assertThat(copied.getRoles()).containsExactly("admin");
        assertThat(copied.getPermissions()).containsExactly("user:list");
    }
}
