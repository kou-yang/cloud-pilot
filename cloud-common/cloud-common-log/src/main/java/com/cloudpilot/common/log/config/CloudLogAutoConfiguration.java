package com.cloudpilot.common.log.config;

import com.cloudpilot.common.log.aspect.SysLogAspect;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.support.ContextPropagatingTaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 日志公共模块自动装配：操作日志切面与异步上报线程池
 */
@AutoConfiguration(after = CloudLogFeignAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CloudLogAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(name = "sysLogExecutor")
    public Executor sysLogExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(1024);
        executor.setThreadNamePrefix("sys-log-reporter-");
        // 传播 Micrometer Tracing 上下文到异步线程，保证日志与 Feign 上报仍携带 traceId
        executor.setTaskDecorator(new ContextPropagatingTaskDecorator());
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

    @Bean
    @ConditionalOnMissingBean
    public SysLogAspect sysLogAspect(SysLogReporter sysLogReporter,
                                     @Qualifier("sysLogExecutor") Executor sysLogExecutor,
                                     ObjectProvider<ObjectMapper> objectMapperProvider,
                                     @Value("${spring.application.name:unknown}") String applicationName) {
        return new SysLogAspect(sysLogReporter, sysLogExecutor,
                objectMapperProvider.getIfAvailable(ObjectMapper::new), applicationName);
    }
}
