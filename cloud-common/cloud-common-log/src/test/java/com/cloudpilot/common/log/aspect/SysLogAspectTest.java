package com.cloudpilot.common.log.aspect;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.common.base.exception.BusinessException;
import com.cloudpilot.common.base.exception.CommonErrorEnum;
import com.cloudpilot.common.log.annotation.SysLog;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SysLogAspectTest {

    private final SysLogReporter reporter = mock(SysLogReporter.class);
    private final SysLogAspect aspect = new SysLogAspect(reporter, Runnable::run, new ObjectMapper(), "cloud-auth");

    @BeforeEach
    void setUp() {
        RequestContextHolder.setRequestAttributes(
                new ServletRequestAttributes(new MockHttpServletRequest("POST", "/auth/login")));
        UserHolder.set(LoginUser.builder().userId("u1").build());
        MDC.put(TraceConstants.TRACE_ID_MDC_KEY, "trace-1");
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        UserHolder.remove();
        MDC.remove(TraceConstants.TRACE_ID_MDC_KEY);
    }

    @Test
    void shouldReportSuccessLogAndMaskSensitiveParams() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint("ok");
        SysLog sysLog = mock(SysLog.class);
        when(sysLog.module()).thenReturn("认证");
        when(sysLog.operation()).thenReturn("登录");

        Object result = aspect.around(joinPoint, sysLog);

        assertThat(result).isEqualTo("ok");
        SysLogDTO dto = captureReported();
        assertThat(dto.getTraceId()).isEqualTo("trace-1");
        assertThat(dto.getLevel()).isEqualTo("INFO");
        assertThat(dto.getUserId()).isEqualTo("u1");
        assertThat(dto.getService()).isEqualTo("cloud-auth");
        assertThat(dto.getModule()).isEqualTo("认证");
        assertThat(dto.getOperation()).isEqualTo("登录");
        assertThat(dto.getMethod()).isEqualTo("com.cloudpilot.auth.controller.AuthController#login");
        assertThat(dto.getRequestMethod()).isEqualTo("POST");
        assertThat(dto.getRequestUri()).isEqualTo("/auth/login");
        assertThat(dto.getSuccess()).isTrue();
        assertThat(dto.getErrorMsg()).isNull();
        assertThat(dto.getCostTime()).isNotNull().isGreaterThanOrEqualTo(0L);
        assertThat(dto.getIp()).isNotBlank();
        assertThat(dto.getRequestParams()).contains("admin").contains("******").doesNotContain("123456");
        assertThat(dto.getContent()).contains("[认证] 登录").contains("成功");
    }

    @Test
    void shouldReportErrorLogAndRethrow() throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        when(joinPoint.proceed()).thenThrow(new BusinessException(CommonErrorEnum.PARAMS_ERROR, "账号已存在"));
        SysLog sysLog = mock(SysLog.class);
        when(sysLog.module()).thenReturn("用户");
        when(sysLog.operation()).thenReturn("新增");

        assertThatThrownBy(() -> aspect.around(joinPoint, sysLog))
                .isInstanceOf(BusinessException.class)
                .hasMessage("账号已存在");

        SysLogDTO dto = captureReported();
        assertThat(dto.getSuccess()).isFalse();
        assertThat(dto.getLevel()).isEqualTo("ERROR");
        assertThat(dto.getErrorMsg()).isEqualTo("账号已存在");
        assertThat(dto.getContent()).contains("失败：账号已存在");
    }

    private ProceedingJoinPoint mockJoinPoint(Object result) throws Throwable {
        ProceedingJoinPoint joinPoint = mockJoinPoint();
        when(joinPoint.proceed()).thenReturn(result);
        return joinPoint;
    }

    private ProceedingJoinPoint mockJoinPoint() {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        when(joinPoint.getArgs()).thenReturn(new Object[]{
                Map.of("account", "admin", "password", "123456"),
                new MockHttpServletRequest()
        });
        Signature signature = mock(Signature.class);
        when(signature.getDeclaringTypeName()).thenReturn("com.cloudpilot.auth.controller.AuthController");
        when(signature.getName()).thenReturn("login");
        when(joinPoint.getSignature()).thenReturn(signature);
        return joinPoint;
    }

    private SysLogDTO captureReported() {
        ArgumentCaptor<SysLogDTO> captor = ArgumentCaptor.forClass(SysLogDTO.class);
        verify(reporter).report(captor.capture());
        return captor.getValue();
    }
}
