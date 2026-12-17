package com.cloudpilot.common.base.result;

import com.cloudpilot.common.base.exception.CommonErrorEnum;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 通用返回类
 *
 * @param <T> 数据类型
 */
@Data
@NoArgsConstructor
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer code;
    private T data;
    private String message;

    public Result(Integer code, T data, String message) {
        this.code = code;
        this.data = data;
        this.message = message;
    }

    public Result(Integer code, T data) {
        this(code, data, "");
    }

    public Result(CommonErrorEnum commonErrorEnum) {
        this(commonErrorEnum.getCode(), null, commonErrorEnum.getMessage());
    }

    public Result(CommonErrorEnum commonErrorEnum, T data) {
        this(commonErrorEnum.getCode(), data, commonErrorEnum.getMessage());
    }
}
