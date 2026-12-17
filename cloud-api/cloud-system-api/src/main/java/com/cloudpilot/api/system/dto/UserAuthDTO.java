package com.cloudpilot.api.system.dto;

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
public class UserAuthDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String account;

    private String password;

    private String userName;

    private Integer type;

    private Boolean status;

    private Set<String> roles;

    private Set<String> permissions;
}
