package com.cloudpilot.api.system.enums;

/**
 * 用户类型
 */
public enum UserType {

    ADMIN(0, "后台用户"),

    MOBILE(1, "移动端用户");

    private final Integer code;

    private final String desc;

    UserType(Integer code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
