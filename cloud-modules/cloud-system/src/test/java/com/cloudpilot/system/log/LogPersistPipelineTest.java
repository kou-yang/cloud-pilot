package com.cloudpilot.system.log;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.LoggingEvent;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.common.base.context.SpringContextHolder;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import com.cloudpilot.system.entity.SysLog;
import com.cloudpilot.system.service.SysLogService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.slf4j.MDC;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEvent;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class LogPersistPipelineTest {

    @AfterEach
    void tearDown() {
        new SpringContextHolder().setApplicationContext(null);
        UserHolder.remove();
        MDC.remove(TraceConstants.TRACE_ID_MDC_KEY);
    }

    @Test
    void shouldPublishEventWithTraceIdAndUserId() {
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        new SpringContextHolder().setApplicationContext(applicationContext);
        MDC.put(TraceConstants.TRACE_ID_MDC_KEY, "trace-1");
        UserHolder.set(LoginUser.builder().userId("u1").build());

        DbLogAppender appender = new DbLogAppender();
        appender.start();
        appender.doAppend(loggingEvent(Level.INFO, "hello", null));

        ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
        verify(applicationContext).publishEvent(captor.capture());
        LogPersistEvent event = (LogPersistEvent) captor.getValue();
        assertThat(event.getTraceId()).isEqualTo("trace-1");
        assertThat(event.getUserId()).isEqualTo("u1");
        assertThat(event.getLoggingEvent().getFormattedMessage()).isEqualTo("hello");
        appender.stop();
    }

    @Test
    void shouldSkipWhenSpringContextNotReady() {
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        new SpringContextHolder().setApplicationContext(applicationContext);
        new SpringContextHolder().setApplicationContext(null);

        DbLogAppender appender = new DbLogAppender();
        appender.start();
        appender.doAppend(loggingEvent(Level.INFO, "startup", null));

        verifyNoInteractions(applicationContext);
        appender.stop();
    }

    @Test
    void shouldPersistLogWithStacktrace() {
        SysLogService sysLogService = mock(SysLogService.class);
        LogPersistListener listener = new LogPersistListener(sysLogService);
        ILoggingEvent loggingEvent = loggingEvent(Level.ERROR, "boom", new IllegalStateException("bad"));

        listener.onLogEvent(new LogPersistEvent(this, loggingEvent, "trace-1", "u1"));

        ArgumentCaptor<SysLog> captor = ArgumentCaptor.forClass(SysLog.class);
        verify(sysLogService).save(captor.capture());
        SysLog saved = captor.getValue();
        assertThat(saved.getTraceId()).isEqualTo("trace-1");
        assertThat(saved.getLevel()).isEqualTo("ERROR");
        assertThat(saved.getTime()).isNotNull();
        assertThat(saved.getUserId()).isEqualTo("u1");
        assertThat(saved.getContent()).contains("boom").contains("IllegalStateException");
    }

    @Test
    void shouldTruncateLongContentByUtf8Bytes() {
        SysLogService sysLogService = mock(SysLogService.class);
        LogPersistListener listener = new LogPersistListener(sysLogService);
        String longMessage = "中".repeat(30000);

        listener.onLogEvent(new LogPersistEvent(this, loggingEvent(Level.INFO, longMessage, null), "trace-2", null));

        ArgumentCaptor<SysLog> captor = ArgumentCaptor.forClass(SysLog.class);
        verify(sysLogService).save(captor.capture());
        String content = captor.getValue().getContent();
        assertThat(content.getBytes(StandardCharsets.UTF_8).length).isEqualTo(60000);
        assertThat(content).hasSize(20000);
    }

    private ILoggingEvent loggingEvent(Level level, String message, Throwable throwable) {
        LoggerContext loggerContext = new LoggerContext();
        Logger logger = loggerContext.getLogger("com.cloudpilot.system.test");
        return new LoggingEvent("com.cloudpilot.system.test", logger, level, message, throwable, null);
    }
}
