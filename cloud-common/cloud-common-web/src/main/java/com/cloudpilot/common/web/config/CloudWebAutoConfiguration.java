package com.cloudpilot.common.web.config;

import com.cloudpilot.common.web.advice.GlobalResponseBodyAdvice;
import com.cloudpilot.common.web.handler.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/**
 * Web 公共模块自动装配
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class CloudWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public GlobalResponseBodyAdvice globalResponseBodyAdvice(ObjectMapper objectMapper,
                                                             @Value("${server.servlet.context-path:}") String contextPath,
                                                             @Value("${global-response-switch.enabled:false}") boolean enabled) {
        return new GlobalResponseBodyAdvice(objectMapper, contextPath, enabled);
    }
}
