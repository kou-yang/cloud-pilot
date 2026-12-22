package com.cloudpilot.system.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.cloudpilot.common.base.constant.TraceConstants;
import com.cloudpilot.common.base.context.SpringContextHolder;
import com.cloudpilot.common.security.context.UserHolder;
import com.cloudpilot.common.security.model.LoginUser;
import org.slf4j.MDC;

/**
 * 日志入库 Appender：把日志事件发布为 Spring 事件，由监听器异步写入 sys_log
 */
public class DbLogAppender extends AppenderBase<ILoggingEvent> {

    @Override
    protected void append(ILoggingEvent event) {
        // Spring 容器未就绪时不处理（启动阶段日志）
        if (SpringContextHolder.getApplicationContext() == null) {
            return;
        }
        String traceId = MDC.get(TraceConstants.TRACE_ID_MDC_KEY);
        LoginUser loginUser = UserHolder.get();
        String userId = loginUser == null ? null : loginUser.getUserId();
        SpringContextHolder.getApplicationContext()
                .publishEvent(new LogPersistEvent(this, event, traceId, userId));
    }
}
