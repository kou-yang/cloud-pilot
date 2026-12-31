package com.cloudpilot.common.web.handler;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.result.Result;
import com.cloudpilot.common.base.result.ResultUtils;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.UndeclaredThrowableException;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<?> constraintViolationExceptionHandler(ConstraintViolationException ex) {
        log.error("constraintViolationException: {}", ex.getMessage(), ex);
        StringBuilder errorMsg = new StringBuilder();
        ex.getConstraintViolations().forEach(x -> errorMsg.append(x.getPropertyPath()).append(":").append(x.getMessage()).append(";"));
        return ResultUtils.error(CommonErrorEnum.PARAM_VALIDATION_ERROR, stripTrailingSeparator(errorMsg));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> methodArgumentNotValidExceptionHandler(MethodArgumentNotValidException ex) {
        log.error("methodArgumentNotValidException: {}", ex.getMessage(), ex);
        StringBuilder errorMsg = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(x -> errorMsg.append(x.getField()).append(":").append(x.getDefaultMessage()).append(";"));
        return ResultUtils.error(CommonErrorEnum.PARAM_VALIDATION_ERROR, stripTrailingSeparator(errorMsg));
    }

    @ExceptionHandler(BindException.class)
    public Result<?> bindExceptionHandler(BindException ex) {
        log.error("bindException: {}", ex.getMessage(), ex);
        StringBuilder errorMsg = new StringBuilder();
        ex.getBindingResult().getFieldErrors().forEach(x -> errorMsg.append(x.getField()).append(":").append(x.getDefaultMessage()).append(";"));
        return ResultUtils.error(CommonErrorEnum.PARAM_VALIDATION_ERROR, stripTrailingSeparator(errorMsg));
    }

    @ExceptionHandler(UndeclaredThrowableException.class)
    public Result<?> undeclaredThrowableExceptionHandler(UndeclaredThrowableException ex) {
        log.error("undeclaredThrowableException", ex);
        return ResultUtils.error(CommonErrorEnum.SYSTEM_ERROR);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public Result<?> duplicateKeyExceptionHandler(DuplicateKeyException ex) {
        log.error("duplicateKeyException: {}", ex.getMessage(), ex);
        return ResultUtils.error(CommonErrorEnum.DUPLICATE_ERROR);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result<?> httpRequestMethodNotSupportedExceptionHandler(HttpRequestMethodNotSupportedException ex) {
        log.error("httpRequestMethodNotSupportedException: {}", ex.getMessage(), ex);
        return ResultUtils.error(CommonErrorEnum.SYSTEM_ERROR, ex.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Result<?>> businessExceptionHandler(BusinessException ex) {
        log.error("businessException: {}", ex.getMessage(), ex);
        return ResponseEntity.status(resolveHttpStatus(ex.getCode()))
                .body(ResultUtils.error(ex.getCode(), ex.getMessage()));
    }

    /**
     * 未登录 / Token 无效或已过期映射为 HTTP 401，无权限映射为 HTTP 403；其余业务错误保持 HTTP 200（由响应体 code 表达）
     */
    private HttpStatus resolveHttpStatus(int code) {
        if (code == CommonErrorEnum.NOT_LOGIN_ERROR.getCode()
                || code == CommonErrorEnum.UNKNOWN_SESSION_ERROR.getCode()) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (code == CommonErrorEnum.NO_AUTH_ERROR.getCode()) {
            return HttpStatus.FORBIDDEN;
        }
        return HttpStatus.OK;
    }

    @ExceptionHandler(Exception.class)
    public Result<?> exceptionHandler(Exception ex) {
        log.error("unhandled exception", ex);
        return ResultUtils.error(CommonErrorEnum.SYSTEM_ERROR);
    }

    private String stripTrailingSeparator(StringBuilder sb) {
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1);
        }
        return sb.toString();
    }
}
