package com.cloudpilot.common.log.config;

import com.cloudpilot.api.system.feign.SystemLogApi;
import com.cloudpilot.common.log.reporter.RemoteSysLogReporter;
import com.cloudpilot.common.log.reporter.SysLogReporter;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * 操作日志远程上报自动装配：未自定义 {@link SysLogReporter} 时，通过 Feign 上报到 cloud-system
 */
@AutoConfiguration(before = CloudLogAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(RequestInterceptor.class)
@ConditionalOnMissingBean(SysLogReporter.class)
public class CloudLogFeignAutoConfiguration {

    @Bean
    @ConditionalOnBean(SystemLogApi.class)
    @ConditionalOnMissingBean
    public SysLogReporter sysLogReporter(SystemLogApi systemLogApi) {
        return new RemoteSysLogReporter(systemLogApi);
    }
}
