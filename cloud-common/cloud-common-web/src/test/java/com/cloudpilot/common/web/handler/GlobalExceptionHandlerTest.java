package com.cloudpilot.common.web.handler;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.base.result.Result;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void shouldMapNotLoginErrorToUnauthorized() {
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.NOT_LOGIN_ERROR),
                HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldMapUnknownSessionErrorToUnauthorized() {
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.UNKNOWN_SESSION_ERROR),
                HttpStatus.UNAUTHORIZED);
    }

    @Test
    void shouldMapNoAuthErrorToForbidden() {
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.NO_AUTH_ERROR, "无权访问"),
                HttpStatus.FORBIDDEN);
    }

    @Test
    void shouldKeepHttpOkForOtherBusinessErrors() {
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.LOGIN_FAILED_ERROR),
                HttpStatus.OK);
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.ACCOUNT_DISABLED_ERROR),
                HttpStatus.OK);
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.LOGIN_LOCKED_ERROR),
                HttpStatus.OK);
        assertBusinessErrorStatus(new BusinessException(CommonErrorEnum.OPERATION_ERROR, "操作失败"),
                HttpStatus.OK);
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

    private void assertBusinessErrorStatus(BusinessException ex, HttpStatus expectedStatus) {
        ResponseEntity<Result<?>> response = handler.businessExceptionHandler(ex);
        assertThat(response.getStatusCode()).isEqualTo(expectedStatus);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo(ex.getCode());
        assertThat(response.getBody().getMessage()).isEqualTo(ex.getMessage());
    }
}
