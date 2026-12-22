package com.cloudpilot.api.system.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户类型
 */
@Getter
@AllArgsConstructor
public enum UserType {

    ADMIN(0, "后台用户"),

    MOBILE(1, "移动端用户");

    private final Integer code;

    private final String desc;
}
