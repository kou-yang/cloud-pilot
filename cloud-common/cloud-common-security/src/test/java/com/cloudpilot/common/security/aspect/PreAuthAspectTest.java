package com.cloudpilot.common.security.aspect;

import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.security.annotation.PreAuth;
import com.cloudpilot.common.security.auth.BaseAuthFun;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreAuthAspectTest {

    private final PreAuthAspect aspect = new PreAuthAspect(new BaseAuthFun());

    @AfterEach
    void clear() {
        UserHolder.remove();
    }

    @Test
    void shouldAllowWhenHasPermission() throws Throwable {
        UserHolder.set(LoginUser.builder().userId("1").permissions(Set.of("user:save")).build());
        ProceedingJoinPoint point = mockJoinPoint("save", "ok");

        Object result = aspect.around(point);

        assertThat(result).isEqualTo("ok");
    }

    @Test
    void shouldRejectWhenNoPermission() throws Throwable {
        UserHolder.set(LoginUser.builder().userId("1").permissions(Set.of()).build());
        ProceedingJoinPoint point = mockJoinPoint("save", "ok");

        BusinessException ex = catchThrowableOfType(() -> aspect.around(point), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo(CommonErrorEnum.NO_AUTH_ERROR.getCode());
    }

    @Test
    void shouldUseCustomMessage() throws Throwable {
        UserHolder.set(LoginUser.builder().userId("1").permissions(Set.of()).build());
        ProceedingJoinPoint point = mockJoinPoint("saveWithMessage", "ok");

        BusinessException ex = catchThrowableOfType(() -> aspect.around(point), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getMessage()).isEqualTo("没有保存权限");
    }

    private ProceedingJoinPoint mockJoinPoint(String methodName, Object proceedResult) throws Throwable {
        Method method = TestService.class.getMethod(methodName);
        MethodSignature signature = mock(MethodSignature.class);
        when(signature.getMethod()).thenReturn(method);
        ProceedingJoinPoint point = mock(ProceedingJoinPoint.class);
        when(point.getSignature()).thenReturn(signature);
        when(point.getTarget()).thenReturn(new TestService());
        when(point.getArgs()).thenReturn(new Object[0]);
        when(point.proceed()).thenReturn(proceedResult);
        return point;
    }

    static class TestService {

        @PreAuth("hasPermission('user:save')")
        public Object save() {
            return "ok";
        }

        @PreAuth(value = "hasPermission('user:save')", message = "没有保存权限")
        public Object saveWithMessage() {
            return "ok";
        }
    }
}
