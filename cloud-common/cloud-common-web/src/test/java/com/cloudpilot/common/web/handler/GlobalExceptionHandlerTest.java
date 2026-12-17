package com.cloudpilot.common.web.handler;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldHandleBusinessException() {
        Result<?> result = handler.businessExceptionHandler(
                new BusinessException(CommonErrorEnum.NO_AUTH_ERROR, "无权访问"));
        assertThat(result.getCode()).isEqualTo(CommonErrorEnum.NO_AUTH_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo("无权访问");
    }

    @Test
    void shouldHideInternalMessageForUnknownException() {
        Result<?> result = handler.exceptionHandler(new RuntimeException("db down"));
        assertThat(result.getCode()).isEqualTo(CommonErrorEnum.SYSTEM_ERROR.getCode());
        assertThat(result.getMessage()).isEqualTo(CommonErrorEnum.SYSTEM_ERROR.getMessage());
    }

    @Test
    void shouldHandleDuplicateKeyException() {
        Result<?> result = handler.duplicateKeyExceptionHandler(new DuplicateKeyException("duplicate"));
        assertThat(result.getCode()).isEqualTo(CommonErrorEnum.DUPLICATE_ERROR.getCode());
    }
}
