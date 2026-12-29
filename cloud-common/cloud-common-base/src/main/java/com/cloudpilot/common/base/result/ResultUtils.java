package com.cloudpilot.common.base.result;

import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.exception.ErrorEnum;

/**
 * 返回结果工具类
 */
public class ResultUtils {

    private ResultUtils() {
    }

    public static <T> Result<T> success() {
        return new Result<>(CommonErrorEnum.SUCCESS);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(CommonErrorEnum.SUCCESS, data);
    }

    public static <T> Result<T> error(ErrorEnum errorEnum) {
        return new Result<>(errorEnum);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, null, message);
    }

    public static <T> Result<T> error(ErrorEnum errorEnum, String message) {
        return new Result<>(errorEnum.getCode(), null, message);
    }

    public static <T> Result<T> ofSuccess(boolean success, ErrorEnum errorEnum) {
        return success ? success() : error(errorEnum);
    }
}
