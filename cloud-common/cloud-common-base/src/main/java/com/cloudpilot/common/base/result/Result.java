package com.cloudpilot.common.base.result;

import com.cloudpilot.common.base.exception.CommonErrorEnum;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Schema(description = "通用返回类")
public class Result<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "状态码")
    private Integer code;

    @Schema(description = "返回数据")
    private T data;

    @Schema(description = "返回消息")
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
