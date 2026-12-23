package com.cloudpilot.system.log;

import com.cloudpilot.api.system.dto.SysLogDTO;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.service.SysLogService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LocalSysLogReporterTest {

    private final SysLogService sysLogService = mock(SysLogService.class);
    private final LocalSysLogReporter reporter = new LocalSysLogReporter(sysLogService);

    @Test
    void shouldConvertDtoAndSave() {
        LocalDateTime time = LocalDateTime.of(2026, 12, 23, 10, 0);
        SysLogDTO dto = SysLogDTO.builder()
                .traceId("trace-1")
                .level("INFO")
                .time(time)
                .content("登录成功")
                .userId("u1")
                .service("cloud-auth")
                .module("认证")
                .operation("登录")
                .method("AuthController#login")
                .requestMethod("POST")
                .requestUri("/auth/login")
                .requestParams("{\"account\":\"admin\"}")
                .costTime(12L)
                .success(true)
                .ip("127.0.0.1")
                .build();

        reporter.report(dto);

        SysLog saved = captureSaved();
        assertThat(saved.getTraceId()).isEqualTo("trace-1");
        assertThat(saved.getTime()).isEqualTo(time);
        assertThat(saved.getUserId()).isEqualTo("u1");
        assertThat(saved.getService()).isEqualTo("cloud-auth");
        assertThat(saved.getModule()).isEqualTo("认证");
        assertThat(saved.getOperation()).isEqualTo("登录");
        assertThat(saved.getRequestUri()).isEqualTo("/auth/login");
        assertThat(saved.getCostTime()).isEqualTo(12L);
        assertThat(saved.getSuccess()).isTrue();
    }

    @Test
    void shouldTruncateLongTextAndFillDefaultTime() {
        String longText = "中".repeat(30000);
        SysLogDTO dto = SysLogDTO.builder()
                .content(longText)
                .requestParams(longText)
                .errorMsg("错".repeat(1200))
                .build();

        reporter.report(dto);

        SysLog saved = captureSaved();
        assertThat(saved.getTime()).isNotNull();
        assertThat(saved.getContent().getBytes(StandardCharsets.UTF_8)).hasSize(60000);
        assertThat(saved.getRequestParams().getBytes(StandardCharsets.UTF_8)).hasSize(60000);
        assertThat(saved.getErrorMsg()).hasSize(1000);
    }

    private SysLog captureSaved() {
        ArgumentCaptor<SysLog> captor = ArgumentCaptor.forClass(SysLog.class);
        verify(sysLogService).save(captor.capture());
        return captor.getValue();
    }
}
