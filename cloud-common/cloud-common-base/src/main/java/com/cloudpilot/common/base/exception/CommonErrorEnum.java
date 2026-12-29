package com.cloudpilot.common.base.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 通用错误码
 *
 * <p>编码约定：</p>
 * <ul>
 *     <li>200：成功</li>
 *     <li>5xx：系统级错误</li>
 *     <li>7xx：通用框架级错误（参数校验、限流、锁、幂等）</li>
 *     <li>400xx：脚手架通用错误（认证、权限、会话、通用 CRUD）</li>
 *     <li>业务模块错误码请实现 {@link ErrorEnum} 并使用独立码段</li>
 * </ul>
 */
@Getter
@AllArgsConstructor
public enum CommonErrorEnum implements ErrorEnum {

    // 成功
    SUCCESS(200, "成功"),

    // 系统级错误
    SYSTEM_ERROR(500, "系统内部异常"),

    // 通用框架级错误
    PARAM_VALIDATION_ERROR(700, "参数校验失败"),
    VISIT_FREQUENTLY_ERROR(701, "请求过于频繁，请稍后再试"),
    LOCK_LIMIT_ERROR(702, "操作正在处理中，请稍后再试"),
    REPEAT_SUBMIT_ERROR(703, "重复提交"),

    // 认证、权限、会话与通用业务错误
    NOT_LOGIN_ERROR(40001, "未登录"),
    LOGIN_FAILED_ERROR(40002, "账号或密码错误"),
    ACCOUNT_DISABLED_ERROR(40003, "账号被禁用"),
    NO_AUTH_ERROR(40005, "无权限"),
    PARAMS_ERROR(40006, "请求参数错误"),
    NOT_FOUND_ERROR(40007, "请求数据不存在"),
    OPERATION_ERROR(40008, "操作失败"),
    UNKNOWN_SESSION_ERROR(40009, "Token 无效或已过期"),
    SAVE_ERROR(40010, "保存失败"),
    UPDATE_ERROR(40011, "更新失败"),
    DELETE_ERROR(40012, "删除失败"),
    DUPLICATE_ERROR(40013, "数据重复"),
    LOGIN_LOCKED_ERROR(40014, "登录失败次数过多，请稍后再试");

    private final int code;

    private final String message;
}
